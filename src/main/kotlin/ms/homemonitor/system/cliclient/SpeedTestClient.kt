package ms.homemonitor.system.cliclient

import ms.homemonitor.system.cliclient.commandline.CommandExecutor
import ms.homemonitor.system.SystemProperties
import ms.homemonitor.system.cliclient.model.SpeedTestResultModel
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import tools.jackson.databind.DeserializationFeature
import tools.jackson.databind.ObjectMapper
import tools.jackson.module.kotlin.jsonMapper
import tools.jackson.module.kotlin.readValue

@Service
class SpeedTestClient(
    private val commandExecutor: CommandExecutor,
    private val systemProperties: SystemProperties
) {

    private val log = LoggerFactory.getLogger(SpeedTestClient::class.java)
    private val objectMapper = defineObjectMapper()

    fun getSpeedTestData(): SpeedTestResultModel {
        val response = commandExecutor.execCommand(systemProperties.speedTest).first()
        val data = objectMapper.readValue<SpeedTestResultModel>(response)
        log.info("SpeedTest download (bits/second): ${data.download.bandwidth}")
        return data
    }

    private fun defineObjectMapper(): ObjectMapper =
        jsonMapper {
            disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
        }

}