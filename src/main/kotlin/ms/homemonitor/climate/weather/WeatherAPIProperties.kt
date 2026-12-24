package ms.homemonitor.climate.weather

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "home-monitor.weatherapi")
data class WeatherAPIProperties(
    val apiKey: String,
    val location: String,
    val baseRestUrl: String
)