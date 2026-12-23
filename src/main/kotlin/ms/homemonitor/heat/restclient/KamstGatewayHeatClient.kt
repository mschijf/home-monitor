package ms.homemonitor.heat.restclient

import ms.homemonitor.heat.restclient.model.KamstGatewayHeatData
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.body


@Service
class KamstGatewayHeatClient(
    @Value("\${home-monitor.kamst-gateway.heatBaseRestUrl}") private val heatBaseRestUrl: String,
    ) {

    private val restClient = RestClient.builder()
        .requestFactory(SimpleClientHttpRequestFactory())
        .build()


    fun getKamstGatewayHeatData(): KamstGatewayHeatData {
        val response = restClient
            .get()
            .uri("${heatBaseRestUrl}/read")
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .body<KamstGatewayHeatData>()
            ?: throw IllegalStateException("Could not get data from Kamst IR Gateway (Heat). - response is null")
        return response
    }

    fun getKamstGatewayHeatDataMock(): String {
        return "{\n" +
                "  \"mac_address\": \"68_09_47_4C_D4_F8\",\n" +
                "  \"gateway_model\": \"connectix_kamst-ir_gateway_v1.0\",\n" +
                "  \"startup_time\": \"2026-12-22T21:16:00Z\",\n" +
                "  \"firmware_running\": \"2026111101\",\n" +
                "  \"firmware_available\": \"2026111101\",\n" +
                "  \"firmware_update_available\": \"false\",\n" +
                "  \"wifi_rssi\": \"-61\",\n" +
                "  \"mqtt_configured\": \"false\",\n" +
                "  \"heat_energy\": \"0.290\",\n" +
                "  \"cooling_energy\": \"0.000\",\n" +
                "  \"power\": \"0.000\",\n" +
                "  \"temp1\": \"56.52\",\n" +
                "  \"temp2\": \"47.00\",\n" +
                "  \"tempdiff\": \"9.52\",\n" +
                "  \"flow\": \"2.00\",\n" +
                "  \"volume\": \"4.757\",\n" +
                "  \"minflow_m\": \"0.00\",\n" +
                "  \"maxflow_m\": \"323.00\",\n" +
                "  \"minflowdate_m\": \"261201.00\",\n" +
                "  \"maxflowdate_m\": \"261211.00\",\n" +
                "  \"minpower_m\": \"0.00\",\n" +
                "  \"maxpower_m\": \"6.60\",\n" +
                "  \"avgtemp1_m\": \"72.00\",\n" +
                "  \"avgtemp2_m\": \"57.00\",\n" +
                "  \"minpowerdate_m\": \"261201.00\",\n" +
                "  \"maxpowerdate_m\": \"261214.00\",\n" +
                "  \"minflow_y\": \"0.00\",\n" +
                "  \"maxflow_y\": \"323.00\",\n" +
                "  \"minflowdate_y\": \"261019.00\",\n" +
                "  \"maxflowdate_y\": \"261211.00\",\n" +
                "  \"minpower_y\": \"0.00\",\n" +
                "  \"maxpower_y\": \"6.60\",\n" +
                "  \"avgtemp1_y\": \"6.60\",\n" +
                "  \"avgtemp2_y\": \"57.00\",\n" +
                "  \"minpowerdate_y\": \"261019.00\",\n" +
                "  \"maxpowerdate_y\": \"261214.00\",\n" +
                "  \"temp1xm3\": \"3432.00\",\n" +
                "  \"temp2xm3\": \"2727.00\",\n" +
                "  \"infoevent\": \"0.00\",\n" +
                "  \"hourcounter\": \"1551.00\",\n" +
                "  \"water_temp\": \"0.00\",\n" +
                "  \"meter_temp\": \"0.00\",\n" +
                "  \"battery_days_left\": \"0 years and 0 days\",\n" +
                "  \"device_time\": \"201707\",\n" +
                "  \"device_date\": \"261222\",\n" +
                "  \"leak_burst\": \"0\"\n" +
                "}"
    }
}


