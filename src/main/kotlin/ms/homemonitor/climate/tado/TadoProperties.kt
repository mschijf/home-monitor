package ms.homemonitor.climate.tado

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "home-monitor.tado")
data class TadoProperties(
    val deviceUrl: String,
    val tokenUrl: String,
    val clientId: String,
    val baseRestUrl: String
)
