package cz.cvut.fel.zan.trive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cz.cvut.fel.zan.trive.ui.navigation.AppRouter
import cz.cvut.fel.zan.trive.ui.theme.TriveTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TriveTheme{
                AppRouter()
            }
        }
    }
}