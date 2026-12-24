package ms.homemonitor.heat

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "home-monitor.kamst-gateway")
data class HeatProperties(
    val baseRestUrl: String,
)