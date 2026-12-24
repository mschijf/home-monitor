package ms.homemonitor.climate.tado.restclient.model

data class TadoZone(
    val id: Int,
    val name: String,
    val type: String,
    val devices: List<TadoDevice>
)