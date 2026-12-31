package ms.homemonitor.config

import ms.homemonitor.common.tools.micrometer.MicroMeterMeasurement
import org.springframework.context.ApplicationListener
import org.springframework.context.event.ContextRefreshedEvent
import org.springframework.stereotype.Component

@Component
class AfterInit(
    private val measurement: MicroMeterMeasurement, ): ApplicationListener<ContextRefreshedEvent> {

    override fun onApplicationEvent(event: ContextRefreshedEvent) {
        measurement.increaseCounter("application.startup")
    }
}