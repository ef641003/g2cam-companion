package com.ef64nagaoka.g2cam

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** より鮮明に録る設定（0.1.27）：手ブレ補正の使い方・高品質の処理の見張り・シャッター速度の固定 */
class CaptureTuningTest {

    @Test
    fun stabMode() {
        assertEquals(CaptureTuning.STAB_OIS, CaptureTuning.stabModeOf("ois"))
        assertEquals(CaptureTuning.STAB_BOTH, CaptureTuning.stabModeOf(null))
        assertEquals(CaptureTuning.STAB_BOTH, CaptureTuning.stabModeOf("xyz"))
        assertEquals("光学式だけ", CaptureTuning.stabLabel(CaptureTuning.STAB_OIS))
    }

    @Test
    fun shutterValues() {
        assertEquals(0, CaptureTuning.shutterOf(77))
        assertEquals(250, CaptureTuning.shutterOf(250))
        assertEquals(4_000_000L, CaptureTuning.shutterNs(250))
        assertEquals(0L, CaptureTuning.shutterNs(0))
        assertEquals("1/125 秒", CaptureTuning.shutterLabel(125))
        assertEquals("オフ（端末の自動）", CaptureTuning.shutterLabel(0))
    }

    @Test
    fun shutterBlocked() {
        val modes = intArrayOf(0, 1, 2)
        val range = 10_000L..1_000_000_000L
        assertNull(CaptureTuning.shutterBlockedReason(250, 30, modes, false, range))
        assertNull(CaptureTuning.shutterBlockedReason(60, 60, modes, false, range))
        // オフ・非対応（null・露光時間優先なし）・暗い・範囲外
        assertEquals("オフ", CaptureTuning.shutterBlockedReason(0, 30, modes, false, range))
        assertTrue(CaptureTuning.shutterBlockedReason(250, 30, null, false, range)!!.contains("対応していません"))
        assertTrue(CaptureTuning.shutterBlockedReason(250, 30, intArrayOf(0, 1), false, range)!!.contains("対応していません"))
        assertTrue(CaptureTuning.shutterBlockedReason(250, 30, modes, true, range)!!.contains("暗い"))
        assertTrue(CaptureTuning.shutterBlockedReason(500, 30, modes, false, 5_000_000L..1_000_000_000L)!!.contains("範囲外"))
        // 1 コマより長い露光（1/60 秒で 120fps）は使わない
        assertTrue(CaptureTuning.shutterBlockedReason(60, 120, modes, false, range)!!.contains("1 コマ"))
    }

    @Test
    fun hqGuardDropsAfterHold() {
        val g = CaptureTuning.HqGuard(30)
        assertFalse(g.feed(29.8, 0))
        assertFalse(g.feed(25.0, 1000)) // 落ち始め
        assertFalse(g.feed(25.0, 2000))
        assertFalse(g.feed(25.0, 3500)) // まだ 2.5 秒
        assertTrue(g.feed(25.0, 4100)) // 3 秒続いた
        assertTrue(g.dropped)
        assertFalse(g.feed(10.0, 5000)) // 一度だけ知らせる
    }

    @Test
    fun hqGuardIgnoresBriefDips() {
        val g = CaptureTuning.HqGuard(60)
        assertFalse(g.feed(50.0, 0))
        assertFalse(g.feed(50.0, 2000))
        assertFalse(g.feed(59.0, 2500)) // 戻った
        assertFalse(g.feed(50.0, 3000))
        assertFalse(g.feed(50.0, 5500))
        assertFalse(g.dropped)
        // 0 は数えない（カメラが止まっている）
        assertFalse(g.feed(0.0, 9000))
        assertFalse(g.dropped)
    }

    @Test
    fun capsSummary() {
        val s = CaptureTuning.capsSummary(
            "0", 3, intArrayOf(0, 1, 2), intArrayOf(0, 1, 2), intArrayOf(1, 2), intArrayOf(0, 1), intArrayOf(0, 1, 2),
            intArrayOf(0, 1, 2), 10_000L..500_000_000L, 50..6400, 3,
        )
        assertTrue(s.contains("段階 LEVEL_3"))
        assertTrue(s.contains("ノイズ低減 なし・速さ・高品質"))
        assertTrue(s.contains("AE の優先 なし・感度優先・露光時間優先"))
        assertTrue(s.contains("露光 1/100000 秒〜0.5 秒") || s.contains("露光 1/100000 秒〜1/2 秒"))
        assertTrue(s.contains("ISO 50〜6400"))
        assertTrue(s.contains("物理カメラ 3 本"))
        val none = CaptureTuning.capsSummary("1", null, null, intArrayOf(), null, null, null, null, null, null, 0)
        assertTrue(none.contains("AE の優先 非対応"))
        assertTrue(none.contains("輪郭 なし"))
    }
}
