package ms.homemonitor.gwl.water.repository

import ms.homemonitor.gwl.water.repository.model.ShowerUsageEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface ShowerUsageRepository : JpaRepository<ShowerUsageEntity, LocalDateTime>
