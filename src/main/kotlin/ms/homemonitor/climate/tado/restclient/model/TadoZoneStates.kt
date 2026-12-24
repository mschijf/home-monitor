package ms.homemonitor.climate.tado.restclient.model

data class TadoZoneStates(
    val zoneStates: Map<String, TadoState>
)
