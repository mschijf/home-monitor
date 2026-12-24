package ms.homemonitor.gwl.water.restclient

import ms.homemonitor.gwl.water.HomewizardWaterProperties
import ms.homemonitor.gwl.water.restclient.model.HomeWizardWaterData
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.body


@Service
class HomeWizardWaterClient(
    private val restClient: RestClient,
    private val homewizardWaterProperties: HomewizardWaterProperties,) {

    fun getHomeWizardWaterData(): HomeWizardWaterData {
        val response = restClient
            .get()
            .uri("${homewizardWaterProperties.baseRestUrl}/data")
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .body<HomeWizardWaterData>()
            ?: throw IllegalStateException("Could not get data from HomeWizard (Water). - response is null")
        return response
    }
}


