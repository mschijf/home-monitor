package ms.homemonitor.climate.shelly.service

import ms.homemonitor.common.HomeMonitorException
import ms.homemonitor.common.tools.utcTimeToLocalTime
import ms.homemonitor.climate.shelly.repository.ShellyRepository
import ms.homemonitor.climate.shelly.repository.model.ShellyEntity
import ms.homemonitor.climate.shelly.restclient.ShellyClient
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Service
class ShellyService(
    private val shellyClient: ShellyClient,
    private val shellyRepository: ShellyRepository,
) {

    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    private val log = LoggerFactory.getLogger(javaClass)

    fun processMeasurement() {
        try {
            val now = LocalDateTime.now()
            val shellyResponse = shellyClient.getShellyThermometerData()
            log.debug("Shelly - updated: ${shellyResponse.data.deviceStatus.updated}")
            shellyRepository.saveAndFlush(
                ShellyEntity(
                    time = now,
                    insideTemperature = shellyResponse.data.deviceStatus.temperature.value,
                    humidityPercentage = shellyResponse.data.deviceStatus.humidity.value,
                    updated = LocalDateTime
                        .parse(shellyResponse.data.deviceStatus.updated, formatter)
                        .utcTimeToLocalTime()
                )
            )
        } catch (e: Exception) {
            throw HomeMonitorException("Error while processing Shelly data", e)
        }
    }
}