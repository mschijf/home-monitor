package ms.homemonitor.common.scheduler

import ms.homemonitor.gwl.electricity.service.HomeWizardElectricityService
import ms.homemonitor.gwl.heat.service.HeatService
import ms.homemonitor.climate.shelly.service.ShellyService
import ms.homemonitor.system.service.SystemService
import ms.homemonitor.climate.tado.service.TadoDayReportService
import ms.homemonitor.climate.tado.service.TadoService
import ms.homemonitor.gwl.water.service.HomeWizardWaterService
import ms.homemonitor.climate.weather.service.WeatherService
import ms.homemonitor.gwl.smartplug.service.SmartPlugService
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class Scheduler(
    private val homeWizardWaterService: HomeWizardWaterService,
    private val weatherService: WeatherService,
    private val tadoDayReportService: TadoDayReportService,
    private val tadoService: TadoService,
    private val systemService: SystemService,
    private val smartPlugService: SmartPlugService,
    private val shellyService: ShellyService,
    private val heatService: HeatService,
    private val homeWizardElectricityService: HomeWizardElectricityService
): AbstractBaseScheduler() {


    //-----------------------------------------------------------------------------------------------------------------
    // Electricity
    //-----------------------------------------------------------------------------------------------------------------
    @Scheduled(cron = "\${home-monitor.scheduler.electricity.detailed}")
    fun detailedElectricityMeasurement()  = runSafely { homeWizardElectricityService.processMeasurement(persistentStore = false) }

    @Scheduled(cron = "\${home-monitor.scheduler.electricity.regular}")
    fun minuteMeasurement()  = runSafely { homeWizardElectricityService.processMeasurement(persistentStore = true) }

    @Scheduled(cron = "\${home-monitor.scheduler.electricity.cleanup}")
    fun electricityCleanup()  = runSafely { homeWizardElectricityService.cleanupOldData(keepDays = 90L) }

    //-----------------------------------------------------------------------------------------------------------------
    // Heat
    //-----------------------------------------------------------------------------------------------------------------
    @Scheduled(cron = "\${home-monitor.scheduler.heat.regular}")
    fun heatMeasurement()  = runSafely { heatService.processMeasurement(persistentStore = true) }

    //-----------------------------------------------------------------------------------------------------------------
    // Shelly
    //-----------------------------------------------------------------------------------------------------------------
    @Scheduled(cron = "\${home-monitor.scheduler.shelly.regular}")
    fun shellyMeasurement()  = runSafely { shellyService.processMeasurement() }

    //-----------------------------------------------------------------------------------------------------------------
    // Smartplug
    //-----------------------------------------------------------------------------------------------------------------
    @Scheduled(cron = "\${home-monitor.scheduler.smartPlug.regular}")
    fun retrieveLocalSmartPlugData()  = runSafely { smartPlugService.processMeasurement() }

    //-----------------------------------------------------------------------------------------------------------------
    // System
    //-----------------------------------------------------------------------------------------------------------------
    @Scheduled(cron = "\${home-monitor.scheduler.system.dbStats}")
    fun dbStats()  = runSafely { systemService.processDbStats() }

    @Scheduled(cron = "\${home-monitor.scheduler.system.ping}")
    fun pingInfo()  = runSafely { systemService.processPing() }

    @Scheduled(cron = "\${home-monitor.scheduler.system.speedTest}")
    fun speedTest()  = runSafely { systemService.processSpeedTest() }

    @Scheduled(cron = "\${home-monitor.scheduler.system.backup}")
    fun doBackup() = runSafely {
        systemService.executeBackup()
        systemService.cleanUp()
    }

    @Scheduled(cron = "\${home-monitor.scheduler.system.dropboxFreeSpace}")
    fun dropboxBackupStats() = runSafely { systemService.processBackupStats() }

    @Scheduled(cron = "\${home-monitor.scheduler.system.temperature}")
    fun systemTemperatureMeasurement()  = runSafely { systemService.processMeasurement() }

    //-----------------------------------------------------------------------------------------------------------------
    // Tado
    //-----------------------------------------------------------------------------------------------------------------
    @Scheduled(cron = "\${home-monitor.scheduler.tado.regular}")
    fun tadoMeasurement() = runSafely { tadoService.processMeasurement() }

    @Scheduled(cron = "\${home-monitor.scheduler.tado.hourSummary}")
    fun tadoMeasurementHour() = runSafely { tadoDayReportService.processHourAggregateMeasurement() }

    @Scheduled(cron = "\${home-monitor.scheduler.tado.deviceState}")
    fun tadoBattery() = runSafely { tadoService.processDeviceInfo() }

    @Scheduled(cron = "\${home-monitor.scheduler.tado.cleanup}")
    fun tadoCleanup() = runSafely { tadoService.cleanupOldData(keepDays = 90L) }

    //-----------------------------------------------------------------------------------------------------------------
    // Water
    //-----------------------------------------------------------------------------------------------------------------
    @Scheduled(cron = "\${home-monitor.scheduler.water.detailed}")
    fun detailedWaterMeasurement() = runSafely { homeWizardWaterService.processMeasurement(false) }

    @Scheduled(cron = "\${home-monitor.scheduler.water.regular}")
    fun minuteWaterMeasurement() = runSafely { homeWizardWaterService.processMeasurement(true) }

    @Scheduled(cron = "\${home-monitor.scheduler.water.cleanup}")
    fun waterCleanup() = runSafely { homeWizardWaterService.cleanupOldData(90) }

    @Scheduled(cron = "\${home-monitor.scheduler.water.showerUsage}")
    fun showerUsage() = runSafely { homeWizardWaterService.processShowerUsage(LocalDate.now().minusDays(1)) }

    //-----------------------------------------------------------------------------------------------------------------
    // Weather
    //-----------------------------------------------------------------------------------------------------------------
    @Scheduled(cron = "\${home-monitor.scheduler.weather.regular}")
    fun weatherMeasurement()  = runSafely { weatherService.processMeasurement() }
}