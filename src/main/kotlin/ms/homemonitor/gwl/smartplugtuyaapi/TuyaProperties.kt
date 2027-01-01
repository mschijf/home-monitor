package ms.homemonitor.gwl.smartplugtuyaapi

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "home-monitor.tuya")
data class TuyaProperties(
    val clientId: String,
    val secret: String,
    val baseRestUrl: String
)