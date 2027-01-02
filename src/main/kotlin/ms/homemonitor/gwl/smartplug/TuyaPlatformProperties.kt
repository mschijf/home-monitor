package ms.homemonitor.gwl.smartplug

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "home-monitor.tuyaplatform")
data class TuyaPlatformProperties(
    val clientId: String,
    val secret: String,
    val baseRestUrl: String
)