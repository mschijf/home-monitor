package ms.homemonitor.gwl.smartplug.service

import ms.homemonitor.common.HomeMonitorException
import ms.homemonitor.gwl.smartplug.restclient.model.TuyaPlugResponse
import java.time.Duration
import java.time.Instant
import kotlin.math.max

class SmartPlugTracker (
    val saveUsageAfterMilliSeconds: Int = 5*60*1000,
) {

    private var startTime = Instant.now()

    private var totalPowerWh: Double = 0.0
    private var maxPowerWatt = 0.0
    private var prevTimeMeasurement: Instant = Instant.now()
    private var prevWatt = -1.0

    fun getMeasurementOrNull(tuyaLocalData: TuyaPlugResponse): SmartPlugMeasurement?  {
        var result: SmartPlugMeasurement? = null

        try {
            val now = Instant.now()
            // 1. Calculate new measurement to Watt
            val currentWatt = tuyaLocalData.dps.powerDeciWatt / 10.0
            maxPowerWatt = max(maxPowerWatt, currentWatt)
            if (prevWatt < 0) {
                prevWatt = currentWatt
                prevTimeMeasurement = now
                startTime = now
            } else {
                // 2. Calculate time interval between current and previous measurement
                val timePassedMillisecond = Duration.between(prevTimeMeasurement, now).toMillis()
                val timePassedHours = timePassedMillisecond.toDouble() / (3600*1000)
                // 3. Calculate average power during this interval
                val avgIntervalWatt = (prevWatt + currentWatt) / 2
                // 4. Calculate usage (Wh) for this interval and add it to the total
                totalPowerWh += avgIntervalWatt * timePassedHours
                // 5. reset previous values with current values
                prevTimeMeasurement = now
                prevWatt = currentWatt
            }


            val intervalPassed = Duration.between(startTime, now).toMillis()
            if (intervalPassed >= saveUsageAfterMilliSeconds) {

                result =  SmartPlugMeasurement(
                    usageWH = totalPowerWh,
                    maxPowerWatt = maxPowerWatt,
                    intervalPassedMs = intervalPassed
                )

                totalPowerWh = 0.0
                maxPowerWatt = currentWatt
                startTime = now
            }
        } catch (e: Exception) {
            throw HomeMonitorException("Error while processing and storing Tuya Local Data", e)
        }
        return result
    }
}

