package ms.homemonitor.weather.restclient

import ms.homemonitor.weather.restclient.model.WeatherApiCurrentData
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.body


@Service
class WeatherApiClient(
    @Value("\${home-monitor.weatherapi.baseRestUrl}") private val weatherapiBaseRestUrl: String,
    @Value("\${home-monitor.weatherapi.location}") private val location: String,
    @Value("\${home-monitor.weatherapi.apiKey}") private val apiKey: String,
    ) {

    private val restClient = RestClient.builder()
        .requestFactory(SimpleClientHttpRequestFactory())
        .build()


    fun getCurrentWeather(): WeatherApiCurrentData {

        val response = restClient
            .get()
            .uri("$weatherapiBaseRestUrl/v1/current.json?q=$location&key=$apiKey")
            .retrieve()
            .body<WeatherApiCurrentData>()
            ?: throw IllegalStateException("Could not get data from Weather API. - response is null")
        return response
    }
}


