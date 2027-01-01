package ms.homemonitor.gwl.smartplug.service

import ms.homemonitor.common.tools.micrometer.MicroMeterMeasurement
import ms.homemonitor.gwl.smartplug.TuyaLocalProperties
import ms.homemonitor.gwl.smartplug.restclient.TuyaPlugLocalClient
import ms.homemonitor.gwl.smartplug.repository.SmartPlugRepository
import ms.homemonitor.gwl.smartplug.repository.model.SmartPlugEntity
import ms.homemonitor.gwl.smartplug.repository.model.SmartPlugId
import ms.homemonitor.gwl.smartplug.restclient.model.TuyaPlugResponse
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.LocalDateTime

@Service
class SmartPlugService(
    private val measurement: MicroMeterMeasurement,
    private val tuyaPlugLocalClient: TuyaPlugLocalClient,
    private val smartPlugRepository: SmartPlugRepository,
    private val tuyaLocalProperties: TuyaLocalProperties
) {

    private val log = LoggerFactory.getLogger(javaClass)

    val smartPlug = tuyaLocalProperties.plugs.first()
    val smartPlugMeasurement = SmartPlugTracker()

    fun processMeasurement() {
        val tuyaLocalData = tuyaPlugLocalClient.getTuyaLocalData(smartPlug.id, smartPlug.ip, smartPlug.key)
        setMetrics(tuyaLocalData)

        val result = smartPlugMeasurement.getMeasurementOrNull(tuyaLocalData)
        if (result != null) {
            log.info("${smartPlug.name} processed. Total power usage: ${result.usageWH} Wh, max: ${result.maxPowerWatt}")
            saveSmartplugMeasurement(result)
        }
    }

    private fun setMetrics(data: TuyaPlugResponse) {
        measurement.setDoubleGauge("tuya.${smartPlug.name}.powerWatt", data.dps.powerDeciWatt.toDouble()/10.0)
    }

    private fun saveSmartplugMeasurement(measurement: SmartPlugMeasurement) {
        val toBeSaved =
            SmartPlugEntity(
                SmartPlugId(
                    name = smartPlug.name,
                    time = LocalDateTime.now()
            ),
                deltaWH = BigDecimal(measurement.usageWH),
                deviceId = smartPlug.id
            )
        smartPlugRepository.saveAndFlush(toBeSaved)
    }

}


