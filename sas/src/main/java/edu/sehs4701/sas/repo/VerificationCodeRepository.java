package edu.sehs4701.sas.repo;

import edu.sehs4701.sas.domain.CodePurpose;
import edu.sehs4701.sas.domain.User;
import edu.sehs4701.sas.domain.VerificationCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VerificationCodeRepository extends JpaRepository<VerificationCode, Long> {
    Optional<VerificationCode> findFirstByUserAndPurposeAndUsedFalseOrderByIdDesc(User user, CodePurpose purpose);
    List<VerificationCode> findByUserAndPurposeAndUsedFalse(User user, CodePurpose purpose);
}
