package ms.homemonitor.climate.shelly.restclient

import ms.homemonitor.climate.shelly.ShellyProperties
import ms.homemonitor.climate.shelly.restclient.model.ShellyThermometerData
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.util.LinkedMultiValueMap
import org.springframework.util.MultiValueMap
import org.springframework.web.client.RestClient
import org.springframework.web.client.body


//See: https://shelly-api-docs.shelly.cloud/cloud-control-api/communication-v2/

@Service
class ShellyClient(
    private val restClient: RestClient,
    private val shellyProperties: ShellyProperties ) {

    fun getShellyThermometerData(): ShellyThermometerData {
        val bodyMap: MultiValueMap<String, String> = LinkedMultiValueMap()
        bodyMap.add("id", shellyProperties.deviceId)
        bodyMap.add("auth_key", shellyProperties.authorizationKey)

        val response = restClient
            .post()
            .uri("${shellyProperties.baseRestUrl}/status")
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .accept(MediaType.APPLICATION_JSON)
            .body(bodyMap)
            .retrieve()
            .body<ShellyThermometerData>()
            ?: throw IllegalStateException("Could not get data from Shelly (Thermometer). - response is null")

        return response
    }
}


