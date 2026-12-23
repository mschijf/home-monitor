package ms.homemonitor.water.restclient

import ms.homemonitor.water.restclient.model.HomeWizardWaterData
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.body


@Service
class HomeWizardWaterClient(
    @Value("\${home-monitor.homewizard.waterBaseRestUrl}") private val waterBaseRestUrl: String,
    ) {

    private val restClient = RestClient.builder()
        .requestFactory(SimpleClientHttpRequestFactory())
        .build()

    fun getHomeWizardWaterData(): HomeWizardWaterData {
        val response = restClient
            .get()
            .uri("${waterBaseRestUrl}/data")
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .body<HomeWizardWaterData>()
            ?: throw IllegalStateException("Could not get data from HomeWizard (Water). - response is null")
        return response
    }
}


