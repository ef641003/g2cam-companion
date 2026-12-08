package com.ef64nagaoka.g2cam

import android.content.Context

/** 小さな設定の保存 */
object Prefs {
    private const val NAME = "g2cam"
    private const val KEY_AUTO_STOP = "autoStop"
    private const val KEY_SAVE_TREE = "saveTree"
    private const val KEY_HQ = "highQuality"
    private const val KEY_STANDBY = "standby"
    private const val KEY_STAB = "stabilization"
    private const val KEY_PREROLL = "preRoll"
    private const val KEY_PREROLL_SEC = "preRollSeconds"
    private const val KEY_STREAM_FPS = "streamFps"
    private const val KEY_IDLE_CAMERA_OFF = "idleCameraOff"
    private const val KEY_IDLE_SENSOR_FPS = "idleSensorFps"
    private const val KEY_EXT_ON_DEMAND = "extensionOnDemand"
    private const val KEY_STANDBY_OVERLAY_ALWAYS = "standbyOverlayAlways"
    private const val KEY_STANDBY_STARTS = "standbyStarts"
    private const val KEY_LAST_UPDATE_CHECK = "lastUpdateCheck"
    private const val KEY_HEAT_STOP_TEMP = "heatStopTemp"
    private const val KEY_HEAT_STOP_THERMAL = "heatStopThermal"
    private const val KEY_HEAT_HOT_THERMAL = "heatHotThermal"
    private const val KEY_LOW_LIGHT = "lowLightAuto"
    private const val KEY_LOW_LIGHT_NIGHT = "lowLightNight"
    private const val KEY_LOW_LIGHT_VIDEO = "lowLightVideo"
    private const val KEY_LOW_LIGHT_VIDEO_MIN = "lowLightVideoMin"
    private const val KEY_LOW_LIGHT_LEVEL = "lowLightLevel"
    private const val KEY_LAST_REC = "lastRecordOptions"
    private const val KEY_HDR_VIDEO = "hdrVideo"
    private const val KEY_STAB_MODE = "stabMode"
    private const val KEY_HQ_VIDEO = "hqVideo"
    private const val KEY_SHUTTER = "shutterDenom"

    private fun sp(context: Context) = context.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    /** G2 カメラ側の終了に合わせて自動で止める（終了の合図、または応答の途絶え） */
    fun autoStop(context: Context): Boolean = sp(context).getBoolean(KEY_AUTO_STOP, true)

    fun setAutoStop(context: Context, value: Boolean) {
        sp(context).edit().putBoolean(KEY_AUTO_STOP, value).apply()
    }

    /** 保存先に選んだフォルダ（ドキュメントツリーの URI 文字列）。null なら既定（DCIM/G2Camera） */
    fun saveTree(context: Context): String? = sp(context).getString(KEY_SAVE_TREE, null)

    fun setSaveTree(context: Context, uri: String?) {
        sp(context).edit().apply { if (uri == null) remove(KEY_SAVE_TREE) else putString(KEY_SAVE_TREE, uri) }.apply()
    }

    /** 静止画を端末のカメラ拡張（HDR・夜景・オート）で撮る。非対応の端末では自動で通常撮影になる */
    fun highQuality(context: Context): Boolean = sp(context).getBoolean(KEY_HQ, true)

    fun setHighQuality(context: Context, value: Boolean) {
        sp(context).edit().putBoolean(KEY_HQ, value).apply()
    }

    /** G2 カメラの起動を待つ「待機」を常駐させる */
    fun standby(context: Context): Boolean = sp(context).getBoolean(KEY_STANDBY, false)

    fun setStandby(context: Context, value: Boolean) {
        sp(context).edit().putBoolean(KEY_STANDBY, value).apply()
    }

    /** 手ブレ補正（光学式があれば静止画・配信で、動画は電子式も）を使う */
    fun stabilization(context: Context): Boolean = sp(context).getBoolean(KEY_STAB, true)

    fun setStabilization(context: Context, value: Boolean) {
        sp(context).edit().putBoolean(KEY_STAB, value).apply()
    }

    /**
     * 遡り録画（G2 録画が開いている間は短い切れ端を録り続け、録画を始めたときに直前の数秒もつなぐ）。
     * 待機中もカメラ（と音声ありならマイク）で録り続けるので、電池と発熱が増える。既定はオフ
     */
    fun preRoll(context: Context): Boolean = sp(context).getBoolean(KEY_PREROLL, false)

    fun setPreRoll(context: Context, value: Boolean) {
        sp(context).edit().putBoolean(KEY_PREROLL, value).apply()
    }

    /** 遡る秒数（5 / 10 / 15 / 30） */
    fun preRollSeconds(context: Context): Int = sp(context).getInt(KEY_PREROLL_SEC, 10).coerceIn(3, 60)

