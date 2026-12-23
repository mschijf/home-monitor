package ms.homemonitor.system.cliclient

import tools.jackson.databind.DeserializationFeature
import tools.jackson.databind.ObjectMapper
import tools.jackson.module.kotlin.jsonMapper
import tools.jackson.module.kotlin.readValue
import ms.homemonitor.shared.tools.commandline.CommandExecutor
import ms.homemonitor.system.cliclient.model.SpeedTestResultModel
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service

@Service
class SpeedTestClient(
    private val commandExecutor: CommandExecutor,
    @Value("\${home-monitor.system.speedTest}") private val speedTestCmd: String
) {

    private val log = LoggerFactory.getLogger(SpeedTestClient::class.java)
    private val objectMapper = defineObjectMapper()

    fun getSpeedTestData(): SpeedTestResultModel {
        val response = commandExecutor.execCommand(speedTestCmd).first()
        val data = objectMapper.readValue<SpeedTestResultModel>(response)
        log.info("SpeedTest download (bits/second): ${data.download.bandwidth}")
        return data
    }

    private fun defineObjectMapper(): ObjectMapper =
        jsonMapper {
            disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
        }
//    private fun defineObjectMapper(): ObjectMapper {
//        val objectMapper = JsonMapper.builder().build()//jacksonObjectMapper()
//        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
//        return objectMapper
//    }

}