package ms.homemonitor.log.service

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "home-monitor.log")
data class LogProperties(
    val location: String,
)