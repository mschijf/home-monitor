package ms.homemonitor.heat.service

import ms.homemonitor.heat.repository.HeatRepository
import ms.homemonitor.heat.repository.model.HeatEntity
import ms.homemonitor.heat.restclient.KamstGatewayHeatClient
import ms.homemonitor.shared.HomeMonitorException
import ms.homemonitor.shared.summary.service.SummaryService
import ms.homemonitor.shared.summary.service.model.YearSummary
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class HeatService(
    private val heatRepository: HeatRepository,
    private val summary: SummaryService,
    private val kamstGatewayHeatClient: KamstGatewayHeatClient,
) {

    private val log = LoggerFactory.getLogger(HeatService::class.java)

    fun getYearSummary(): YearSummary {
        return summary.getSummary(heatRepository)
    }

    fun processMeasurement(persistentStore: Boolean) {
        try {
            val now = LocalDateTime.now()
            val kamstGatewayHeatData = kamstGatewayHeatClient.getKamstGatewayHeatData()
            if (persistentStore) {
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
}