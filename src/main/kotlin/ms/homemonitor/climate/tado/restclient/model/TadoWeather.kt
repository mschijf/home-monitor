package ms.homemonitor.climate.tado.restclient.model

data class TadoWeather(
    val solarIntensity: TadoPercentage,
    val outsideTemperature: TadoTemperature,
    val weatherState: TadoWeatherState
)
