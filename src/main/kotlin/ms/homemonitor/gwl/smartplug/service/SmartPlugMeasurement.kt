package ms.homemonitor.gwl.smartplug.service

data class SmartPlugMeasurement (
    val usageWH: Double,
    val maxPowerWatt: Double,
    val intervalPassedMs: Long
)
