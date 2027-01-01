package ms.homemonitor.gwl.smartplug.restclient

import ms.homemonitor.common.commandline.CommandExecutor
import ms.homemonitor.gwl.smartplug.TuyaLocalProperties
import ms.homemonitor.gwl.smartplug.restclient.model.TuyaPlugResponse
import org.springframework.stereotype.Service
import tools.jackson.databind.DeserializationFeature
import tools.jackson.databind.ObjectMapper
import tools.jackson.module.kotlin.jsonMapper
import tools.jackson.module.kotlin.readValue

@Service
class TuyaPlugLocalClient(
    private val commandExecutor: CommandExecutor,
    private val tuyaLocalProperties: TuyaLocalProperties,
) {

    private val objectMapper = defineObjectMapper()

    fun getTuyaLocalData(id: String, ip: String, key: String): TuyaPlugResponse {
        val cmd = "%s --id %s --ip %s --key %s".format(
            tuyaLocalProperties.tinyTuyaCmd, id, ip, key)
        val dpsOutput = commandExecutor.execCommand(cmd).first()
        val data = objectMapper.readValue<TuyaPlugResponse>(dpsOutput)
        return data
    }

    private fun defineObjectMapper(): ObjectMapper =
        jsonMapper {
            disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
        }

}
