package edu.sehs4701.sas.repo;

import edu.sehs4701.sas.domain.Application;
import edu.sehs4701.sas.domain.ApplicationStatus;
import edu.sehs4701.sas.domain.OfferStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    @Query("""
            select a from Application a
            join fetch a.programmePlace p
            join fetch p.programme
            join fetch a.student
            where a.student.id = :studentId
            order by a.submittedAt desc
            """)
    List<Application> findByStudentIdOrderBySubmittedAtDesc(@Param("studentId") Long studentId);

    @Query("""
            select a from Application a
            join fetch a.programmePlace p
            join fetch p.programme
            join fetch a.student
            where a.programmePlace.id = :programmePlaceId
            order by a.submittedAt asc
            """)
    List<Application> findByProgrammePlaceIdOrderBySubmittedAtAsc(@Param("programmePlaceId") Long programmePlaceId);

    @Query("""
            select a from Application a
            join fetch a.programmePlace p
            join fetch p.programme
            join fetch a.student
            where a.id = :id
            """)
    Optional<Application> findByIdWithDetails(@Param("id") Long id);

    @Query("""
            select a from Application a
            join fetch a.programmePlace p
            join fetch p.programme
            join fetch a.student
            order by a.submittedAt asc
            """)
    List<Application> findAllWithDetails();

    @Query("""
            select count(a) from Application a
            where a.programmePlace.programme.id = :programmeId
              and a.student.id = :studentId
              and a.offerStatus not in :closed
              and (a.released = false or a.status is null or a.status <> :fail)
            """)
    long countActiveForProgramme(@Param("programmeId") Long programmeId,
                                 @Param("studentId") Long studentId,
                                 @Param("closed") Collection<OfferStatus> closed,
                                 @Param("fail") ApplicationStatus fail);

    boolean existsByStudentIdAndProgrammePlaceId(Long studentId, Long programmePlaceId);

    @Query("""
            select count(a) from Application a
            where a.programmePlace.id = :placeId
              and a.status = :success
              and a.offerStatus not in :closed
              and a.id <> :excludeId
            """)
    long countOccupiedSeats(@Param("placeId") Long placeId,
                            @Param("success") ApplicationStatus success,
                            @Param("closed") Collection<OfferStatus> closed,
                            @Param("excludeId") Long excludeId);

    List<Application> findByStatusAndReleasedTrueAndOfferStatusAndOfferReplyDeadline(
            ApplicationStatus status, OfferStatus offerStatus, LocalDate replyDeadline);

    List<Application> findByStatusAndReleasedTrueAndOfferStatusAndOfferReplyDeadlineBefore(
            ApplicationStatus status, OfferStatus offerStatus, LocalDate today);
}
