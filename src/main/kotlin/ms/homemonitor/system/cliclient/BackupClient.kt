package ms.homemonitor.system.cliclient

import ms.homemonitor.system.cliclient.commandline.CommandExecutor
import ms.homemonitor.system.SystemProperties
import ms.homemonitor.system.cliclient.model.BackupDataModel
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class BackupClient(
    private val commandExecutor: CommandExecutor,
    private val systemProperties: SystemProperties) {

    private val log = LoggerFactory.getLogger(BackupClient::class.java)

    fun executeBackup(): BackupDataModel {
        val backupTime = LocalDateTime.now()
        try {
            log.debug("Starting backup")
            val backupOutput = commandExecutor.execCommand(systemProperties.backup.script)
            val backupOutputParts = backupOutput.first().trim().split("\\s+".toRegex())
            val backupFileName = backupOutputParts[0]
            val backupSize = backupOutputParts[1]
            log.debug("Backup succeeded. Backup size: $backupSize kB. Backup file name: $backupFileName")
            return BackupDataModel(backupSize.toLong() * 1024, backupTime, backupFileName)
        } catch (e: Exception) {
            log.error("Backup failed, caused by ${e.message}")
            return BackupDataModel(-1, backupTime, "no-file")
        }
    }
}