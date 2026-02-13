package cz.cvut.fel.zan.trive.ui.viewmodels.timer

sealed class TimerEvent {
    data class onMinutesChanged(val newMinutes: String): TimerEvent();
    data class onSecondsChanged(val newSeconds: String): TimerEvent();
}