package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.net.Uri
import com.example.data.local.DownloadedSurahDao
import com.example.data.local.DownloadedSurahEntity
import com.example.data.model.Reciter
import com.example.data.model.RecitersCatalog
import com.example.data.model.Surah
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val reciter: Reciter = RecitersCatalog.all.first(),
    val currentSurahNumber: Int = 1,
    val currentSurahNameAr: String = "سُورَةُ ٱلْفَاتِحَةِ",
    val currentAyahNumber: Int = 1,
    val totalAyahsInSurah: Int = 7,
    val isFullSurahStream: Boolean = true,
    val playFullSurah: Boolean = true,
    val repeatCountPerAyah: Int = 1, // 1, 2, 3, 5, or -1 for infinite
    val currentRepeatIteration: Int = 1,
    val playbackSpeed: Float = 1.0f,
    val volume: Float = 1.0f,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val errorMessage: String? = null,
    val downloadProgress: Map<String, Float> = emptyMap() // "reciterId:surahNumber" -> 0f..1f
)

class QuranAudioManager(
    private val context: Context,
    private val downloadedSurahDao: DownloadedSurahDao
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private var mediaPlayer: MediaPlayer? = null
    private var activeSurah: Surah? = null
    private var allSurahsRef: List<Surah> = emptyList()
    private var progressTickerJob: Job? = null
    private val downloadJobs = HashMap<String, Job>()

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun attachSurahsCatalog(surahs: List<Surah>) {
        allSurahsRef = surahs
        if (activeSurah == null && surahs.isNotEmpty()) {
            activeSurah = surahs.first()
        }
    }

    fun setReciter(reciter: Reciter) {
        if (_state.value.reciter.id == reciter.id) return
        val wasPlaying = _state.value.isPlaying
        val currentSurah = activeSurah
        val currentAyah = _state.value.currentAyahNumber
        val wasFullStream = _state.value.isFullSurahStream
        _state.update { it.copy(reciter = reciter, errorMessage = null) }
        if (wasPlaying && currentSurah != null) {
            if (wasFullStream) {
                playFullSurahContinuous(currentSurah)
            } else {
                playAyah(currentSurah, currentAyah, _state.value.playFullSurah)
            }
        }
    }

    fun setRepeatCount(count: Int) {
        _state.update { it.copy(repeatCountPerAyah = count, currentRepeatIteration = 1) }
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.75f, 1.5f)
        _state.update { it.copy(playbackSpeed = clamped) }
        try {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) {
                    mp.playbackParams = PlaybackParams().setSpeed(clamped)
                }
            }
        } catch (_: Exception) {
        }
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _state.update { it.copy(volume = clamped) }
        try {
            mediaPlayer?.setVolume(clamped, clamped)
        } catch (_: Exception) {
        }
    }

    fun seekTo(positionMs: Long) {
        try {
            mediaPlayer?.let { mp ->
                val dur = mp.duration.takeIf { it > 0 } ?: return
                val target = positionMs.toInt().coerceIn(0, dur)
                mp.seekTo(target)
                _state.update { it.copy(positionMs = target.toLong()) }
            }
        } catch (_: Exception) {
        }
    }

    fun skipBy(deltaMs: Long) {
        val cur = _state.value.positionMs
        seekTo((cur + deltaMs).coerceAtLeast(0L))
    }

    /**
     * Plays a single continuous real Sheikh MP3 for the entire Surah (from offline file if downloaded,
     * or streamed from mp3quran.net).
     */
    fun playFullSurahContinuous(surah: Surah) {
        activeSurah = surah
        _state.update {
            it.copy(
                isLoading = true,
                isPlaying = false,
                currentSurahNumber = surah.number,
                currentSurahNameAr = surah.nameAr,
                currentAyahNumber = 1,
                totalAyahsInSurah = surah.ayahCount,
                isFullSurahStream = true,
                playFullSurah = true,
                currentRepeatIteration = 1,
                positionMs = 0L,
                durationMs = 0L,
                errorMessage = null
            )
        }
        val localMp3 = getLocalFullSurahFile(_state.value.reciter.id, surah.number)
        val source = if (localMp3.exists() && localMp3.length() > 1024L) {
            localMp3.absolutePath
        } else {
            _state.value.reciter.buildSurahUrl(surah.number)
        }
        prepareAndStart(source, isLocalFile = localMp3.exists() && localMp3.length() > 1024L)
    }

    fun playSurah(surah: Surah, startAyah: Int = 1) {
        if (startAyah <= 1 && _state.value.repeatCountPerAyah == 1) {
            playFullSurahContinuous(surah)
        } else {
            playAyah(surah, startAyah, fullSurah = true)
        }
    }

    fun playSingleAyah(surah: Surah, ayahNumber: Int) {
        playAyah(surah, ayahNumber, fullSurah = false)
    }

    fun playAyah(surah: Surah, ayahNumber: Int, fullSurah: Boolean) {
        if (fullSurah && ayahNumber <= 1 && _state.value.repeatCountPerAyah == 1) {
            playFullSurahContinuous(surah)
            return
        }
        activeSurah = surah
        val safeAyah = ayahNumber.coerceIn(1, surah.ayahCount)
        _state.update {
            it.copy(
                isLoading = true,
                isPlaying = false,
                currentSurahNumber = surah.number,
                currentSurahNameAr = surah.nameAr,
                currentAyahNumber = safeAyah,
                totalAyahsInSurah = surah.ayahCount,
                isFullSurahStream = false,
                playFullSurah = fullSurah,
                currentRepeatIteration = 1,
                positionMs = 0L,
                durationMs = 0L,
                errorMessage = null
            )
        }
        startAyahMediaFor(surah.number, safeAyah)
    }

    private fun startAyahMediaFor(surahNumber: Int, ayahNumber: Int) {
        val reciter = _state.value.reciter
        val localAyah = getLocalAyahFile(reciter.id, surahNumber, ayahNumber)
        val isLocal = localAyah.exists() && localAyah.length() > 512L
        val dataSource = if (isLocal) {
            localAyah.absolutePath
        } else {
            reciter.buildAyahUrl(surahNumber, ayahNumber)
        }
        prepareAndStart(dataSource, isLocalFile = isLocal)
    }

    private fun prepareAndStart(dataSource: String, isLocalFile: Boolean) {
        releasePlayer()
        val mp = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setOnPreparedListener { player ->
                try {
                    val vol = _state.value.volume
                    player.setVolume(vol, vol)
                    player.playbackParams = PlaybackParams().setSpeed(_state.value.playbackSpeed)
                    player.start()
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isPlaying = true,
                            durationMs = player.duration.takeIf { d -> d > 0 }?.toLong() ?: 0L,
                            positionMs = 0L,
                            errorMessage = null
                        )
                    }
                    startProgressTicker()
                } catch (_: Exception) {
                    player.start()
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isPlaying = true,
                            durationMs = player.duration.takeIf { d -> d > 0 }?.toLong() ?: 0L,
                            errorMessage = null
                        )
                    }
                    startProgressTicker()
                }
            }
            setOnCompletionListener {
                handleTrackCompleted()
            }
            setOnErrorListener { _, _, _ ->
                progressTickerJob?.cancel()
                _state.update {
                    it.copy(
                        isLoading = false,
                        isPlaying = false,
                        errorMessage = "تعذر تشغيل صوت القارئ. تأكد من الاتصال بالإنترنت أو حمّل السورة أولاً للاستماع دون إنترنت."
                    )
                }
                true
            }
        }
        mediaPlayer = mp

        scope.launch(Dispatchers.IO) {
            try {
                if (isLocalFile) {
                    mp.setDataSource(dataSource)
                } else {
                    val headers = mapOf("User-Agent" to "Mozilla/5.0 (Android; Mobile)")
                    mp.setDataSource(context, Uri.parse(dataSource), headers)
                }
                mp.prepareAsync()
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        isPlaying = false,
                        errorMessage = "تعذر تحميل الصوت: ${e.localizedMessage ?: "تحقق من الإنترنت"}"
                    )
                }
            }
        }
    }

    private fun startProgressTicker() {
        progressTickerJob?.cancel()
        progressTickerJob = scope.launch {
            while (true) {
                val mp = mediaPlayer
                if (mp != null && _state.value.isPlaying) {
                    try {
                        val pos = mp.currentPosition.toLong().coerceAtLeast(0L)
                        val dur = mp.duration.takeIf { it > 0 }?.toLong() ?: _state.value.durationMs
                        _state.update { it.copy(positionMs = pos, durationMs = dur) }
                    } catch (_: Exception) {
                    }
                }
                delay(450L)
            }
        }
    }

    private fun handleTrackCompleted() {
        progressTickerJob?.cancel()
        val current = _state.value

        if (current.isFullSurahStream) {
            val nextSurahNum = current.currentSurahNumber + 1
            val nextSurah = allSurahsRef.getOrNull(nextSurahNum - 1)
            if (nextSurah != null) {
                playFullSurahContinuous(nextSurah)
            } else {
                _state.update { it.copy(isPlaying = false, isLoading = false, positionMs = it.durationMs) }
            }
            return
        }

        val repeatTarget = current.repeatCountPerAyah
        if (repeatTarget == -1 || current.currentRepeatIteration < repeatTarget) {
            _state.update { it.copy(currentRepeatIteration = it.currentRepeatIteration + 1) }
            startAyahMediaFor(current.currentSurahNumber, current.currentAyahNumber)
            return
        }

        val surah = activeSurah
        if (current.playFullSurah && surah != null && current.currentAyahNumber < surah.ayahCount) {
            val nextAyah = current.currentAyahNumber + 1
            _state.update {
                it.copy(
                    currentAyahNumber = nextAyah,
                    currentRepeatIteration = 1,
                    isLoading = true
                )
            }
            startAyahMediaFor(surah.number, nextAyah)
        } else {
            _state.update { it.copy(isPlaying = false, isLoading = false, currentRepeatIteration = 1) }
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer
        if (mp == null) {
            activeSurah?.let {
                if (_state.value.isFullSurahStream) playFullSurahContinuous(it)
                else playAyah(it, _state.value.currentAyahNumber, _state.value.playFullSurah)
            }
            return
        }
        try {
            if (mp.isPlaying) {
                mp.pause()
                _state.update { it.copy(isPlaying = false) }
            } else {
                mp.start()
                _state.update { it.copy(isPlaying = true) }
                startProgressTicker()
            }
        } catch (_: Exception) {
        }
    }

    fun nextAyah() {
        val cur = _state.value
        if (cur.isFullSurahStream) {
            val nextSurah = allSurahsRef.getOrNull(cur.currentSurahNumber) ?: return
            playFullSurahContinuous(nextSurah)
        } else {
            val surah = activeSurah ?: return
            val next = (cur.currentAyahNumber + 1).coerceAtMost(surah.ayahCount)
            playAyah(surah, next, cur.playFullSurah)
        }
    }

    fun previousAyah() {
        val cur = _state.value
        if (cur.isFullSurahStream) {
            val prevSurah = allSurahsRef.getOrNull((cur.currentSurahNumber - 2).coerceAtLeast(0)) ?: return
            playFullSurahContinuous(prevSurah)
        } else {
            val surah = activeSurah ?: return
            val prev = (cur.currentAyahNumber - 1).coerceAtLeast(1)
            playAyah(surah, prev, cur.playFullSurah)
        }
    }

    fun stop() {
        releasePlayer()
        _state.update { it.copy(isPlaying = false, isLoading = false, positionMs = 0L) }
    }

    /**
     * Downloads the real Sheikh full-Surah MP3 file atomically so it plays 100% offline.
     */
    fun downloadSurah(surah: Surah, reciter: Reciter = _state.value.reciter) {
        val key = "${reciter.id}:${surah.number}"
        if (downloadJobs[key]?.isActive == true) return

        val job = scope.launch(Dispatchers.IO) {
            val folder = getReciterFolder(reciter.id)
            if (!folder.exists()) folder.mkdirs()
            val target = getLocalFullSurahFile(reciter.id, surah.number)
            val tempFile = File(folder, "${surah.number.toString().padStart(3, '0')}.mp3.tmp")

            try {
                _state.update { st ->
                    st.copy(downloadProgress = st.downloadProgress + (key to 0.01f), errorMessage = null)
                }
                val req = Request.Builder()
                    .url(reciter.buildSurahUrl(surah.number))
                    .header("User-Agent", "Mozilla/5.0 (Android; Mobile)")
                    .build()

                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                    val body = resp.body ?: throw IllegalStateException("Empty body")
                    val totalBytes = body.contentLength()
                    var downloadedBytes = 0L
                    val buffer = ByteArray(8192)

                    body.byteStream().use { input ->
                        tempFile.outputStream().use { output ->
                            while (true) {
                                val read = input.read(buffer)
                                if (read == -1) break
                                output.write(buffer, 0, read)
                                downloadedBytes += read
                                val prog = if (totalBytes > 0) {
                                    (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0.02f, 0.99f)
                                } else {
                                    0.5f
                                }
                                _state.update { st ->
                                    st.copy(downloadProgress = st.downloadProgress + (key to prog))
                                }
                            }
                        }
                    }
                }

                if (target.exists()) target.delete()
                if (!tempFile.renameTo(target)) {
                    tempFile.copyTo(target, overwrite = true)
                    tempFile.delete()
                }

                downloadedSurahDao.insert(
                    DownloadedSurahEntity(
                        id = key,
                        reciterId = reciter.id,
                        surahNumber = surah.number,
                        ayahCount = surah.ayahCount,
                        localFolderPath = target.absolutePath
                    )
                )
            } catch (e: Exception) {
                tempFile.delete()
                _state.update { st ->
                    st.copy(errorMessage = "فشل تحميل صوت القارئ: ${e.localizedMessage ?: "تحقق من الإنترنت"}")
                }
            } finally {
                _state.update { st ->
                    st.copy(downloadProgress = st.downloadProgress - key)
                }
            }
        }
        downloadJobs[key] = job
    }

    fun deleteDownloadedSurah(reciterId: String, surahNumber: Int) {
        val key = "$reciterId:$surahNumber"
        scope.launch(Dispatchers.IO) {
            getLocalFullSurahFile(reciterId, surahNumber).delete()
            getLegacySurahFolder(reciterId, surahNumber).deleteRecursively()
            downloadedSurahDao.delete(key)
        }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    private fun getReciterFolder(reciterId: String): File {
        return File(context.filesDir, "recitations/$reciterId")
    }

    private fun getLocalFullSurahFile(reciterId: String, surahNumber: Int): File {
        val s = surahNumber.toString().padStart(3, '0')
        return File(getReciterFolder(reciterId), "$s.mp3")
    }

    private fun getLegacySurahFolder(reciterId: String, surahNumber: Int): File {
        return File(context.filesDir, "recitations/$reciterId/$surahNumber")
    }

    private fun getLocalAyahFile(reciterId: String, surahNumber: Int, ayahNumber: Int): File {
        val a = ayahNumber.toString().padStart(3, '0')
        return File(getLegacySurahFolder(reciterId, surahNumber), "$a.mp3")
    }

    private fun releasePlayer() {
        progressTickerJob?.cancel()
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }
}
