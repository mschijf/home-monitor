package ms.homemonitor.gwl.heat.restclient.model

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty
import java.math.BigDecimal

@JsonIgnoreProperties(ignoreUnknown = true)
data class KamstGatewayHeatData(
    @JsonProperty("mac_address")
    val macAddress: String,

    @JsonProperty("gateway_model")
    val gatewayModel: String,

    @JsonProperty("startup_time")
    val startupTime: String,

    @JsonProperty("firmware_running")
    val firmwareRunning: String,

    @JsonProperty("firmware_available")
    val firmwareAvailable: String,

    @JsonProperty("firmware_update_available")
    val firmwareUpdateAvailable: Boolean,

    @JsonProperty("wifi_rssi")
    val wifiRssi: Int,

    @JsonProperty("mqtt_configured")
    val mqttConfigured: Boolean,

    @JsonProperty("heat_energy")
    val heatEnergyGJ: BigDecimal,

    @JsonProperty("cooling_energy")
    val coolingEnergy: Double,

    @JsonProperty("power")
    val power: Double,

    @JsonProperty("temp1")
    val temp1: Double,

    @JsonProperty("temp2")
    val temp2: Double,

    @JsonProperty("tempdiff")
    val tempDiff: Double,

    @JsonProperty("flow")
    val flow: Double,

    @JsonProperty("volume")
    val volumeM3: BigDecimal,

    @JsonProperty("minflow_m")
    val minFlowM: Double,

    @JsonProperty("maxflow_m")
    val maxFlowM: Double,

    @JsonProperty("minflowdate_m")
    val minFlowDateM: String,

    @JsonProperty("maxflowdate_m")
    val maxFlowDateM: String,

    @JsonProperty("minpower_m")
    val minPowerM: Double,

    @JsonProperty("maxpower_m")
    val maxPowerM: Double,

    @JsonProperty("avgtemp1_m")
    val avgTemp1M: Double,

    @JsonProperty("avgtemp2_m")
    val avgTemp2M: Double,

    @JsonProperty("minpowerdate_m")
    val minPowerDateM: String,

    @JsonProperty("maxpowerdate_m")
    val maxPowerDateM: String,

    @JsonProperty("minflow_y")
    val minFlowY: Double,

    @JsonProperty("maxflow_y")
    val maxFlowY: Double,

    @JsonProperty("minflowdate_y")
    val minFlowDateY: String,

    @JsonProperty("maxflowdate_y")
    val maxFlowDateY: String,

    @JsonProperty("minpower_y")
    val minPowerY: Double,

    @JsonProperty("maxpower_y")
    val maxPowerY: Double,

    @JsonProperty("avgtemp1_y")
    val avgTemp1Y: Double,

    @JsonProperty("avgtemp2_y")
    val avgTemp2Y: Double,

    @JsonProperty("minpowerdate_y")
    val minPowerDateY: String,

    @JsonProperty("maxpowerdate_y")
    val maxPowerDateY: String,

    @JsonProperty("temp1xm3")
    val temp1xm3: Double,

    @JsonProperty("temp2xm3")
    val temp2xm3: Double,

    @JsonProperty("infoevent")
    val infoEvent: Double,

    @JsonProperty("hourcounter")
    val hourCounter: Double,

    @JsonProperty("water_temp")
    val waterTemp: Double,

    @JsonProperty("meter_temp")
    val meterTemp: Double,

    @JsonProperty("battery_days_left")
    val batteryDaysLeft: String,

    @JsonProperty("device_time")
    val deviceTime: String,

    @JsonProperty("device_date")
    val deviceDate: String,

    @JsonProperty("leak_burst")
    val leakBurst: Int
)