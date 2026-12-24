package ms.homemonitor.gwl.heat.repository.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "heat")
class HeatEntity(
    @Id
    @Column(name = "time", nullable = false, unique = true)
    val time: LocalDateTime = LocalDateTime.MIN,

    @Column(name = "delta_gj", nullable = true)
    var deltaGJ: BigDecimal? =  null,

    @Column(name = "heat_gj", nullable = true)
    var heatGJ: BigDecimal? =  null,

    @Column(name = "volume_m3", nullable = true)
    var volumeM3: BigDecimal? = null,
)