package org.droref

import android.app.Activity
import android.os.Looper
import android.view.MotionEvent
import android.widget.LinearLayout
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [30, 34])
class SliderTest {
    /** The filter panel rebuilds itself when a slider is let go: removing that slider sends it a CANCEL, which must not
     *  rebuild inside the removal (it left null children, and the next draw crashed). */
    @Test fun releaseCanRebuildTheParent() {
        val a = Robolectric.buildActivity(Activity::class.java).setup().get()
        Prefs.init(a)
        for (target in 0 until 4) {
            val panel = LinearLayout(a).apply { orientation = LinearLayout.VERTICAL }
            var builds = 0
            fun build() {
                builds++
                panel.removeAllViews()
                repeat(4) { panel.addView(Slider(a, 0.5f, {}, ::build), LinearLayout.LayoutParams(300, 50)) }
            }
            build()
            a.setContentView(panel) // attached: a detached view's posts don't run
            shadowOf(Looper.getMainLooper()).idle()
            panel.measure(0, 0); panel.layout(0, 0, 300, 200)
            val y = target * 50f + 25
            for (act in intArrayOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP))
                MotionEvent.obtain(0, 10, act, 100f, y, 0).let { panel.dispatchTouchEvent(it); it.recycle() }
            shadowOf(Looper.getMainLooper()).idle()
            assertEquals("slider $target: no null children", 4, (0 until panel.childCount).count { panel.getChildAt(it) != null })
            assertEquals("slider $target: built once more", 2, builds)
        }
    }
}
