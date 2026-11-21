package edu.sehs4701.sas.repo;

import edu.sehs4701.sas.domain.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
}