    fun setPreRollSeconds(context: Context, value: Int) {
        sp(context).edit().putInt(KEY_PREROLL_SEC, value.coerceIn(3, 60)).apply()
    }

    // ── 負荷を抑える設定（0.1.12）。録画の画質には関わらない ──

    /** メガネへ配信する映像の上限 fps（メガネには 5〜9fps しか送れないので 15 で足りる。30 は以前の動き） */
    fun streamFps(context: Context): Int = sp(context).getInt(KEY_STREAM_FPS, 15).coerceIn(5, 30)

    fun setStreamFps(context: Context, value: Int) {
        sp(context).edit().putInt(KEY_STREAM_FPS, value.coerceIn(5, 30)).apply()
    }

    /** 誰も映像を取りに来なくなったら（20 秒）カメラを閉じる。次の要求で開き直す（1 秒ほど待たせる） */
    fun idleCameraOff(context: Context): Boolean = sp(context).getBoolean(KEY_IDLE_CAMERA_OFF, true)

    fun setIdleCameraOff(context: Context, value: Boolean) {
        sp(context).edit().putBoolean(KEY_IDLE_CAMERA_OFF, value).apply()
    }

    /** 配信＋撮影だけのとき（録画の準備中・録画中ではないとき）はセンサーを 15fps にして ISP の仕事を減らす */
    fun idleSensorFps(context: Context): Boolean = sp(context).getBoolean(KEY_IDLE_SENSOR_FPS, true)

    fun setIdleSensorFps(context: Context, value: Boolean) {
        sp(context).edit().putBoolean(KEY_IDLE_SENSOR_FPS, value).apply()
    }

    /** 静止画の高画質（端末のカメラ拡張）は撮影の前後だけ使い、待機中は通常の組み方にする（拡張は待機中も処理が走って重い） */
    fun extensionOnDemand(context: Context): Boolean = sp(context).getBoolean(KEY_EXT_ON_DEMAND, true)

    fun setExtensionOnDemand(context: Context, value: Boolean) {
        sp(context).edit().putBoolean(KEY_EXT_ON_DEMAND, value).apply()
    }

    /** 待機モードで透明な窓を出し続ける（false なら起動要求のときだけ出す） */
    fun standbyOverlayAlways(context: Context): Boolean = sp(context).getBoolean(KEY_STANDBY_OVERLAY_ALWAYS, true)

    fun setStandbyOverlayAlways(context: Context, value: Boolean) {
        sp(context).edit().putBoolean(KEY_STANDBY_OVERLAY_ALWAYS, value).apply()
    }

    /** 待機サービスが始まった時刻を残す（システムに何度も再起動されていないかを見るため。直近 20 回） */
    fun noteStandbyStart(context: Context) {
        val now = System.currentTimeMillis()
        val list = standbyStarts(context).filter { now - it < 24 * 3600_000L }.takeLast(19) + now
        sp(context).edit().putString(KEY_STANDBY_STARTS, list.joinToString(",")).apply()
    }

    private fun standbyStarts(context: Context): List<Long> =
        sp(context).getString(KEY_STANDBY_STARTS, "")?.split(',')?.mapNotNull { it.toLongOrNull() } ?: emptyList()

    fun standbyStartsWithin(context: Context, ms: Long): Int {
        val now = System.currentTimeMillis()
        return standbyStarts(context).count { now - it < ms }
    }

    /** 最後に配布ページを確かめた時刻（エポックミリ秒） */
    fun lastUpdateCheck(context: Context): Long = sp(context).getLong(KEY_LAST_UPDATE_CHECK, 0L)

    fun setLastUpdateCheck(context: Context, at: Long) {
        sp(context).edit().putLong(KEY_LAST_UPDATE_CHECK, at).apply()
    }

    // ── 高温の判定（0.1.15。利用者が選べる） ──

    /**
     * 録画を止める電池の温度（度）。0 = G2 アプリの設定に従う（G2 録画は自分の設定、G2 カメラは温度では止めない）、
     * -1 = 温度では止めない、38〜60 = その温度で止める
     */
    fun heatStopTemp(context: Context): Int = sp(context).getInt(KEY_HEAT_STOP_TEMP, 0).let { if (it == 0 || it == -1) it else it.coerceIn(38, 60) }

    fun setHeatStopTemp(context: Context, value: Int) {
        sp(context).edit().putInt(KEY_HEAT_STOP_TEMP, value).apply()
    }

    /** 録画を止める発熱の段階（Android の PowerManager の段階 3〜6）。0 = 段階では止めない。既定 4（危険） */
    fun heatStopThermal(context: Context): Int = sp(context).getInt(KEY_HEAT_STOP_THERMAL, 4).let { if (it == 0) 0 else it.coerceIn(2, 6) }

