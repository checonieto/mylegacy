package app.rork.xoa18lsfhdwhqm45gr0ar

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.AppServices
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.LocalServices
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.navigation.AppNavigation
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.theme.AppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Parchment UI: dark status- and navigation-bar icons.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        val services = AppServices.get(this)
        setContent {
            CompositionLocalProvider(LocalServices provides services) {
                AppTheme {
                    AppNavigation()
                }
            }
        }
    }
}
