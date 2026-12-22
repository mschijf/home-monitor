package ms.homemonitor.heat.restclient

import ms.homemonitor.heat.restclient.model.KamstGatewayHeatData
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.client.RestTemplate


@Service
class KamstGatewayHeatClient(
    @Value("\${home-monitor.kamst-gateway.heatBaseRestUrl}") private val heatBaseRestUrl: String,
    ) {

    private val restTemplate = RestTemplate()

    fun getKamstGatewayHeatData(): KamstGatewayHeatData {
        val response = restTemplate
            .getForObject("${heatBaseRestUrl}/read", KamstGatewayHeatData::class.java)
            ?: throw IllegalStateException("Could not get data from Kamst IR Gateway (Heat). - response is null")

        return response
    }

    fun getKamstGatewayHeatDataMock(): String {
        return "{\n" +
                "  \"heat_energy\": 12.456,\n" +
                "  \"volume\": 245.12,\n" +
                "  \"power\": 0.4,\n" +
                "  \"flow\": 120,\n" +
                "  \"temp1\": 68.4,\n" +
                "  \"temp2\": 34.2,\n" +
                "  \"temp_diff\": 34.2,\n" +
                "  \"operating_hours\": 1420,\n" +
                "  \"info_code\": 0,\n" +
                "  \"firmware\": \"1.2.3\",\n" +
                "  \"wifi_rssi\": -62\n" +
                "}\n"
    }
}