    fun setHeatStopThermal(context: Context, value: Int) {
        sp(context).edit().putInt(KEY_HEAT_STOP_THERMAL, value).apply()
    }

    /** 「熱い」とみなす発熱の段階（配信の fps を半分・録画の準備と遡り録画の録りためを休む）。0 = 使わない。既定 3（重い） */
    fun heatHotThermal(context: Context): Int = sp(context).getInt(KEY_HEAT_HOT_THERMAL, 3).let { if (it == 0) 0 else it.coerceIn(1, 6) }

    fun setHeatHotThermal(context: Context, value: Int) {
        sp(context).edit().putInt(KEY_HEAT_HOT_THERMAL, value).apply()
    }

    // ── 低照度（0.1.19。G2 カメラ・G2 録画の両方に効く） ──

    /** 暗いときは自動で低照度撮影にする（露光を長めにする。写真・メガネの映像。録画は lowLightVideo） */
    fun lowLightAuto(context: Context): Boolean = sp(context).getBoolean(KEY_LOW_LIGHT, true)

    fun setLowLightAuto(context: Context, value: Boolean) {
        sp(context).edit().putBoolean(KEY_LOW_LIGHT, value).apply()
    }

    /** 暗いときの写真は端末の夜景機能（カメラ拡張の Night）で撮る。非対応の端末では露光を長めにするだけ */
    fun lowLightNight(context: Context): Boolean = sp(context).getBoolean(KEY_LOW_LIGHT_NIGHT, true)

    fun setLowLightNight(context: Context, value: Boolean) {
        sp(context).edit().putBoolean(KEY_LOW_LIGHT_NIGHT, value).apply()
    }

    /** 録画も暗いときは明るさを優先する（暗いほど fps が下がる。最低 7fps）。利用者の選択で既定オン */
    /** 録画も暗いときは明るさを優先するか（0.1.20 からは下限の選択。下げない = false） */
    fun lowLightVideo(context: Context): Boolean = lowLightVideoMin(context) != 0

    /**
     * 暗いときの録画の fps の下限（0.1.20）：7 = 明るさ優先（既定）、15 = バランス、0 = 下げない。
     * まだ選んでいなければ、0.1.19 の「録画も明るさ優先」のオン/オフから決める
     */
    fun lowLightVideoMin(context: Context): Int {
        val p = sp(context)
        if (!p.contains(KEY_LOW_LIGHT_VIDEO_MIN)) return if (p.getBoolean(KEY_LOW_LIGHT_VIDEO, true)) LowLight.RECORDING_MIN_FPS else 0
        return LowLight.videoMinOf(p.getInt(KEY_LOW_LIGHT_VIDEO_MIN, LowLight.RECORDING_MIN_FPS))
    }

    fun setLowLightVideoMin(context: Context, value: Int) {
        val v = LowLight.videoMinOf(value)
        sp(context).edit().putInt(KEY_LOW_LIGHT_VIDEO_MIN, v).putBoolean(KEY_LOW_LIGHT_VIDEO, v != 0).apply()
    }

    /** 暗いとみなす明るさの段階（0 = 早め、1 = ふつう、2 = 遅め。LowLight.LEVELS） */
    fun lowLightLevel(context: Context): Int = sp(context).getInt(KEY_LOW_LIGHT_LEVEL, 1).coerceIn(0, LowLight.LEVELS.size - 1)

    fun setLowLightLevel(context: Context, value: Int) {
        sp(context).edit().putInt(KEY_LOW_LIGHT_LEVEL, value.coerceIn(0, LowLight.LEVELS.size - 1)).apply()
    }

    /** 録画を HDR（10bit HLG）で録る（0.1.23。既定オフ。G2 カメラ・G2 録画・単体の録画のすべてに効く） */
    fun hdrVideo(context: Context): Boolean = sp(context).getBoolean(KEY_HDR_VIDEO, false)

    fun setHdrVideo(context: Context, on: Boolean) {
        sp(context).edit().putBoolean(KEY_HDR_VIDEO, on).apply()
    }

    /** 録画の手ブレ補正の使い方（0.1.27。CaptureTuning.STAB_BOTH ＝これまでどおり／STAB_OIS ＝光学式だけ） */
    fun stabMode(context: Context): String = CaptureTuning.stabModeOf(sp(context).getString(KEY_STAB_MODE, CaptureTuning.STAB_BOTH))

    fun setStabMode(context: Context, v: String) {
        sp(context).edit().putString(KEY_STAB_MODE, CaptureTuning.stabModeOf(v)).apply()
    }

    /** 録画中の映像の処理（ノイズ低減・輪郭・色収差）を高品質にする（0.1.27。既定オン。fps が落ちたら自動で標準に戻す） */
    fun hqVideo(context: Context): Boolean = sp(context).getBoolean(KEY_HQ_VIDEO, true)

