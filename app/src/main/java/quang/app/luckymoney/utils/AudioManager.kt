package quang.app.luckymoney.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import quang.app.luckymoney.R

/**
 * Manages all audio for the app, including Background Music (BGM) and Sound Effects (SFX).
 * Also handles haptic feedback (vibration).
 */
class AudioManager private constructor(context: Context) {
    private val appContext = context.applicationContext
    private var mediaPlayer: MediaPlayer? = null
    private var soundPool: SoundPool
    private val soundMap = mutableMapOf<String, Int>()
    
    private val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vibratorManager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        appContext.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    init {
        // USAGE_GAME: SFX đi chung luồng media với nhạc nền. USAGE_ASSISTANCE_SONIFICATION đi luồng hệ thống,
        // thường bị vặn nhỏ nên hiệu ứng lọt thỏm dù âm lượng media đã to.
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(8)
            .setAudioAttributes(audioAttributes)
            .build()

        loadSounds()
    }

    private fun loadSounds() {
        try {
            soundMap["pop"] = soundPool.load(appContext, R.raw.pop, 1)
            soundMap["pull"] = soundPool.load(appContext, R.raw.pull, 1)
            soundMap["success"] = soundPool.load(appContext, R.raw.success, 1)
            // SFX tự tổng hợp: design/tools/sfx.py
            soundMap["stick_rattle"] = soundPool.load(appContext, R.raw.stick_rattle, 1)
            soundMap["stick_drop"] = soundPool.load(appContext, R.raw.stick_drop, 1)
            soundMap["scratch"] = soundPool.load(appContext, R.raw.scratch, 1)
            soundMap["whoosh"] = soundPool.load(appContext, R.raw.whoosh, 1)
            soundMap["page_swipe"] = soundMap.getValue("whoosh") // màn xáo phong bao gọi tên này, trước đây không có file nên câm
            soundMap["chime"] = soundPool.load(appContext, R.raw.chime, 1)
            Log.d("AudioManager", "Successfully loaded SFX from res/raw")
        } catch (e: Exception) {
            Log.e("AudioManager", "Failed to load audio resources", e)
        }
    }

    fun startBgm() {
        if (mediaPlayer == null) {
            try {
                mediaPlayer = MediaPlayer.create(appContext, R.raw.bgm_tet)
                mediaPlayer?.isLooping = true
                mediaPlayer?.setVolume(BGM_VOLUME, BGM_VOLUME)
                mediaPlayer?.start()
                Log.d("AudioManager", "BGM started")
            } catch (e: Exception) {
                Log.e("AudioManager", "Failed to start BGM", e)
            }
        } else if (mediaPlayer?.isPlaying == false) {
            mediaPlayer?.start()
        }
    }

    fun stopBgm() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    /** [rate] 0.5..2: đổi cao độ để tiếng lặp lại (lắc, cào) không nghe máy móc. */
    fun playSfx(soundName: String, volume: Float = 1f, rate: Float = 1f) {
        val soundId = soundMap[soundName]
        if (soundId != null && soundId != 0) {
            soundPool.play(soundId, volume, volume, 1, 0, rate.coerceIn(0.5f, 2f))
        }
    }

    /**
     * Một nhịp rung khi kéo tiền. [progress] 0..1 (1 = tới mốc thả là mở):
     * càng kéo nhịp càng dài và mạnh. Nhịp dày dần do bên gọi quyết định.
     */
    fun vibratePull(progress: Float) {
        if (!vibrator.hasVibrator()) return
        val p = progress.coerceIn(0f, 1f)
        val ms = (6 + 24 * p).toLong()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(ms, (30 + 225 * p).toInt()))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(ms)
        }
    }

    /** Rung đôi mạnh khi tiền bật ra khỏi phong bao. */
    fun vibrateReveal() {
        if (!vibrator.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 45, 70, 90), intArrayOf(0, 255, 0, 200), -1))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(longArrayOf(0, 45, 70, 90), -1)
        }
    }

    fun release() {
        stopBgm()
        soundPool.release()
    }

    companion object {
        /** Nhạc nền chỉ làm nền: nhỏ để tiếng thao tác (rút, lắc, cào) nổi lên. */
        private const val BGM_VOLUME = 0.25f

        @Volatile
        private var instance: AudioManager? = null

        fun getInstance(context: Context): AudioManager {
            return instance ?: synchronized(this) {
                instance ?: AudioManager(context).also { instance = it }
            }
        }
    }
}
