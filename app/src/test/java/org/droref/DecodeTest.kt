package org.droref

import android.graphics.Bitmap
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.math.max

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DecodeTest {
    private fun image(w: Int, h: Int) = File.createTempFile("droref", ".png").apply {
        deleteOnExit()
        outputStream().use { Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
    private fun size(f: File, side: Int, exact: Boolean) = decode(f, side, exact)!!.let { it.width to it.height }

    @Test fun theBoardGetsTheQualitySettingAndExportsKeepTheirPixels() {
        val f = image(400, 300)
        assertEquals(256 to 192, size(f, 256, true))   // used to stay 400 x 300
        assertEquals(400 to 300, size(f, 256, false))  // export
        assertEquals(128 to 96, size(f, 128, true))    // halved, then scaled
        assertEquals(400 to 300, size(f, 2048, true))  // never enlarged
        assertEquals(256, max(size(image(30, 400), 256, true).first, size(image(30, 400), 256, true).second))
    }
}
