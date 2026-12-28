package com.example.hitstar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class RoundStage {
    IDLE,
    BLACKOUT,
    REVEALED
}

data class QuizUiState(
    val songs: List<Song> = emptyList(),
    val currentIndex: Int = 0,
    val stage: RoundStage = RoundStage.IDLE,
    val progress: Float = 0f
) {
    val currentSong: Song? get() = songs.getOrNull(currentIndex)
}

class HitstarViewModel(
    initialSongs: List<Song>,
    private val onPlay: (videoId: String, startSec: Int) -> Unit,
    private val onStop: () -> Unit
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState(songs = initialSongs))
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    fun startBlindRound() {
        val song = _uiState.value.currentSong ?: return
        timerJob?.cancel()
        onStop()

        _uiState.update {
            it.copy(stage = RoundStage.BLACKOUT, progress = 0f)
        }

        onPlay(song.youtubeId, song.startSec)
        startTimer(song.durationSec.coerceAtLeast(1))
    }

    fun revealAnswer() {
        timerJob?.cancel()
        onStop()
        _uiState.update { it.copy(stage = RoundStage.REVEALED) }
    }

    fun nextTrack() {
        timerJob?.cancel()
        onStop()
        _uiState.update { state ->
            if (state.songs.isEmpty()) return@update state
            state.copy(
                currentIndex = (state.currentIndex + 1) % state.songs.size,
                stage = RoundStage.IDLE,
                progress = 0f
            )
        }
    }

    private fun startTimer(durationSec: Int) {
        val totalMs = durationSec * 1000L
        val stepMs = 100L
        timerJob = viewModelScope.launch {
            var elapsed = 0L
            while (elapsed < totalMs) {
                delay(stepMs)
                elapsed += stepMs
                _uiState.update {
                    it.copy(progress = (elapsed.toFloat() / totalMs).coerceIn(0f, 1f))
                }
            }
            onStop()
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        onStop()
        super.onCleared()
    }
}
