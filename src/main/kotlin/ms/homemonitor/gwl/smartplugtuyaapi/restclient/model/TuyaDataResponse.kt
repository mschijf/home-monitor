package ms.homemonitor.gwl.smartplugtuyaapi.restclient.model

data class TuyaDataResponse(
    val result: TuyaData?,
    val success: Boolean,
    val tid: String?,
    val t: Long?,
)