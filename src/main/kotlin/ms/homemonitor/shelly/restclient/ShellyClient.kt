package ms.homemonitor.shelly.restclient

import ms.homemonitor.shelly.restclient.model.ShellyThermometerData
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.stereotype.Service
import org.springframework.util.LinkedMultiValueMap
import org.springframework.util.MultiValueMap
import org.springframework.web.client.RestClient
import org.springframework.web.client.body


//See: https://shelly-api-docs.shelly.cloud/cloud-control-api/communication-v2/

@Service
class ShellyClient(
    @Value("\${home-monitor.shelly.thermometerBaseRestUrl}") private val shellyBaseRestUrl: String,
    @Value("\${home-monitor.shelly.deviceId}") private val deviceId: String,
    @Value("\${home-monitor.shelly.authorizationKey}") private val authorizationKey:String
    ) {

    private val restClient = RestClient.builder()
        .requestFactory(SimpleClientHttpRequestFactory())
        .build()


    fun getShellyThermometerData(): ShellyThermometerData {
        val bodyMap: MultiValueMap<String, String> = LinkedMultiValueMap()
        bodyMap.add("id", deviceId)
        bodyMap.add("auth_key", authorizationKey)

        val response = restClient
            .post()
            .uri("${shellyBaseRestUrl}/status")
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .accept(MediaType.APPLICATION_JSON)
            .body(bodyMap)
            .retrieve()
            .body<ShellyThermometerData>()
            ?: throw IllegalStateException("Could not get data from Shelly (Thermometer). - response is null")

        return response
    }
}