    fun setHqVideo(context: Context, on: Boolean) {
        sp(context).edit().putBoolean(KEY_HQ_VIDEO, on).apply()
    }

    /** 録画中のシャッター速度の固定（0.1.27。分母。0 はオフ＝既定） */
    fun shutterDenom(context: Context): Int = CaptureTuning.shutterOf(sp(context).getInt(KEY_SHUTTER, 0))

    fun setShutterDenom(context: Context, v: Int) {
        sp(context).edit().putInt(KEY_SHUTTER, CaptureTuning.shutterOf(v)).apply()
    }

    /**
     * コンパニオン単体で録るときの頼み方（0.1.21）：G2 アプリが最後に頼んだ画質・音声・静止画・fps・細かさ・止める温度。
     * まだ G2 アプリで録っていなければフル HD・音声あり・30fps・標準・47 度
     */
    fun lastRecordOptions(context: Context): StartOptions {
        val j = try {
            org.json.JSONObject(sp(context).getString(KEY_LAST_REC, null) ?: "{}")
        } catch (_: Exception) {
            org.json.JSONObject()
        }
        return StartOptions(
            audio = j.optBoolean("audio", true),
            quality = j.optString("quality", "fhd"),
            maxMs = 0L,
            still = j.optBoolean("still", false),
            continuous = false,
            stopTempC = j.optDouble("stopTempC", 47.0).let { if (it.isNaN()) 47.0 else it },
            minFreeBytes = 500L * 1024L * 1024L,
            fps = VideoTuning.fpsOf(j.optInt("fps", 30)),
            bitrate = VideoTuning.levelOf(j.optString("bitrate", VideoTuning.STD)),
            origin = ORIGIN_COMPANION,
        )
    }

    fun setLastRecordOptions(context: Context, o: StartOptions) {
        val j = org.json.JSONObject()
            .put("audio", o.audio).put("quality", o.quality).put("still", o.still)
            .put("stopTempC", o.stopTempC).put("fps", o.fps).put("bitrate", o.bitrate)
        sp(context).edit().putString(KEY_LAST_REC, j.toString()).apply()
    }

    /** 単体の録画で使う設定の説明（画面用） */
    fun describeLastRecord(context: Context): String {
        val o = lastRecordOptions(context)
        val q = mapOf("uhd" to "4K", "fhd" to "フル HD", "hd" to "HD", "sd" to "SD")[o.quality] ?: o.quality
        val known = sp(context).contains(KEY_LAST_REC)
        return "$q・${o.fps}fps・細かさ ${VideoTuning.label(o.bitrate)}・音声${if (o.audio) "あり" else "なし"}" +
            if (known) "（G2 アプリで最後に使った設定）" else "（まだ G2 アプリで録っていないので既定）"
    }

    /** 実際に使う「録画を止める温度」。app は G2 アプリが頼んできた温度（0 で止めない）。0.0 なら温度では止めない */
    fun effectiveStopTemp(context: Context, app: Double): Double = when (val v = heatStopTemp(context)) {
        0 -> app
        -1 -> 0.0
        else -> v.toDouble()
    }

    /** 録画の組み方の記憶：向き・画質・静止画の有無ごとに、頼んだ画質が通った手ブレ補正のモード（0〜2） */
    private fun planKey(facing: String, quality: String, still: Boolean) = "plan:$facing:$quality:${if (still) "s" else "n"}"

    fun planEis(context: Context, facing: String, quality: String, still: Boolean): Int? {
        val v = sp(context).getInt(planKey(facing, quality, still), -1)
        return if (v in 0..2) v else null
    }

    fun setPlanEis(context: Context, facing: String, quality: String, still: Boolean, eis: Int) {
        sp(context).edit().putInt(planKey(facing, quality, still), eis).apply()
    }

    /**
     * 60fps の組み方の記憶（0.1.20）：向き・画質・静止画の有無・手ブレ補正の設定ごとに、60fps が通った手ブレ補正のモード（0〜2）。
     * 通らなかったことは覚えない（その場かぎりの理由かもしれないので、サービスを始め直したら確かめ直す）
     */
    fun plan60Key(facing: String, quality: String, still: Boolean, stabOn: Boolean) =
        "plan60:$facing:$quality:${if (still) "s" else "n"}:${if (stabOn) "stab" else "nostab"}"

    fun plan60(context: Context, key: String): Int? {
        val v = sp(context).getInt(key, -1)
        return if (v in 0..2) v else null
    }

    fun setPlan60(context: Context, key: String, eis: Int) {
        sp(context).edit().putInt(key, eis).apply()
    }

    fun clearPlan60(context: Context, key: String) {
        sp(context).edit().remove(key).apply()
    }
}
