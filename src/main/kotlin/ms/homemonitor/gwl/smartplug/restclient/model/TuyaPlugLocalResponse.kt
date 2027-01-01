package ms.homemonitor.gwl.smartplug.restclient.model

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty

//DPS 19 (1570 → 601): 157.0 W → 60.1 W (your primary sensor).
//DPS 20 (2405 → 2369): 240.5 V → 236.9 V (mains voltage).
//DPS 18 (717 → 353): 717 mA → 353 mA (current).
//
//DPS 22 through 25 (656, 32258, 18272, 2280):
//       These are the fixed factory calibration constants of the energy metering chip
//       (they never change).
//
// ignore DPS 17, it is reset by tuya everytime it has used the data


@JsonIgnoreProperties(ignoreUnknown = true)
data class TuyaPlugResponse(
    @JsonProperty("dps")
    val dps: TuyaPlugDps,

    @JsonProperty("Error")
    val error: String? = null
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class TuyaPlugDps(
    /** DPS 1: Switch state (true = ON, false = OFF) */
    @JsonProperty("1")
    val isOn: Boolean = false,

    /** DPS 9: Countdown timer remaining in seconds */
    @JsonProperty("9")
    val countdownSeconds: Int = 0,

    /** DPS 17: Added electricity buffer counter (in 0.01 kWh, resets periodically) */
    @JsonProperty("17")
    val addedEnergyBufferRaw: Int = 0,

    /** DPS 18: Current in milliamperes (mA) */
    @JsonProperty("18")
    val currentMa: Int = 0,

    /** DPS 19: Active power in deciWatts (dW = W * 10) */
    @JsonProperty("19")
    val powerDeciWatt: Int = 0,

    /** DPS 20: Mains voltage in deciVolts (dV = V * 10) */
    @JsonProperty("20")
    val voltageDeciVolt: Int = 0,

    /** DPS 21: Factory test / internal status flag */
    @JsonProperty("21")
    val testBit: Int = 0,

    /** DPS 22: Factory voltage calibration coefficient */
    @JsonProperty("22")
    val voltageCoefficient: Int = 0,

    /** DPS 23: Factory current calibration coefficient */
    @JsonProperty("23")
    val currentCoefficient: Int = 0,

    /** DPS 24: Factory power calibration coefficient */
    @JsonProperty("24")
    val powerCoefficient: Int = 0,

    /** DPS 25: Factory electricity calibration coefficient */
    @JsonProperty("25")
    val electricityCoefficient: Int = 0,

    /** DPS 26: Internal fault / overload bitmap (0 = no faults) */
    @JsonProperty("26")
    val faultCode: Int = 0,

    /** DPS 38: Relay behavior after power outage ("memory", "off", "on") */
    @JsonProperty("38")
    val powerOutageMode: String = "unknown",

    /** DPS 41: Cycle / random timer schedule string */
    @JsonProperty("41")
    val cycleSchedule: String = "",

    /** DPS 42: Random / inching timer schedule string */
    @JsonProperty("42")
    val randomSchedule: String = "",

    /** DPS 46: Child lock enabled (physical button lock) */
    @JsonProperty("46")
    val childLock: Boolean = false
)