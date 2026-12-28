package com.example.hitstar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

class MainActivity : ComponentActivity() {
    private lateinit var ytPlayer: YouTubeWebPlayer
    private lateinit var viewModel: HitstarViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ytPlayer = YouTubeWebPlayer(this)
        val songs = loadSongsFromAssets(this)

        viewModel = HitstarViewModel(
            initialSongs = songs,
            onPlay = { id, start -> ytPlayer.play(id, start) },
            onStop = { ytPlayer.stop() }
        )

        setContent {
            val state by viewModel.uiState.collectAsState()
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFF59E0B),
                    background = Color(0xFF101114),
                    surface = Color(0xFF1A1C22),
                    onPrimary = Color(0xFF111827),
                    onBackground = Color(0xFFF3F4F6),
                    onSurface = Color(0xFFF3F4F6)
                )
            ) {
                HitstarScreen(
                    state = state,
                    ytPlayer = ytPlayer,
                    onStartRound = { viewModel.startBlindRound() },
                    onReveal = { viewModel.revealAnswer() },
                    onNextTrack = { viewModel.nextTrack() }
                )
            }
        }
    }

    override fun onDestroy() {
        ytPlayer.destroy()
        super.onDestroy()
    }
}

@Composable
private fun HitstarScreen(
    state: QuizUiState,
    ytPlayer: YouTubeWebPlayer,
    onStartRound: () -> Unit,
    onReveal: () -> Unit,
    onNextTrack: () -> Unit
) {
    val song = state.currentSong

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101114))
    ) {
        AndroidView(
            factory = { ytPlayer.webView },
            modifier = Modifier
                .size(1.dp)
                .alpha(0f)
        )

        if (state.stage == RoundStage.BLACKOUT) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF060709))
                    .pointerInput(Unit) {
                        detectTapGestures(onDoubleTap = { onReveal() })
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    LinearProgressIndicator(
                        progress = { state.progress },
                        modifier = Modifier.width(220.dp),
                        color = Color(0xFFF59E0B),
                        trackColor = Color(0xFF1D222B)
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = "В ЭФИРЕ",
                        color = Color(0xFFF3F4F6),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Двойной тап — открыть ответ",
                        color = Color(0xFF6B7280),
                        fontSize = 13.sp
                    )
                }
            }
            return
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            Text(
                text = "Трек ${state.currentIndex + 1} / ${state.songs.size}",
                color = Color(0xFF9CA3AF),
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF1A1C22),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (song == null) {
                        Text("Список песен пуст", color = Color(0xFFF3F4F6))
                    } else if (state.stage == RoundStage.IDLE) {
                        Text(
                            text = "СЛЕПОЙ РЕЖИМ • YOUTUBE",
                            color = Color(0xFFF59E0B),
                            fontSize = 12.sp,
                            letterSpacing = 1.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Затемнить экран и включить фрагмент",
                            color = Color(0xFFF3F4F6),
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = onStartRound,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Старт (20 сек)", fontWeight = FontWeight.SemiBold)
                        }
                    } else if (state.stage == RoundStage.REVEALED) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = song.year.toString(),
                                color = Color(0xFF22C55E),
                                fontSize = 56.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            if (song.isGroup) {
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(text = "👥", fontSize = 32.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = song.artist,
                            color = Color(0xFFF3F4F6),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = song.title,
                            color = Color(0xFF9CA3AF),
                            fontSize = 17.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = onNextTrack,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Следующий трек", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}
