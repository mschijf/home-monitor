package ms.homemonitor.common.admin.repository

import ms.homemonitor.common.admin.repository.model.AdminTimestampEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface AdminTimestampRepository: JpaRepository<AdminTimestampEntity, String>