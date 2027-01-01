package ms.homemonitor.gwl.smartplugtuyaapi.restclient.model

data class TuyaAuthResponse(
    val result: TuyaAuth?,
    val success: Boolean,
    val tid: String?,
)