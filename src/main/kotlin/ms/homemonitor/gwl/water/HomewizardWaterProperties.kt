package ms.homemonitor.gwl.water

import org.springframework.boot.context.properties.ConfigurationProperties
import java.math.BigDecimal

@ConfigurationProperties(prefix = "home-monitor.homewizard.water")
data class HomewizardWaterProperties(
    val baseRestUrl: String,
    val initialWaterValue: BigDecimal
)
