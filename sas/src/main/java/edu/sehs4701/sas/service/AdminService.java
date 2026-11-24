package edu.sehs4701.sas.service;

import edu.sehs4701.sas.domain.Application;
import edu.sehs4701.sas.domain.ApplicationStatus;
import edu.sehs4701.sas.domain.AuditAction;
import edu.sehs4701.sas.domain.AuditLog;
import edu.sehs4701.sas.domain.EmailType;
import edu.sehs4701.sas.domain.OfferStatus;
import edu.sehs4701.sas.domain.ProgrammePlace;
import edu.sehs4701.sas.domain.User;
import edu.sehs4701.sas.domain.UserRole;
import edu.sehs4701.sas.repo.ApplicationRepository;
import edu.sehs4701.sas.repo.AuditLogRepository;
import edu.sehs4701.sas.repo.ProgrammePlaceRepository;
import edu.sehs4701.sas.repo.UserRepository;
import edu.sehs4701.sas.web.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminService {

    private final ApplicationRepository applicationRepository;
    private final ProgrammePlaceRepository placeRepository;
    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;
    private final MailService mailService;
    private final ApplicationService applicationService;

    public AdminService(ApplicationRepository applicationRepository,
                        ProgrammePlaceRepository placeRepository,
                        UserRepository userRepository,
                        AuditLogRepository auditLogRepository,
                        MailService mailService,
                        ApplicationService applicationService) {
            this.applicationRepository = applicationRepository;
            this.placeRepository = placeRepository;
            this.userRepository = userRepository;
            this.auditLogRepository = auditLogRepository;
            this.mailService = mailService;
            this.applicationService = applicationService;
    }

    @Transactional(readOnly = true)
    public List<Application> list(Long adminId, Long programmePlaceId) {
        requireAdmin(adminId);
        if (programmePlaceId == null) {
            return applicationRepository.findAllWithDetails();
        }
        return applicationRepository.findByProgrammePlaceIdOrderBySubmittedAtAsc(programmePlaceId);
    }

    @Transactional
    public Application saveDecision(Long adminId, Long applicationId, ApplicationStatus status) {
        User admin = requireAdmin(adminId);
        Application application = load(applicationId);
        if (application.isReleased()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This result has already been released.");
        }
        assertDecisionOpen(application.getProgrammePlace());
        if (status == ApplicationStatus.SUCCESS) {
            assertSeatAvailable(application);
        }
        application.setStatus(status);
        application.setDecidedAt(LocalDateTime.now());
        audit(admin, application, actionFor(status), "Saved draft result " + status);
        return application;
    }

    @Transactional
    public Application release(Long adminId, Long applicationId) {
        User admin = requireAdmin(adminId);
        Application application = load(applicationId);
        if (application.getStatus() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Save a result before releasing it.");
        }
        if (application.isReleased()) {
            return application;
        }
        assertDecisionOpen(application.getProgrammePlace());
        if (application.getStatus() == ApplicationStatus.SUCCESS) {
            assertSeatAvailable(application);
            application.setOfferReplyDeadline(LocalDate.now(ApplicationService.ZONE).plusDays(applicationService.getOfferDays()));
            application.setOfferStatus(OfferStatus.PENDING);
        }
        application.setReleased(true);
        application.setReleasedAt(LocalDateTime.now());
        mailService.send(
                application.getStudent(),
                application,
                EmailType.RESULT,
                "CIS SAS admission result",
                "Your admission result is " + application.getStatus() + "."
        );
        audit(admin, application, actionFor(application.getStatus()), "Released result");
        return application;
    }

    @Transactional
    public Application promoteOneWait(Long adminId, Long programmePlaceId) {
        User admin = requireAdmin(adminId);
        ProgrammePlace place = placeRepository.findById(programmePlaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "That programme level does not exist."));
        assertDecisionOpen(place);
        Application waiting = applicationRepository.findByProgrammePlaceIdOrderBySubmittedAtAsc(programmePlaceId).stream()
                .filter(item -> item.isReleased() && item.getStatus() == ApplicationStatus.WAIT)
                .findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "There is no released Wait application to promote."));
        assertSeatAvailable(waiting);
        waiting.setStatus(ApplicationStatus.SUCCESS);
        waiting.setOfferStatus(OfferStatus.PENDING);
        waiting.setDecidedAt(LocalDateTime.now());
        waiting.setReleasedAt(LocalDateTime.now());
        waiting.setOfferReplyDeadline(LocalDate.now(ApplicationService.ZONE).plusDays(applicationService.getOfferDays()));
        mailService.send(
                waiting.getStudent(),
                waiting,
                EmailType.STATUS_CHANGE,
                "CIS SAS admission result updated",
                "Your result has changed from Wait to Success."
        );
        audit(admin, waiting, AuditAction.REASSIGN, "Promoted one Wait application to Success");
        return waiting;
    }

    @Transactional
    public ProgrammePlace updatePlace(Long adminId, Long programmePlaceId, LocalDate deadline, Integer capacity) {
        requireAdmin(adminId);
        ProgrammePlace place = placeRepository.findByIdWithProgramme(programmePlaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "That programme level does not exist."));
        if (capacity != null) {
            if (capacity < 0) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Seats cannot be negative.");
            }
            long occupied = applicationRepository.countOccupiedSeats(
                    place.getId(), ApplicationStatus.SUCCESS, ApplicationService.CLOSED, -1L);
            if (capacity < occupied) {
                throw new ApiException(HttpStatus.CONFLICT, "Seats cannot be lower than the Success results already given.");
            }
            place.setCapacity(capacity);
        }
        if (deadline != null) {
            place.setDeadline(deadline);
        }
        return place;
    }

    private void assertDecisionOpen(ProgrammePlace place) {
        if (!LocalDate.now(ApplicationService.ZONE).isAfter(place.getDeadline())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Results cannot be set before the application deadline.");
        }
    }

    private void assertSeatAvailable(Application application) {
        long occupied = applicationRepository.countOccupiedSeats(
                application.getProgrammePlace().getId(),
                ApplicationStatus.SUCCESS,
                ApplicationService.CLOSED,
                application.getId());
        if (occupied >= application.getProgrammePlace().getCapacity()) {
            throw new ApiException(HttpStatus.CONFLICT, "Success results cannot exceed the seats for this level.");
        }
    }

    private Application load(Long applicationId) {
        return applicationRepository.findByIdWithDetails(applicationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Application not found."));
    }

    private User requireAdmin(Long adminId) {
        User user = userRepository.findById(adminId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Login required."));
        if (user.getRole() != UserRole.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only the administrator can do this.");
        }
        return user;
    }

    private void audit(User admin, Application application, AuditAction action, String remark) {
        AuditLog log = new AuditLog();
        log.setAdmin(admin);
        log.setApplication(application);
        log.setAction(action);
        log.setRemark(remark);
        auditLogRepository.save(log);
    }

    private AuditAction actionFor(ApplicationStatus status) {
        if (status == ApplicationStatus.SUCCESS) {
            return AuditAction.APPROVE;
        }
        if (status == ApplicationStatus.FAIL) {
            return AuditAction.REJECT;
        }
        return AuditAction.WAIT;
    }
}
