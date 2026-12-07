package com.tacticalhud.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class LearnedDataTest {
    // Unit tests run with the module (android/app) as working directory.
    private val heroes = LearnedData.parseHeroes(File("../../hud-data.js").readText())

    @Test
    fun parsesWholeRosterFromThePage() {
        assertEquals(133, heroes.values.toSet().size)
    }

    @Test
    fun iconFileNamesResolveToHeroIds() {
        val cases = mapOf(
            "Yu Zhong.png" to "yuzhong",
            "x.borg_icon.webp" to "xborg",
            "Chang'e-portrait.jpg" to "change",
            "Popol and Kupa.png" to "popolkupa",
            "popolkupa.png" to "popolkupa",
            "Yi Sun-shin.png" to "yisunshin",
            "Lapu-Lapu avatar 2.png" to "lapulapu",
            "hero_hirara.png" to "hirara",
            "LUO YI.PNG" to "luoyi",
        )
        for ((file, id) in cases) assertEquals(file, id, LearnedData.heroForFileName(file, heroes))
    }

    @Test
    fun unknownFileNamesAreRejected() {
        assertNull(LearnedData.heroForFileName("screenshot_2026.png", heroes))
        assertNull(LearnedData.heroForFileName("Dori.png", heroes)) // not in the roster yet
    }

    @Test
    fun backupEntriesMustBePlainTemplateNames() {
        assertTrue(TemplateStore.FILE_NAME.matches("pick__hirara__1764660000000123.fp"))
        assertTrue(TemplateStore.FILE_NAME.matches("ban__xborg__1764660000000.fp"))
        assertTrue(TemplateStore.FILE_NAME.matches("belerick__1764660000000.fp")) // v1 legacy
        // Anything that could escape the templates folder or isn't ours is refused.
        assertFalse(TemplateStore.FILE_NAME.matches("../pick__hirara__1.fp"))
        assertFalse(TemplateStore.FILE_NAME.matches("pick__hirara__1.fp/../../x"))
        assertFalse(TemplateStore.FILE_NAME.matches("evil__hirara__1.fp"))
        assertFalse(TemplateStore.FILE_NAME.matches("pick__Hirara__1.fp"))
        assertFalse(TemplateStore.FILE_NAME.matches("draft_marker.fp"))
    }

    @Test
    fun mirrorFlipsLeftRightAndIsItsOwnInverse() {
        val v = FloatArray(Fingerprint.LEN) { it.toFloat() }
        val m = Fingerprint.mirror(v)
        val s = Fingerprint.SIZE
        // Pixel (x=0, y=3) moves to (x=SIZE-1, y=3), all channels.
        for (c in 0 until 3) assertEquals(v[(3 * s + 0) * 3 + c], m[(3 * s + s - 1) * 3 + c])
        assertTrue(v.contentEquals(Fingerprint.mirror(m)))
    }
}
