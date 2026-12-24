package ms.homemonitor.system

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "home-monitor.system")
data class SystemProperties(
    val cpuTemperatureCmd: String,
    val gpuTemperatureCmd: String,
    val ping: String,
    val speedTest: String,
    val dropbox: Dropbox,
    val backup: Backup
) {
    data class Dropbox(
        val dropboxUploader: String,
        val root: String
    )

    data class Backup(
        val script: String,
        val keepWeeks: Int
    )
}