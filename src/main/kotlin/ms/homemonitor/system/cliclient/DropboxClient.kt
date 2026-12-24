package ms.homemonitor.system.cliclient

import ms.homemonitor.system.cliclient.commandline.CommandExecutor
import ms.homemonitor.system.SystemProperties
import ms.homemonitor.system.cliclient.model.BackupDataModel
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class DropboxClient(
    private val commandExecutor: CommandExecutor,
    private val systemProperties: SystemProperties
) {

    private val log = LoggerFactory.getLogger(DropboxClient::class.java)

    fun getBackupStats(): List<BackupDataModel> {
        return try {
            commandExecutor.execCommand("${systemProperties.dropbox.dropboxUploader} list ${systemProperties.dropbox.root}")
                .drop(1)
                .map { it.toBackupDataModel() }
                .sortedBy { it.dateTime }
        } catch (e: Exception) {
            log.error("Couldn't retrieve backup list, caused by ${e.message}")
            emptyList()
        }
    }

    fun getFreeBackupSpace(): Long {
        var e: Exception? = null
        repeat (3) {
            try {
                val result = commandExecutor.execCommand("${systemProperties.dropbox.dropboxUploader} space")
                    .first { it.contains("Free:") }
                    .split("\\s+".toRegex())[1]
                    .toLong()
                return result
            } catch (e1: Exception) {
                e = e1
            }
        }
        log.error("Couldn't retrieve backup space, caused by ${e?.message?:"unknown"}")
        return -1L
    }

    fun deleteFile(fileName: String) {
        try {
            commandExecutor.execCommand("${systemProperties.dropbox.dropboxUploader} delete ${systemProperties.dropbox.root}/$fileName")
            log.debug("Removing from dropbox ${systemProperties.dropbox.root}/$fileName")
        } catch (e: Exception) {
            log.error("Couldn't remove file with filename $fileName, caused by ${e.message}")
        }
    }

    private fun String.toBackupDataModel() : BackupDataModel {
        val fields = this.split("\\s+".toRegex())
        val year = fields[3].substring(0, 4).toInt()
        val month = fields[3].substring(4, 6).toInt()
        val day = fields[3].substring(6, 8).toInt()
        val hour = fields[3].substring(9, 11).toInt()
        val minute = fields[3].substring(11, 13).toInt()
        val second = fields[3].substring(13, 15).toInt()
        return BackupDataModel(fields[2].toLong(), LocalDateTime.of(year, month, day, hour, minute, second), fields[3])
    }
}