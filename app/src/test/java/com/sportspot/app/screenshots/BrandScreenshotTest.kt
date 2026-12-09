package com.sportspot.app.screenshots

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.sportspot.app.core.designsystem.components.brand.BrandLockup
import com.sportspot.app.core.designsystem.components.brand.BrandMarkTile
import com.sportspot.app.core.designsystem.components.brand.BrandSurface
import com.sportspot.app.core.designsystem.components.image.RemoteImage
import com.sportspot.app.core.designsystem.components.sport.SportBadge
import com.sportspot.app.core.designsystem.components.state.EmptyState
import com.sportspot.app.core.model.Sport
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The brand building blocks on one page, in light, dark, large Greek text and tablet. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class)
class BrandScreenshotTest {

    @Test
    fun brandSheet() = captureAllVariants("brand_sheet") {
        // Surface sets the content colour for the theme, as the app's Scaffold does.
        Surface(color = MaterialTheme.colorScheme.background) { BrandSheet() }
    }
}

@Composable
private fun BrandSheet() {
    Column(
        Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            BrandMarkTile(size = 72.dp)
            BrandMarkTile(size = 48.dp)
            BrandMarkTile(size = 32.dp)
        }
        BrandLockup(markSize = 36.dp, style = MaterialTheme.typography.headlineMedium)
        BrandSurface(Modifier.fillMaxWidth().height(140.dp), shape = RoundedCornerShape(28.dp)) {
            Column(Modifier.padding(20.dp)) {
                BrandLockup(onDark = true, markSize = 28.dp)
                Text("Book. Play. Repeat.", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 12.dp))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { Sport.entries.forEach { SportBadge(it, size = 40.dp) } }
        RemoteImage(url = null, contentDescription = null, modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(16.dp)))
        EmptyState(icon = Icons.Outlined.EventBusy, title = "No bookings yet", message = "Your upcoming games will show up here.")
        Text("Κλείσε γήπεδο 19:00 – 3:1", style = MaterialTheme.typography.titleLarge)
        Text("Body text in Inter · Κείμενο σε Inter · €24.00", style = MaterialTheme.typography.bodyLarge)
    }
}
