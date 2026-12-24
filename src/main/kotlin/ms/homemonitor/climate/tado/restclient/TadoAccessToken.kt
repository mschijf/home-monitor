package ms.homemonitor.climate.tado.restclient

import ms.homemonitor.common.tools.micrometer.MicroMeterMeasurement
import ms.homemonitor.climate.tado.TadoProperties
import ms.homemonitor.climate.tado.repository.TadoTokenRepository
import ms.homemonitor.climate.tado.repository.model.TadoTokenEntity
import ms.homemonitor.climate.tado.restclient.model.TadoDeviceAuthorization
import ms.homemonitor.climate.tado.restclient.model.TadoOAuth
import ms.homemonitor.common.HomeMonitorException
import org.slf4j.LoggerFactory
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.util.LinkedMultiValueMap
import org.springframework.util.MultiValueMap
import org.springframework.web.client.RestClient
import java.time.LocalDateTime


/**
 * See: https://support.tado.com/en/articles/8565472-how-do-i-authenticate-to-access-the-rest-api
 *
 * 1. execute via swagger: /admin/tado/getAccessDeviceUrl
 *    you get a response like
 *           {
 *             "device_code": "nC8RSDTEJf54nRqSFarTAmFj_cCma9CNC6eWiyszrNg",
 *             "expires_in": "300",
 *             "interval": 5,
 *             "user_code": "9PW4HG",
 *             "verification_uri": "https://login.tado.com/oauth2/device",
 *             "verification_uri_complete": "https://login.tado.com/oauth2/device?user_code=9PW4HG"
 *           }
 * 2. goto the url presented at 'verification_uri_complete' (so, in thi example: https://login.tado.com/oauth2/device?user_code=9PW4HG)
 * 3.    do submit the user_code, and login with tado credentials (in 1password)
 *
 * 4: final step: execute via swagger: /admin/tado/confirmDevice
 */

@Service
class TadoAccessToken(
    private val restClient: RestClient,
    private val tadoProperties: TadoProperties,
    private val measurement: MicroMeterMeasurement,
    private val tadoTokenRepository: TadoTokenRepository
) {


    private val log = LoggerFactory.getLogger(TadoAccessToken::class.java)

    private var deviceAuthorization: TadoDeviceAuthorization? = null
    private var accessTokenObject: TadoOAuth? = null
    private var expiresAt: LocalDateTime = LocalDateTime.now().minusDays(1)


    private fun <T: Any> postForObject(deviceUrl: String, bodyMap: MultiValueMap<String, String>, responseType: Class<T>): T {
        measurement.increaseCounter("tado.post")

        val response = restClient
            .post()
            .uri(deviceUrl)
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .accept(MediaType.APPLICATION_JSON)
            .body(bodyMap)
            .retrieve()
            .body(responseType)
            ?: throw IllegalStateException("Error with Tado authentication")
        return response
    }


    fun getTadoAccessToken(refresh: Boolean): String {
        try {
            if (refresh) {
                newTadoGetTokensUsingRefreshToken(accessTokenObject!!.refreshToken)
            }
            return getTadoOAuthObject().accessToken
        } catch (ex: Exception) {
            throw HomeMonitorException("Error getting access token", ex)
        }
    }

    private fun newTadoGetTokensUsingRefreshToken(refreshToken: String): TadoOAuth? {
        val bodyMap: MultiValueMap<String, String> = LinkedMultiValueMap()
        bodyMap.add("client_id", tadoProperties.clientId)
        bodyMap.add("grant_type", "refresh_token")
        bodyMap.add("refresh_token", refreshToken)

        resetAccessTokenObject(bodyMap)
        return accessTokenObject
    }

    private fun getTadoOAuthObject() : TadoOAuth {
        if (accessTokenObject == null) {
            val refreshToken = readLastRefreshToken()
            if (refreshToken.isEmpty()) {
                log.info("Refresh token is empty")
            }
            newTadoGetTokensUsingRefreshToken(refreshToken)
        } else if (LocalDateTime.now().isAfter(expiresAt)) {
            newTadoGetTokensUsingRefreshToken(accessTokenObject!!.refreshToken)
        }

        return accessTokenObject!!
    }

    fun newTadoAccessDeviceAuthorization(): Any? {
        val bodyMap: MultiValueMap<String, String> = LinkedMultiValueMap()
        bodyMap.add("client_id", tadoProperties.clientId)
        bodyMap.add("scope", "offline_access")


        deviceAuthorization = postForObject(tadoProperties.deviceUrl, bodyMap, TadoDeviceAuthorization::class.java)

        return deviceAuthorization
    }

    fun confirmNewTadoAccessDeviceAuthorization(): TadoOAuth? {
        val bodyMap: MultiValueMap<String, String> = LinkedMultiValueMap()
        bodyMap.add("client_id", tadoProperties.clientId)
        bodyMap.add("device_code", deviceAuthorization!!.deviceCode)
        bodyMap.add("grant_type", "urn:ietf:params:oauth:grant-type:device_code")

        resetAccessTokenObject(bodyMap)

        return accessTokenObject
    }

    private fun resetAccessTokenObject(bodyMap: MultiValueMap<String, String>) {
        accessTokenObject = postForObject(tadoProperties.tokenUrl, bodyMap, TadoOAuth::class.java)
        expiresAt = LocalDateTime.now().plusSeconds(accessTokenObject!!.expiresIn.toLong())

        storeToken(accessTokenObject)
    }

    private fun storeToken(accessToken: TadoOAuth?) {
        if (accessToken != null) {
            tadoTokenRepository.deleteAll()
            tadoTokenRepository.save(
                TadoTokenEntity(LocalDateTime.now(), accessToken.refreshToken)
            )
        }
    }

    private fun readLastRefreshToken(): String {
        return tadoTokenRepository
            .readLast().firstOrNull()?.refreshToken ?: ""
    }

}