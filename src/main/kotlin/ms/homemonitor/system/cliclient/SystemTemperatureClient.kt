package ms.homemonitor.system.cliclient

import ms.homemonitor.system.cliclient.commandline.CommandExecutor
import ms.homemonitor.system.SystemProperties
import ms.homemonitor.system.cliclient.model.SystemTemperatureModel
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class SystemTemperatureClient(
    private val commandExecutor: CommandExecutor,
    private val systemProperties: SystemProperties,
) {

    private val log = LoggerFactory.getLogger(SystemTemperatureClient::class.java)

    fun getSystemTemperature(): SystemTemperatureModel {
        return SystemTemperatureModel(
            cpuTemperature = getCPUTemperature(),
            gpuTemperature = getGPUTemperature()
        )
    }

    private fun getCPUTemperature(): Double {
        return try {
            commandExecutor
                .execCommand(systemProperties.cpuTemperatureCmd)
                .first()
                .toDouble() / 1000.0
        } catch (e: Exception) {
            log.error("Couldn't retrieve cpu temperature, caused by ${e.message}")
            -1.0
        }
    }

    private fun getGPUTemperature(): Double {
        return try {
            return commandExecutor.execCommand(systemProperties.gpuTemperatureCmd)
                .first()
                .substringAfter("temp=")
                .substringBefore("'C")
                .trim()
                .toDouble()
        } catch (e: Exception) {
            log.error("Couldn't retrieve gpu temperature, caused by ${e.message}")
            -1.0
        }
    }
}