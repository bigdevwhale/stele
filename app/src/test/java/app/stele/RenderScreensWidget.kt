package app.stele

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Draws the word widget's layout (#3) to a PNG (`-Prender`), as a launcher would show it. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "xhdpi")
class RenderScreensWidget {
    @Test fun widget() {
        val c = ApplicationProvider.getApplicationContext<android.content.Context>()
        val v = LayoutInflater.from(c).inflate(R.layout.widget_word, null)
        v.findViewById<TextView>(R.id.w_label).text = "НАХОДКА · ИСПАНСКИЙ"
        v.findViewById<TextView>(R.id.w_front).text = "despacio"
        v.findViewById<TextView>(R.id.w_back).text = "медленно, не спеша"
        val d = c.resources.displayMetrics.density
        val w = (330 * d).toInt(); val h = (110 * d).toInt()
        v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
        v.layout(0, 0, w, h)
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        Canvas(b).apply { drawColor(0xFF7A8C9E.toInt()); v.draw(this) }
        val out = File(System.getProperty("render.out") ?: "build/art").apply { mkdirs() }
        File(out, "widget.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
