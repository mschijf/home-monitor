package ms.homemonitor.climate.weather.restclient

import ms.homemonitor.climate.weather.WeatherAPIProperties
import ms.homemonitor.climate.weather.restclient.model.WeatherApiCurrentData
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.body


@Service
class WeatherApiClient(
    private val weatherAPIProperties: WeatherAPIProperties) {

    private val restClient = RestClient.builder()
        .requestFactory(SimpleClientHttpRequestFactory())
        .build()


    fun getCurrentWeather(): WeatherApiCurrentData {

        val response = restClient
            .get()
            .uri("${weatherAPIProperties.baseRestUrl}/v1/current.json?q=${weatherAPIProperties.location}&key=${weatherAPIProperties.apiKey}")
            .retrieve()
            .body<WeatherApiCurrentData>()
            ?: throw IllegalStateException("Could not get data from Weather API. - response is null")
        return response
    }
}


