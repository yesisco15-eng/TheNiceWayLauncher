package net.millida.launcher.core.game

import java.io.File
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue

class NarratorStubTest {
    private fun cp(vararg names: String) = names.map { File("/g/libraries/$it") }

    @Test
    fun oldLibraryIsLeftAlone() {
        assertFalse(NarratorStub.needed(cp("com/mojang/text2speech/1.16.7/text2speech-1.16.7.jar")))
        assertFalse(NarratorStub.needed(cp("com/mojang/text2speech/1.10.3/text2speech-1.10.3.jar")))
    }

    @Test
    fun brokenLibrariesGetTheStub() {
        for (v in listOf("1.17.9", "1.18.11", "1.19.12")) {
            assertTrue(v, NarratorStub.needed(cp("a/b.jar", "com/mojang/text2speech/$v/text2speech-$v.jar")))
        }
    }

    @Test
    fun noLibraryNoStub() {
        assertFalse(NarratorStub.needed(cp("a/b.jar", "minecraft.jar")))
        assertFalse(NarratorStub.needed(emptyList()))
    }

    @Test
    fun versionsCompareNumerically() {
        assertEquals(1, NarratorStub.compare("1.18.11", "1.17.9"))
        assertEquals(-1, NarratorStub.compare("1.9.0", "1.17.9"))
        assertEquals(0, NarratorStub.compare("1.17.9", "1.17.9"))
    }
}
