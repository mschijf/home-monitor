package ms.homemonitor.gwl.heat.repository

import ms.homemonitor.gwl.summary.repository.RepositoryWithTotals
import ms.homemonitor.gwl.heat.repository.model.HeatEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface HeatRepository: JpaRepository<HeatEntity, LocalDateTime>, RepositoryWithTotals {

    fun findByTimeBetweenOrderByTime(from: LocalDateTime, until: LocalDateTime): List<HeatEntity>

    @Query(value = "SELECT\n" +
            "    COALESCE(\n" +
            "        MAX(heat_gj) FILTER (WHERE time < '2026-12-01')\n" +
            "        - MIN(heat_gj) FILTER (WHERE time < '2026-12-01'),\n" +
            "        0\n" +
            "    )\n" +
            "    +\n" +
            "    COALESCE(\n" +
            "        MAX(heat_gj) FILTER (WHERE time >= '2026-12-01')\n" +
            "        - MIN(heat_gj) FILTER (WHERE time >= '2026-12-01'),\n" +
            "        0\n" +
            "    ) AS energy_used\n" +
            "FROM heat\n" +
            "WHERE time >= :from\n" +
            "  AND time <= :end;", nativeQuery = true)
    override fun getTotalBetweenDates(@Param("from")from: LocalDateTime, @Param("end")end: LocalDateTime): Double
}