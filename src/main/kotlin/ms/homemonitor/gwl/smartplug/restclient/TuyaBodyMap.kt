package ms.homemonitor.gwl.smartplug.restclient

import ms.homemonitor.common.HomeMonitorException
import ms.homemonitor.common.tools.TimedCache
import ms.homemonitor.gwl.smartplug.TuyaPlatformProperties
import ms.homemonitor.gwl.smartplug.restclient.model.TuyaAuthResponse
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.toEntity
import java.time.Instant
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec


/**
 * https://stackoverflow.com/questions/73874058/call-to-tuya-api-via-bash
 */

@Service
class TuyaBodyMap(
    private val restClient: RestClient,
    private val tuyaPlatformProperties: TuyaPlatformProperties,
) {

    private val cachedAccessToken = TimedCache<String>()


    fun getBodyMapForQuery(url: String): HttpHeaders {
        return getBody(url, useAccessToken = true)
    }

    private fun getBody(url: String, useAccessToken: Boolean): HttpHeaders {
        val tuyaTime= Instant.now().epochSecond * 1000
//        val bodyMap: MultiValueMap<String, String> = LinkedMultiValueMap()
        val bodyMap = HttpHeaders()
        bodyMap.add("sign_method", "HMAC-SHA256")
        bodyMap.add("client_id", tuyaPlatformProperties.clientId)
        bodyMap.add("t", tuyaTime.toString())
        bodyMap.add("mode", "cors")
        bodyMap.add("Content-Type", "application/json")
        if (useAccessToken) {
            val accessToken = getTuyaAccessToken()
            bodyMap.add("sign", getHmacSha256("${tuyaPlatformProperties.clientId}${accessToken}${tuyaTime}", HttpMethod.GET, url))
            bodyMap.add("access_token", accessToken)
        } else {
            bodyMap.add("sign", getHmacSha256("${tuyaPlatformProperties.clientId}${tuyaTime}", HttpMethod.GET, url))
        }
        return bodyMap
    }

    private inline fun <reified T : Any>getForEntityWithHeader(endPoint: String, bodyMap: HttpHeaders): ResponseEntity<T> {

        val response = restClient
            .get()
            .uri(endPoint)
            .accept(MediaType.APPLICATION_JSON)
            .headers{ h -> h.addAll(bodyMap)}
            .retrieve()
            .toEntity<T>()
        return response
    }

    private fun getTuyaAccessToken(): String {
        val accessToken = cachedAccessToken.get()
        if (accessToken != null)
            return accessToken

        val url="/v1.0/token?grant_type=1"
        val bodyMap = getBody(url, useAccessToken = false)

        try {
            val deviceUrl = tuyaPlatformProperties.baseRestUrl + url
//            val response = restTemplate.getForEntityWithHeader<TuyaAuthResponse>(deviceUrl, HttpEntity(bodyMap))
            val response = getForEntityWithHeader<TuyaAuthResponse>(deviceUrl, bodyMap)
            val authenticationDetails = response.body?.result?:throw Exception("empty body or result")
            cachedAccessToken.put(authenticationDetails.accessToken, authenticationDetails.expireTime-10)
            return authenticationDetails.accessToken
        } catch (ex: Exception) {
            throw HomeMonitorException("Error getting access token", ex)
        }
    }

    private fun getHmacSha256(preQualifierString: String, httpMethod: HttpMethod, url: String): String {
        val emptyStringHmacSha256 = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"

        val inputData = "$preQualifierString$httpMethod\n$emptyStringHmacSha256\n\n$url"
        val hmacSHA256 = Mac.getInstance("HmacSHA256")
        val secretKeySpec = SecretKeySpec(tuyaPlatformProperties.secret.toByteArray(), "HmacSHA256")
        hmacSHA256.init(secretKeySpec)
        val hash = hmacSHA256.doFinal(inputData.toByteArray())
        val hashString = hash.joinToString("") { String.format("%02x", it) }
        return hashString.uppercase()
    }

}