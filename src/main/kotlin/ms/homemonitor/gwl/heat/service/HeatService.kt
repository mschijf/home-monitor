package ms.homemonitor.gwl.heat.service

import ms.homemonitor.common.HomeMonitorException
import ms.homemonitor.common.tools.micrometer.MicroMeterMeasurement
import ms.homemonitor.gwl.heat.repository.HeatRepository
import ms.homemonitor.gwl.heat.repository.model.HeatEntity
import ms.homemonitor.gwl.heat.restclient.KamstGatewayHeatClient
import ms.homemonitor.gwl.heat.restclient.model.KamstGatewayHeatData
import ms.homemonitor.gwl.summary.service.SummaryService
import ms.homemonitor.gwl.summary.service.model.YearSummary
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class HeatService(
    private val heatRepository: HeatRepository,
    private val summary: SummaryService,
    private val measurement: MicroMeterMeasurement,
    private val kamstGatewayHeatClient: KamstGatewayHeatClient,
) {

    private val log = LoggerFactory.getLogger(javaClass)

    fun getYearSummary(): YearSummary {
        return summary.getSummary(heatRepository)
    }

    fun processMeasurement(persistentStore: Boolean) {
        try {
            val now = LocalDateTime.now()
            val kamstGatewayHeatData = kamstGatewayHeatClient.getKamstGatewayHeatData()
            setMetrics(kamstGatewayHeatData)
            if (persistentStore) {
                log.info("Heat meter - hour counter: ${kamstGatewayHeatData.hourCounter}")
                heatRepository.saveAndFlush(
                    HeatEntity(
                        time = now,
                        deltaGJ = null,
                        heatGJ = kamstGatewayHeatData.heatEnergyGJ,
                        volumeM3 = kamstGatewayHeatData.volumeM3
                    )
                )
            }

        } catch (e: Exception) {
            throw HomeMonitorException("Error while processing and storing Kamst Gateway Heat data", e)
        }
    }

    private fun setMetrics(data: KamstGatewayHeatData) {
        measurement.setDoubleGauge("kamstGatewayHeatEnergyGJ", data.heatEnergyGJ.toDouble())
        measurement.setDoubleGauge("kamstGatewayVolumeM3", data.volumeM3.toDouble())
    }

}