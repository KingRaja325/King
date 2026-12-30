package com.jarvis.assistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvis.assistant.ui.orb.Orb
import com.jarvis.assistant.ui.orb.OrbState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Home() }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Home() {
    var state by remember { mutableStateOf(OrbState.STANDBY) }
    Box(Modifier.fillMaxSize().background(Color.Black), Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Orb(state, if (state == OrbState.STANDBY) 0f else 0.6f, Modifier.size(320.dp))
            // Long-press the status line to preview the next orb state.
            BasicText(
                state.name.lowercase(),
                Modifier.combinedClickable(onClick = {}, onLongClick = {
                    state = OrbState.entries[(state.ordinal + 1) % OrbState.entries.size]
                }).padding(16.dp),
                style = TextStyle(
                    color = Color(0xFF808080), fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace, letterSpacing = 2.4.sp
                )
            )
        }
    }
}
