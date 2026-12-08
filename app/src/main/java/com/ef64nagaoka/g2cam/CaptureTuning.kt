package com.ef64nagaoka.g2cam

/**
 * 録画をより鮮明にする設定（0.1.27。Xiaomi 18 Pro Max 向けの案 1・2・3）。Android に頼らない（単体試験あり）。
 *
 * 案 1 手ブレ補正：光学式（OIS）だけにする。電子式（EIS）は画面の周りを削って拡大するので、そのぶん細かさが落ちる
 * 案 2 動画の処理（ノイズ低減・輪郭・色収差の補正）を高品質に。録画中に fps が落ちたら、その組み方では標準に戻す
 * 案 3 シャッター速度を固定（Android 16 の AE の優先モード「露光時間優先」。明るさは ISO で合わせる）。暗いときは使わない
 */
object CaptureTuning {

    // ── 案 1 ──
    /** 手ブレ補正の使い方：両方（これまでどおり。光学＋電子） */
    const val STAB_BOTH = "both"
    /** 光学式だけ（電子式は使わない） */
    const val STAB_OIS = "ois"

    fun stabModeOf(v: String?): String = if (v == STAB_OIS) STAB_OIS else STAB_BOTH

    fun stabLabel(mode: String): String = if (mode == STAB_OIS) "光学式だけ" else "光学式＋電子式"

    // ── 案 3 ──
    /** 選べるシャッター速度（分母。0 はオフ＝端末の自動） */
    val SHUTTERS = intArrayOf(0, 60, 125, 250, 500)

    fun shutterOf(v: Int): Int = if (SHUTTERS.contains(v)) v else 0

    fun shutterLabel(denom: Int): String = if (denom <= 0) "オフ（端末の自動）" else "1/$denom 秒"

    /** 露光時間（ナノ秒） */
    fun shutterNs(denom: Int): Long = if (denom <= 0) 0L else 1_000_000_000L / denom

    /** 端末の AE の優先モードの値（Android 16。CameraMetadata の定数と同じ） */
    const val AE_PRIORITY_OFF = 0
    const val AE_PRIORITY_EXPOSURE_TIME = 2

    /**
     * シャッター速度を固定できるか。できなければ理由（できれば null）。
     * - 端末が「露光時間優先」に対応していない
     * - 1 コマの時間より長い露光は fps を下げるので使わない（1/60 は 60fps まで）
     * - 暗いときは ISO が上がりきって暗く・粗くなるので使わない
     */
    fun shutterBlockedReason(denom: Int, fps: Int, availablePriorityModes: IntArray?, dark: Boolean, exposureRangeNs: LongRange?): String? = when {
        denom <= 0 -> "オフ"
        availablePriorityModes == null || !availablePriorityModes.contains(AE_PRIORITY_EXPOSURE_TIME) -> "この端末はシャッター速度の固定（Android 16 の露光時間優先）に対応していません"
        denom < fps -> "1/$denom 秒は ${fps}fps の 1 コマより長いので使いません"
        exposureRangeNs != null && shutterNs(denom) !in exposureRangeNs -> "1/$denom 秒はこのカメラの露光時間の範囲外です"
        dark -> "暗いので使いません（明るくなったら固定します）"
        else -> null
    }

    // ── 案 2 ──
    /**
     * 高品質の処理で fps が落ちていないかの見張り。録画中に、届く fps が目標の 0.9 倍を下回る状態が 3 秒続いたら「落ちた」。
     * 一度落ちたらその録画の間は戻さない（行ったり来たりさせない）
     */
    class HqGuard(private val targetFps: Int, private val holdMs: Long = 3000L, private val ratio: Double = 0.9) {
        private var lowSince = 0L
        var dropped = false
            private set
        var lastFps = 0.0
            private set

        /** 1 秒ごとの実測の fps を入れる。いま落ちたと決まったら true（1 回だけ） */
        fun feed(fps: Double, now: Long): Boolean {
            if (dropped) return false
            lastFps = fps
            if (fps <= 0.0) return false
            if (fps < targetFps * ratio) {
                if (lowSince == 0L) lowSince = now
                if (now - lowSince >= holdMs) {
                    dropped = true
                    return true
                }
            } else {
                lowSince = 0L
            }
            return false
        }
    }

    // ── 端末が外部アプリに出している機能の一覧 ──
    private fun names(modes: IntArray?, table: Map<Int, String>): String =
        if (modes == null) "不明" else if (modes.isEmpty()) "なし" else modes.joinToString("・") { table[it] ?: it.toString() }

    private val NR = mapOf(0 to "なし", 1 to "速さ", 2 to "高品質", 3 to "最小", 4 to "ZSL")
    private val EDGE = mapOf(0 to "なし", 1 to "速さ", 2 to "高品質", 3 to "ZSL")
    private val ABER = mapOf(0 to "なし", 1 to "速さ", 2 to "高品質")
    private val OIS = mapOf(0 to "なし", 1 to "あり")
    private val EIS = mapOf(0 to "なし", 1 to "通常", 2 to "強")
    private val PRIO = mapOf(0 to "なし", 1 to "感度優先", 2 to "露光時間優先")
    private val LEVEL = mapOf(0 to "LIMITED", 1 to "FULL", 2 to "LEGACY", 3 to "LEVEL_3", 4 to "EXTERNAL")

    /** 1 行の要約（ログに出す） */
    fun capsSummary(
        cameraId: String,
        hwLevel: Int?,
        nr: IntArray?,
        edge: IntArray?,
        aberration: IntArray?,
        ois: IntArray?,
        eis: IntArray?,
        aePriority: IntArray?,
        exposureRangeNs: LongRange?,
        isoRange: IntRange?,
        physicalCount: Int,
    ): String = buildString {
        append("カメラ $cameraId の機能：")
        append("段階 ${hwLevel?.let { LEVEL[it] ?: it.toString() } ?: "不明"}")
        append("・ノイズ低減 ${names(nr, NR)}")
        append("・輪郭 ${names(edge, EDGE)}")
        append("・色収差 ${names(aberration, ABER)}")
        append("・光学手ブレ ${names(ois, OIS)}")
        append("・電子手ブレ ${names(eis, EIS)}")
        append("・AE の優先 ${if (aePriority == null) "非対応（Android 16 未満か端末が出していない）" else names(aePriority, PRIO)}")
        if (exposureRangeNs != null) append("・露光 ${nsLabel(exposureRangeNs.first)}〜${nsLabel(exposureRangeNs.last)}")
        if (isoRange != null) append("・ISO ${isoRange.first}〜${isoRange.last}")
        append("・物理カメラ $physicalCount 本")
    }

    fun nsLabel(ns: Long): String = when {
        ns <= 0 -> "?"
        ns >= 1_000_000_000L -> String.format("%.1f 秒", ns / 1e9)
        else -> "1/${Math.round(1e9 / ns)} 秒"
    }
}
