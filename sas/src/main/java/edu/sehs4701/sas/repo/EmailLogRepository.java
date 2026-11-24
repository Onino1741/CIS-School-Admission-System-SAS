package edu.sehs4701.sas.repo;

import edu.sehs4701.sas.domain.EmailLog;
import edu.sehs4701.sas.domain.EmailType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmailLogRepository extends JpaRepository<EmailLog, Long> {
    boolean existsByApplicationIdAndType(Long applicationId, EmailType type);

    List<EmailLog> findTop30ByUserEmailOrderByIdDesc(String email);
}
