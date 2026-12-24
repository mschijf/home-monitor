package ms.homemonitor.electricity.restclient

import ms.homemonitor.electricity.HomewizardElectricityProperties
import ms.homemonitor.electricity.restclient.model.HomeWizardElectricityData
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.body


@Service
class HomeWizardElectricityClient(
    private val restClient: RestClient,
    private val homewizardElectricityProperties: HomewizardElectricityProperties, ) {

    fun getHomeWizardElectricityData(): HomeWizardElectricityData {

        val response = restClient
            .get()
            .uri("${homewizardElectricityProperties.baseRestUrl}/data")
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .body<HomeWizardElectricityData>()
            ?: throw IllegalStateException("Could not get data from HomeWizard (Electricity). - response is null")
        return response

    }
}


