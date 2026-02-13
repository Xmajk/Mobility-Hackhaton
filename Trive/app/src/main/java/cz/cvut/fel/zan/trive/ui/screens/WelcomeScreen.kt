package cz.cvut.fel.zan.trive.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import cz.cvut.fel.zan.trive.R
import kotlinx.coroutines.delay

@Composable
fun WelcomeScreen(
    modifier: Modifier = Modifier,
    onNavigate:()->Unit,
){
    Box(modifier = modifier.background(Color(0xFF023792)).fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.logo),
            contentDescription = "SplashScreen",
            modifier = modifier.fillMaxSize()
        )
    }
    LaunchedEffect(Unit) {
        delay(1500L)
        onNavigate()
    }
}