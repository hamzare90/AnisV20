package com.example.data.local

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import com.example.R
import com.example.data.model.AdhanToneOption
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object AdhanToneHelper {
    const val DEFAULT_TONE = "makkah_style"
    data class RemoteAudio(val url: String, val expectedBytes: Long, val hash: String,
        val digestAlgorithm: String = "SHA-256", val expectedMime: String = "audio/mpeg")
    data class Recording(
        val raw: Int? = null,
        val creator: String,
        val source: String,
        val licenseLabel: String = "CC BY 3.0",
        val licenseUrl: String = "https://creativecommons.org/licenses/by/3.0/",
        val remote: RemoteAudio? = null,
        val commons: AdhanCommonsCatalogue.Entry? = null,
        val fileExtension: String = "ogg"
    ) {
        val downloadBytes: Long? get() = remote?.expectedBytes ?: commons?.bytes
    }

    val recordings = mapOf(
        DEFAULT_TONE to Recording(R.raw.adhan_makkah, "Seyfula Islam",
            "https://commons.wikimedia.org/wiki/File:Adhan,_Great_Mosque_of_Mecca_-_Jan_21,_2013.webm"),
        "makkah_maghrib_recording" to Recording(R.raw.adhan_makkah_maghrib, "3omar Faruq",
            "https://commons.wikimedia.org/wiki/File:Maghrib_Adhan_at_the_Masjid_al_Haram,_Mecca_-_25_Feb,_2012.webm"),
        "aroumd_recording" to Recording(creator = "iainmccurdy", source = "https://freesound.org/people/iainmccurdy/sounds/807484/",
            licenseLabel = "CC BY 4.0", licenseUrl = "https://creativecommons.org/licenses/by/4.0/",
            remote = RemoteAudio("https://cdn.freesound.org/previews/807/807484_3655844-hq.mp3", 1_687_488L,
                "be5f64baac652fcf2a59728bee65fcb1298d233643d7e46e7a7c8abab796cd1a")),
        "patara_fajr_recording" to Recording(creator = "sazman", source = "https://freesound.org/people/sazman/sounds/28775/",
            licenseLabel = "CC BY 4.0", licenseUrl = "https://creativecommons.org/licenses/by/4.0/",
            remote = RemoteAudio("https://cdn.freesound.org/previews/28/28775_5726-lq.mp3", 3_278_496L,
                "b13ca224dd5a672e1d492b12dc1fb3b65b2662352302cb138ecda9dc12d8ec41")),
        "omar_hisham_recording" to Recording(R.raw.adhan_omar_hisham, "عمر هشام العربي",
            "", licenseLabel = "ملف من المستخدم", licenseUrl = "", fileExtension = "m4a"),
        "abdulmajeed_suraihi_recording" to Recording(R.raw.adhan_abdulmajeed_suraihi, "عبد المجيد السريحي",
            "", licenseLabel = "ملف من المستخدم", licenseUrl = "", fileExtension = "m4a"),
        "ali_mulla_recording" to Recording(R.raw.adhan_ali_ahmed_mulla, "علي أحمد ملا",
            "", licenseLabel = "ملف من المستخدم", licenseUrl = "", fileExtension = "m4a"),
        "moroccan_recording" to Recording(R.raw.adhan_moroccan, "ملف أرسله صاحب التطبيق",
            "", licenseLabel = "ملف من المستخدم", licenseUrl = "", fileExtension = "m4a"),
        "mevlan_kurtishi_recording" to Recording(R.raw.adhan_mevlan_kurtishi, "Mevlan Kurtishi",
            "", licenseLabel = "ملف من المستخدم", licenseUrl = "", fileExtension = "m4a"),
        "commons_madinah" to Recording(creator = "ejaz215", source = AdhanCommonsCatalogue.madinah.sourceUrl,
            commons = AdhanCommonsCatalogue.madinah),
        "commons_aaqib" to Recording(creator = "Atcovi", source = AdhanCommonsCatalogue.aaqib.sourceUrl,
            licenseLabel = "CC BY-SA 4.0", licenseUrl = "https://creativecommons.org/licenses/by-sa/4.0/",
            commons = AdhanCommonsCatalogue.aaqib),
        "commons_open_adhan" to Recording(creator = "Adam-synagda", source = AdhanCommonsCatalogue.openAdhan.sourceUrl,
            licenseLabel = "CC0 1.0", licenseUrl = "https://creativecommons.org/publicdomain/zero/1.0/",
            commons = AdhanCommonsCatalogue.openAdhan)
    )
    val tones: List<AdhanToneOption> = listOf(
        AdhanToneOption(DEFAULT_TONE, "أذان المسجد الحرام", "تسجيل من مكة المكرمة • ٢٠١٣", 293.66, "makkah"),
        AdhanToneOption("makkah_maghrib_recording", "أذان المغرب من المسجد الحرام", "تسجيل من مكة المكرمة • ٢٠١٢", 293.66, "makkah"),
        AdhanToneOption("aroumd_recording", "أذان أرومد، المغرب", "تسجيل ميداني من الأطلس • ٢٠٢٥", 293.66, "makkah"),
        AdhanToneOption("patara_fajr_recording", "أذان الفجر من باتارا", "تسجيل ميداني من تركيا • ١٩٩٢", 293.66, "makkah"),
        AdhanToneOption("omar_hisham_recording", "أذان عمر هشام العربي", "بصوت عمر هشام العربي", 293.66, "makkah"),
        AdhanToneOption("abdulmajeed_suraihi_recording", "أذان عبد المجيد السريحي", "بصوت المؤذن عبد المجيد السريحي", 293.66, "makkah"),
        AdhanToneOption("ali_mulla_recording", "أذان علي أحمد ملا", "أذان مكي بصوت الشيخ علي أحمد ملا", 293.66, "makkah"),
        AdhanToneOption("moroccan_recording", "أذان مغربي", "أذان مغربي • يبدأ من ٠:٢٦", 293.66, "makkah"),
        AdhanToneOption("mevlan_kurtishi_recording", "أذان Mevlan Kurtishi", "بصوت Mevlan Kurtishi", 293.66, "makkah"),
        AdhanToneOption("commons_madinah", "أذان المسجد النبوي", "تسجيل ميداني من المدينة المنورة", 293.66, "makkah"),
        AdhanToneOption("commons_aaqib", "أذان عاقب عزيز", "المؤذن: عاقب عزيز • كما يذكر المصدر", 293.66, "makkah"),
        AdhanToneOption("commons_open_adhan", "أذان • تسجيل مستقل", "تسجيل من ويكيميديا • اسم المؤذن غير مذكور", 293.66, "makkah"),
        AdhanToneOption("madinah_style", "تنبيه لحني هادئ", "نغمة منبّه وليست تسجيل أذان", 329.63, "madinah"),
        AdhanToneOption("soft_chime", "جرس هادئ", "تنبيه قصير من دون أذان", 392.0, "soft"),
        AdhanToneOption("loud_clear", "جرس واضح", "تنبيه قصير من دون أذان", 440.0, "loud")
    )

    val suppliedToneIds = listOf("omar_hisham_recording", "abdulmajeed_suraihi_recording", "ali_mulla_recording", "moroccan_recording", "mevlan_kurtishi_recording")

    fun getTone(id: String): AdhanToneOption = tones.firstOrNull { it.id == id } ?: tones.first()

    fun customTones(context: Context): List<AdhanToneOption> = CustomAdhanStore.list(context).map { entry ->
        AdhanToneOption(entry.id, entry.displayName,
            "من هاتفك • ${String.format(java.util.Locale.US, "%.1f", entry.sizeBytes / 1_000_000.0)} م.ب", 293.66, "makkah")
    }

    fun getTone(context: Context, id: String): AdhanToneOption =
        tones.firstOrNull { it.id == id } ?: customTones(context).firstOrNull { it.id == id } ?: tones.first()

    data class CreditRow(val key: String, val title: String, val creator: String, val licenseLabel: String,
        val licenseUrl: String?, val sourceUrl: String?, val note: String? = null)

    fun creditRows(context: Context): List<CreditRow> = tones.map { tone ->
        val recording = recordings[tone.id]
        if (recording != null) CreditRow(tone.id, tone.title, recording.creator, recording.licenseLabel,
            recording.licenseUrl.ifBlank { null }, recording.source.ifBlank { null })
        else CreditRow(tone.id, tone.title, "من إنشاء التطبيق", "—", null, null, "نغمة تنبيه، ليست تسجيل أذان")
    } + customTones(context).map {
        CreditRow(it.id, it.title, "ملف من هاتفك", "مسؤوليتك", null, null, "لم يُرفع من التطبيق ولا يُوزَّع معه")
    }

    fun getToneFile(context: Context, toneId: String): File {
        val dir = File(context.filesDir, "adhan_tones").apply { mkdirs() }
        if (toneId.startsWith(CustomAdhanStore.ID_PREFIX)) {
            val entry = CustomAdhanStore.list(context).firstOrNull { it.id == toneId }
            return File(dir, entry?.fileName ?: "$toneId.missing")
        }
        val safe = getTone(toneId).id
        val rec = recordings[safe]
        return File(dir, when {
            rec?.commons != null -> "${safe}_wikimedia_v1.${rec.commons.extension}"
            rec?.remote != null -> "${safe}_licensed_v1.mp3"
            rec != null -> "${safe}_licensed_v1.${rec.fileExtension}"
            else -> "$safe.wav"
        })
    }

    fun isToneDownloaded(context: Context, toneId: String): Boolean {
        val file = getToneFile(context, toneId)
        val bytes = recordings[toneId]?.downloadBytes
        return file.isFile && if (bytes != null) file.length() == bytes else file.length() > 1024
    }

    fun ensureToneFile(context: Context, toneId: String): File {
        if (toneId.startsWith(CustomAdhanStore.ID_PREFIX)) {
            val custom = getToneFile(context, toneId)
            return if (custom.isFile && custom.length() > 1024) custom else ensureToneFile(context, DEFAULT_TONE)
        }
        val file = getToneFile(context, toneId)
        if (!isToneDownloaded(context, toneId)) {
            val tone = getTone(toneId)
            val recording = recordings[tone.id]
            if (recording == null) writeHarmonicChimeWav(file, tone)
            else {
                val resource = checkNotNull(recording.raw) { "هذا التسجيل يحتاج إلى تنزيل أولاً" }
                val temp = File.createTempFile("adhan_", ".tmp", file.parentFile)
                try {
                    context.resources.openRawResource(resource).use { inp -> temp.outputStream().use { inp.copyTo(it) } }
                    check(temp.renameTo(file))
                } finally { temp.delete() }
            }
        }
        return file
    }

    fun canPlayOffline(context: Context, toneId: String): Boolean =
        recordings[toneId]?.downloadBytes == null || isToneDownloaded(context, toneId)

    suspend fun downloadRecording(context: Context, toneId: String): File = withContext(Dispatchers.IO) {
        val recording = recordings[toneId] ?: return@withContext ensureToneFile(context, toneId)
        val target = getToneFile(context, toneId)
        if (isToneDownloaded(context, toneId)) return@withContext target
        val commons = recording.commons
        val remote = if (commons != null) checkNotNull(AdhanCommonsCatalogue.refresh()[commons])
            else recording.remote ?: return@withContext ensureToneFile(context, toneId)
        val staging = File.createTempFile("adhan_download_", ".tmp", target.parentFile)
        val connection = URL(remote.url).openConnection() as HttpURLConnection
        connection.connectTimeout = 15_000
        connection.readTimeout = 20_000
        connection.instanceFollowRedirects = false
        connection.setRequestProperty("User-Agent", if (commons != null) AdhanCommonsCatalogue.USER_AGENT else "Anis/1.3 (licensed audio download)")
        try {
            check(connection.responseCode == HttpURLConnection.HTTP_OK &&
                connection.contentType.orEmpty().substringBefore(';').trim() == remote.expectedMime)
            var count = 0L
            val sha = MessageDigest.getInstance(remote.digestAlgorithm)
            val current = currentCoroutineContext()
            connection.inputStream.use { input ->
                staging.outputStream().use { output ->
                    val buffer = ByteArray(32 * 1024)
                    while (true) {
                        current.ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        count += read
                        check(count <= remote.expectedBytes)
                        output.write(buffer, 0, read)
                        sha.update(buffer, 0, read)
                    }
                }
            }
            current.ensureActive()
            check(count == remote.expectedBytes && sha.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) } == remote.hash)
            val audio = android.media.MediaMetadataRetriever()
            try {
                audio.setDataSource(staging.absolutePath)
                val duration = audio.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
                check((duration ?: 0L) >= 20_000)
            } finally { audio.release() }
            check(staging.renameTo(target))
            target
        } finally { connection.disconnect(); staging.delete() }
    }

    fun deleteToneFile(context: Context, toneId: String): Boolean {
        val file = getToneFile(context, toneId)
        return if (file.exists()) file.delete() else false
    }

    fun previewTone(context: Context, toneId: String, volume: Float = 0.85f): MediaPlayer? {
        return try {
            val file = ensureToneFile(context, toneId)
            MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(context, Uri.fromFile(file))
                setVolume(volume.coerceIn(0f, 1f), volume.coerceIn(0f, 1f))
                prepare()
                start()
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun writeHarmonicChimeWav(outFile: File, tone: AdhanToneOption) {
        val sampleRate = 22050
        val notes = when (tone.patternType) {
            "makkah" -> listOf(tone.baseFreqHz to 0.75, tone.baseFreqHz * 1.06 to 0.65, tone.baseFreqHz * 1.25 to 1.1)
            "madinah" -> listOf(tone.baseFreqHz to 0.65, tone.baseFreqHz * 1.189 to 0.65, tone.baseFreqHz * 1.5 to 1.0)
            "soft" -> listOf(tone.baseFreqHz to 0.9, tone.baseFreqHz * 1.25 to 1.1)
            else -> listOf(tone.baseFreqHz to 0.5, tone.baseFreqHz * 1.33 to 0.5, tone.baseFreqHz * 1.5 to 0.85)
        }
        val totalSamples = (notes.sumOf { it.second } * sampleRate).toInt()
        val pcm = ShortArray(totalSamples)
        var offset = 0
        val amplitudeBoost = if (tone.patternType == "loud") 0.85 else if (tone.patternType == "soft") 0.45 else 0.65

        for ((freq, durationSec) in notes) {
            val count = (durationSec * sampleRate).toInt()
            for (i in 0 until count) {
                if (offset + i >= totalSamples) break
                val t = i.toDouble() / sampleRate
                val attack = (t / 0.04).coerceIn(0.0, 1.0)
                val decay = exp(-2.4 * t / durationSec)
                val wave = 0.65 * sin(2.0 * PI * freq * t) +
                    0.25 * sin(2.0 * PI * freq * 2.0 * t) +
                    0.10 * sin(2.0 * PI * freq * 0.5 * t)
                val sample = (wave * attack * decay * amplitudeBoost * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                pcm[offset + i] = sample
            }
            offset += count
        }

        val dataSize = pcm.size * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(36 + dataSize)
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16)
            putShort(1)
            putShort(1)
            putInt(sampleRate)
            putInt(sampleRate * 2)
            putShort(2)
            putShort(16)
            put("data".toByteArray())
            putInt(dataSize)
        }.array()

        FileOutputStream(outFile).use { fos ->
            fos.write(header)
            val dataBuf = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
            pcm.forEach { dataBuf.putShort(it) }
            fos.write(dataBuf.array())
        }
    }
}
