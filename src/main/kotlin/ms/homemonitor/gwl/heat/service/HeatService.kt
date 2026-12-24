package ms.homemonitor.gwl.heat.service

import ms.homemonitor.gwl.heat.repository.HeatRepository
import ms.homemonitor.gwl.heat.repository.model.HeatEntity
import ms.homemonitor.gwl.heat.restclient.KamstGatewayHeatClient
import ms.homemonitor.gwl.summary.service.SummaryService
import ms.homemonitor.gwl.summary.service.model.YearSummary
import ms.homemonitor.common.HomeMonitorException
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class HeatService(
    private val heatRepository: HeatRepository,
    private val summary: SummaryService,
    private val kamstGatewayHeatClient: KamstGatewayHeatClient,
) {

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