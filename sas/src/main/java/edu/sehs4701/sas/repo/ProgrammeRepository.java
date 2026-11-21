package edu.sehs4701.sas.repo;

import edu.sehs4701.sas.domain.Programme;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProgrammeRepository extends JpaRepository<Programme, Long> {
    Optional<Programme> findByCode(String code);
}
