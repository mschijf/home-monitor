package ms.homemonitor.common.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import ms.homemonitor.gwl.electricity.restclient.HomeWizardElectricityClient
import ms.homemonitor.gwl.electricity.restclient.model.HomeWizardElectricityData
import ms.homemonitor.gwl.heat.restclient.KamstGatewayHeatClient
import ms.homemonitor.gwl.heat.restclient.model.KamstGatewayHeatData
import ms.homemonitor.climate.shelly.restclient.ShellyClient
import ms.homemonitor.climate.shelly.restclient.model.ShellyThermometerData
import ms.homemonitor.gwl.smartplug.restclient.TuyaPlatformClient
import ms.homemonitor.gwl.smartplug.restclient.model.TuyaDataDetail
import ms.homemonitor.gwl.smartplug.restclient.model.TuyaDeviceMasterData
import ms.homemonitor.system.cliclient.DropboxClient
import ms.homemonitor.system.cliclient.PingClient
import ms.homemonitor.system.cliclient.SpeedTestClient
import ms.homemonitor.system.cliclient.SystemTemperatureClient
import ms.homemonitor.system.cliclient.model.BackupDataModel
import ms.homemonitor.system.cliclient.model.PingDataModel
import ms.homemonitor.system.cliclient.model.SpeedTestResultModel
import ms.homemonitor.system.cliclient.model.SystemTemperatureModel
import ms.homemonitor.system.service.SystemService
import ms.homemonitor.climate.tado.restclient.TadoAccessToken
import ms.homemonitor.climate.tado.restclient.TadoClient
import ms.homemonitor.climate.tado.restclient.model.TadoDayReport
import ms.homemonitor.climate.tado.restclient.model.TadoWeather
import ms.homemonitor.climate.tado.restclient.model.TadoZone
import ms.homemonitor.climate.tado.restclient.model.TadoZoneStates
import ms.homemonitor.climate.tado.service.TadoService
import ms.homemonitor.gwl.water.restclient.HomeWizardWaterClient
import ms.homemonitor.gwl.water.restclient.model.HomeWizardWaterData
import ms.homemonitor.gwl.water.service.HomeWizardWaterService
import ms.homemonitor.gwl.water.service.model.ShowerSession
import ms.homemonitor.climate.weather.restclient.WeatherApiClient
import ms.homemonitor.climate.weather.restclient.model.WeatherApiCurrentData
import ms.homemonitor.gwl.smartplug.cliclient.TuyaLocalClient
import ms.homemonitor.gwl.smartplug.cliclient.model.TuyaPlugResponse
import org.springframework.http.HttpStatus
import org.springframework.ui.ModelMap
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import org.springframework.web.servlet.ModelAndView
import java.time.LocalDate
import java.time.format.DateTimeFormatter


