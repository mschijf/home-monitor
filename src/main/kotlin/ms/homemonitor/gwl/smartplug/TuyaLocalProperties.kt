package ms.homemonitor.gwl.smartplug

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "home-monitor.tuyalocal")
data class TuyaLocalProperties(
    val tinyTuyaCmd: String,
    val plugs: List<PlugConfig> = emptyList()
)

data class PlugConfig(
    val name: String,
    val id: String,
    val ip: String,
    val key: String
)