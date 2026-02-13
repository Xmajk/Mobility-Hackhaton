package cz.cvut.fel.zan.trive.ui.viewmodels.timer

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class TimerViewModel (
    private val savedStateHandle: SavedStateHandle
): ViewModel() {
    private val _timer = MutableStateFlow(TimerUiState("0", "0"))
    val timer = _timer.asStateFlow();

    fun updateTimer(): Int{
        var minutes: Int = _timer.value.minutes.    toIntOrNull() ?: 0;
        var seconds: Int = _timer.value.seconds.toIntOrNull() ?: 0;
        if (minutes > 20){
            minutes = 20;
            seconds = 0;
        }
        if (minutes < 0){
            minutes = 0;
        }
        if (seconds > 59){
            seconds = 59;
        }
        if (seconds < 0){
            seconds = 0;
        }
        return minutes * 60 + seconds;
    }

    fun onTimerEvent(event: TimerEvent): Unit {
        when (event){
            is TimerEvent.onMinutesChanged -> {
                _timer.value = _timer.value.copy(
                    minutes = event.newMinutes
                )
            }
            is TimerEvent.onSecondsChanged -> {
                _timer.value = _timer.value.copy(
                    seconds = event.newSeconds
                )
            }
        }
    }
}