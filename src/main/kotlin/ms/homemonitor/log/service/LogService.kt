package ms.homemonitor.log.service

import ms.homemonitor.log.LogProperties
import ms.homemonitor.log.service.model.LogLine
import ms.homemonitor.shared.tools.splitByCondition
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Service
class LogService (
    private val logProperties: LogProperties
) {

    private val log = LoggerFactory.getLogger(LogService::class.java)

    fun getLogs(): List<LogLine> {
        val file = File(logProperties.location)
        val list = if (file.exists() && file.length() > 0) {
            file
                .readLines()
                .splitByCondition { it.startsWithTime() }
                .filter { it.isNotEmpty() }
                .map { LogLine.of(it.joinToString("\n")) }
        } else {
            log.info("Cannot read from ${logProperties.location}")
            emptyList()
        }
        return list
    }

    private fun String.startsWithTime(): Boolean {
        val first = this.substringBefore(" ")
        return try {
            LocalDateTime.parse(first, DateTimeFormatter.ISO_DATE_TIME)
            true
        } catch (_: Exception) {
            false
        }
    }
}