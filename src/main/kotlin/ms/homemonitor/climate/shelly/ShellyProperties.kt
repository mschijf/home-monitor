package ms.homemonitor.climate.shelly

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "home-monitor.shelly")
data class ShellyProperties(
    val baseRestUrl: String,
    val deviceId: String,
    val authorizationKey: String
)
