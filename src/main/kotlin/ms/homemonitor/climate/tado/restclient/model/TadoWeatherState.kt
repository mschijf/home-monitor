package ms.homemonitor.climate.tado.restclient.model

import java.time.LocalDateTime

data class TadoWeatherState(
    val type: String,
    val value: String,
    val timestamp: LocalDateTime
)
