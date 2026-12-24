package ms.homemonitor.climate.tado.repository

import ms.homemonitor.climate.tado.repository.model.TadoDeviceStateEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface TadoDeviceStateRepository : JpaRepository<TadoDeviceStateEntity, String>
