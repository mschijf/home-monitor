package ms.homemonitor.gwl.electricity

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "home-monitor.homewizard.electricity")
data class HomewizardElectricityProperties(
    val baseRestUrl: String,
)