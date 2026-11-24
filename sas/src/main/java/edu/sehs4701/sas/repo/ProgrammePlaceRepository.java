package edu.sehs4701.sas.repo;

import edu.sehs4701.sas.domain.ProgrammePlace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProgrammePlaceRepository extends JpaRepository<ProgrammePlace, Long> {

    @Query("""
            select p from ProgrammePlace p
            join fetch p.programme
            where p.programme.id = :programmeId
            order by p.id
            """)
    List<ProgrammePlace> findByProgrammeIdOrderByLevelAsc(@Param("programmeId") Long programmeId);

    @Query("""
            select p from ProgrammePlace p
            join fetch p.programme
            order by p.programme.id, p.id
            """)
    List<ProgrammePlace> findAllWithProgramme();

    @Query("""
            select p from ProgrammePlace p
            join fetch p.programme
            where p.id = :id
            """)
    Optional<ProgrammePlace> findByIdWithProgramme(@Param("id") Long id);
}