@RestController
class ControllerAdmin(
    private val homeWizardElectricityClient: HomeWizardElectricityClient,
    private val homeWizardWaterClient: HomeWizardWaterClient,
    private val homeWizardWaterService: HomeWizardWaterService,
    private val tadoAccessToken: TadoAccessToken,
    private val tadoRestClient: TadoClient,
    private val tadoService: TadoService,
    private val shellyRestClient: ShellyClient,
    private val systemTemperatureClient: SystemTemperatureClient,
    private val dropboxClient: DropboxClient,
    private val systemService: SystemService,
    private val tuyaPlatformClient: TuyaPlatformClient,
    private val weatherApiClient: WeatherApiClient,
    private val pingClient: PingClient,
    private val speedTestClient: SpeedTestClient,
    private val kamstGatewayHeatClient: KamstGatewayHeatClient,
    private val tuyaLocalClient: TuyaLocalClient,
) {

    private val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")
    private fun parseDate(dayParam: String?): LocalDate =
        try {
            if (dayParam != null) LocalDate.parse(dayParam, formatter) else LocalDate.now()
        } catch (_: Exception) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Parameter 'day' must be in format dd-MM-yyyy")
        }


    @GetMapping("/")
    fun home(model: ModelMap): ModelAndView {
        model.addAttribute("attribute", "redirectWithRedirectPrefix")
        return ModelAndView("redirect:/swagger-ui/index.html", model)
    }

    @Tag(name="1. Homewizard")
    @GetMapping("/admin/homewizard/electricity/current")
    fun homeWizardElectricity(): HomeWizardElectricityData {
        return homeWizardElectricityClient.getHomeWizardElectricityData()
    }

    @Tag(name="1. Homewizard")
    @GetMapping("/admin/homewizard/water/current")
    fun homeWizardWater(): HomeWizardWaterData {
        return homeWizardWaterClient.getHomeWizardWaterData()
    }

    @Tag(name="1. Homewizard")
    @GetMapping("/admin/water/showers")
    @Operation(
        summary = "Detect shower sessions for a given day",
        description = "Returns water usage sessions for the given day that are likely showers " +
                "(>= 20 liter, flow >= 1 L/min, warmth > 0). Gaps of up to 3 minutes within a session are allowed."
    )
    fun getShowers(
        @RequestParam(name = "day", required = false) dayParam: String?,
    ): List<ShowerSession> {
        return homeWizardWaterService.getShowers(parseDate(dayParam))
    }

    @Tag(name="1. Homewizard")
    @PostMapping("/admin/water/initshowers")
    @Operation(
        summary = "Init shower sessions from a given day",
        description = "Returns water usage sessions for the given day that are likely showers " +
                "(>= 20 liter, flow >= 1 L/min, warmth > 0). Gaps of up to 3 minutes within a session are allowed."
    )
    fun initShowersTable(
        @RequestParam(name = "fromDay", required = false) fromDayParam: String?,
    ) {
        return homeWizardWaterService.initShowers(parseDate(fromDayParam))
    }


    @Tag(name="2. Kamst-IR-Gateway")
    @GetMapping("/admin/kamst/current")
    @Operation(summary = "get the current heat data from Kamst (Stadsverwarming)")
    fun kamstGatewayHeat(): KamstGatewayHeatData {
        return kamstGatewayHeatClient.getKamstGatewayHeatData()
    }

    @Tag(name="3a. Tado - authentication")
    @PostMapping("/admin/tado/getAccessDeviceUrl")
    @Operation(
        summary = "Step 1 in re-assigning a device to tado. Use if tado does not respond anymore",
        description = "" +
                " See: https://support.tado.com/en/articles/8565472-how-do-i-authenticate-to-access-the-rest-api\n" +
                "\n" +
                " 1. execute via swagger: /admin/tado/getAccessDeviceUrl\n" +
                "   you get a response like\n" +
                "```\n" +
                "          {\n" +
                "            \"device_code\": \" ..... \",\n" +
                "            \"expires_in\": \"300\",\n" +
                "            \"interval\": 5,\n" +
                "            \"user_code\": \"ABCDEFG\",\n" +
                "            \"verification_uri\": \"https://login.tado.com/oauth2/device\",\n" +
                "            \"verification_uri_complete\": \"https://login.tado.com/oauth2/device?user_code=ABCDEFG\"\n" +
                "          }\n" +
                "```\n" +
                " 2. goto the url presented at 'verification_uri_complete' (so, in this example: https://login.tado.com/oauth2/device?user_code=ABCDEFG)\n" +
                " 3. submit the user_code, and login with tado credentials (in 1password)\n" +
                "\n" +
                " 4. final step: execute via swagger: /admin/tado/confirmDevice\n" +
                "/\n")
    fun tadoDeviceAuthorization(): Any? {
        return tadoAccessToken.newTadoAccessDeviceAuthorization()
    }

    @Tag(name="3a. Tado - authentication")
    @PostMapping("/admin/tado/confirmDevice")
    @Operation(
        summary = "Step 2 in re-assigning a device to tado. Use if tado does not respond anymore",
        description = "Just press execute, *after* you have done the steps described at Step 1")
    fun tadoConfirmDeviceAuthorization(): Any? {
        return tadoAccessToken.confirmNewTadoAccessDeviceAuthorization()
    }

    @Tag(name="3b. Tado")
    @GetMapping("/admin/tado/currentInside")
    fun tadoInside(): TadoZoneStates {
        return tadoRestClient.getAllZones()
    }

    @Tag(name="3b. Tado")
    @GetMapping("/admin/tado/currentOutside")
    fun tadoOutside(): TadoWeather {
        return tadoRestClient.getTadoOutsideWeather()
    }


    @Tag(name="3b. Tado")
    @GetMapping("/admin/tado/deviceString")
    fun tadoDeviceString(): String {
        return tadoRestClient.getTadoZonesForHomeAsString()
    }


    @Tag(name="3b. Tado")
    @GetMapping("/admin/tado/device")
    fun tadoDevice(): List<TadoZone> {
        return tadoRestClient.getTadoZones()
    }

    @Tag(name="3b. Tado")
    @PostMapping("/admin/tado/device")
    fun tadoStoreDeviceInfo(): List<TadoZone> {
        tadoService.processDeviceInfo()
        return tadoRestClient.getTadoZones()
    }

    @Tag(name="3b. Tado")
    @GetMapping("/admin/tado/dayreport")
    fun tadoHistorical(@RequestParam(name="day", required = false) inputDay: String = LocalDate.now().toString()): TadoDayReport {
        return tadoRestClient.getTadoHistoricalInfo(parseDate(inputDay))
    }

    @Tag(name="4. Shelly")
    @GetMapping("/admin/shelly/status")
    fun shellyStatus(): ShellyThermometerData {
        return shellyRestClient.getShellyThermometerData()
    }

    @Tag(name="5. Tuya")
    @GetMapping("/admin/tuya/devices/masterdata")
    fun getTuyaDeviceMasterData(): List<TuyaDeviceMasterData> {
        return tuyaPlatformClient.getTuyaDeviceMasterData()
    }

    @Tag(name="5. Tuya")
    @GetMapping("/admin/tuya/devices/{deviceId}")
    fun getTuyaData(@PathVariable deviceId: String,
                    @Parameter(description = "date in format dd-mm-yyyy") @RequestParam dateString: String): List<TuyaDataDetail> {

        val date = parseDate(dateString)
        return tuyaPlatformClient.getTuyaData(deviceId, date.atStartOfDay(), date.atStartOfDay().plusHours(24))
    }

    @Tag(name="5a. Tuya Local")
    @GetMapping("/admin/tuyalocal/dps")
    fun getTuyaDpsData(
        @RequestParam(name = "id", required = true) idParam: String,
        @RequestParam(name = "ip", required = true) ipParam: String,
        @RequestParam(name = "key", required = true) keyParam: String,
    ): TuyaPlugResponse {
        return tuyaLocalClient.getTuyaLocalData(idParam, ipParam, keyParam)
    }

    @Tag(name="6. System")
    @GetMapping("/admin/system/temperature/current")
    fun raspberrypi(): SystemTemperatureModel {
        return systemTemperatureClient.getSystemTemperature()
    }

    @Tag(name="6. System")
    @GetMapping("/admin/backupprocess/current")
    fun getBackupStats(): List<BackupDataModel> {
        return dropboxClient.getBackupStats()
    }

    @Tag(name="6. System")
    @GetMapping("/admin/backupprocess/space")
    fun getFreeBackupSpace(): Long {
        return dropboxClient.getFreeBackupSpace()
    }

    @Tag(name="6. System")
    @GetMapping("/admin/ping")
    fun getPing(): PingDataModel {
        return pingClient.getPingData()
    }

    @Tag(name="6. System")
    @GetMapping("/admin/speedtest")
    fun getSpeedTest(): SpeedTestResultModel {
        systemService.processSpeedTest()
        return speedTestClient.getSpeedTestData()
    }

    @Tag(name="6. System")
    @PostMapping("/admin/backup")
    fun executeBackup() {
        systemService.executeBackup()
    }

    @Tag(name="6. System")
    @DeleteMapping("/admin/backup/cleanup")
    fun cleanupBackup(@RequestParam keep: Int) {
        systemService.cleanUp(keep)
    }

    @Tag(name="7. Weatherapi")
    @GetMapping("/admin/weather/current")
    fun getCurrent(): WeatherApiCurrentData {
        return weatherApiClient.getCurrentWeather()
    }

}