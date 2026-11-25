package edu.sehs4701.sas.service;

import edu.sehs4701.sas.domain.Application;
import edu.sehs4701.sas.domain.ApplicationStatus;
import edu.sehs4701.sas.domain.EmailType;
import edu.sehs4701.sas.domain.OfferStatus;
import edu.sehs4701.sas.domain.ProgrammePlace;
import edu.sehs4701.sas.domain.User;
import edu.sehs4701.sas.domain.UserRole;
import edu.sehs4701.sas.repo.ApplicationRepository;
import edu.sehs4701.sas.repo.EmailLogRepository;
import edu.sehs4701.sas.repo.ProgrammePlaceRepository;
import edu.sehs4701.sas.repo.UserRepository;
import edu.sehs4701.sas.web.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.EnumSet;
import java.util.List;

@Service
public class ApplicationService {

    static final ZoneId ZONE = ZoneId.of("Asia/Hong_Kong");
    static final List<OfferStatus> CLOSED = List.copyOf(EnumSet.of(OfferStatus.REJECTED, OfferStatus.EXPIRED));

    private final ApplicationRepository applicationRepository;
    private final ProgrammePlaceRepository placeRepository;
    private final UserRepository userRepository;
    private final EmailLogRepository emailLogRepository;
    private final MailService mailService;
    private final int offerDays;

    public ApplicationService(ApplicationRepository applicationRepository,
                              ProgrammePlaceRepository placeRepository,
                              UserRepository userRepository,
                              EmailLogRepository emailLogRepository,
                              MailService mailService,
                              @Value("${app.offer-days}") int offerDays) {
        this.applicationRepository = applicationRepository;
        this.placeRepository = placeRepository;
        this.userRepository = userRepository;
        this.emailLogRepository = emailLogRepository;
        this.mailService = mailService;
        this.offerDays = offerDays;
    }

    @Transactional
    public Application submit(Long studentId, Long programmePlaceId) {
        User student = requireStudent(studentId);
        ProgrammePlace place = placeRepository.findByIdWithProgramme(programmePlaceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "That programme level does not exist."));
        LocalDate today = LocalDate.now(ZONE);
        if (today.isAfter(place.getDeadline())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "The application deadline has passed.");
        }
        long active = applicationRepository.countActiveForProgramme(
                place.getProgramme().getId(), student.getId(), CLOSED, ApplicationStatus.FAIL);
        if (active > 0) {
            throw new ApiException(HttpStatus.CONFLICT, "You already have an active application for this programme.");
        }
        if (applicationRepository.existsByStudentIdAndProgrammePlaceId(student.getId(), place.getId())) {
            throw new ApiException(HttpStatus.CONFLICT, "You have already applied for this programme level.");
        }
        Application application = new Application();
        application.setStudent(student);
        application.setProgrammePlace(place);
        application.setStatus(null);
        application.setOfferStatus(OfferStatus.PENDING);
        application.setReleased(false);
        applicationRepository.save(application);
        mailService.send(
                student,
                application,
                EmailType.APPLICATION_ACK,
                "CIS SAS application received",
                "Your application for " + place.getProgramme().getCode() + " " + place.getLevel() + " has been received."
        );
        return application;
    }

    @Transactional(readOnly = true)
    public List<Application> mine(Long studentId) {
        requireStudent(studentId);
        return applicationRepository.findByStudentIdOrderBySubmittedAtDesc(studentId);
    }

    @Transactional
    public Application respond(Long studentId, Long applicationId, boolean accept) {
        Application application = ownApplication(studentId, applicationId);
        if (!application.isReleased() || application.getStatus() != ApplicationStatus.SUCCESS) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "There is no Success offer to respond to.");
        }
        if (application.getOfferStatus() != OfferStatus.PENDING) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This offer has already been answered.");
        }
        if (application.getOfferReplyDeadline() != null
                && LocalDate.now(ZONE).isAfter(application.getOfferReplyDeadline())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "The 7-day reply period has ended.");
        }
        application.setOfferStatus(accept ? OfferStatus.ACCEPTED : OfferStatus.REJECTED);
        return application;
    }

    @Transactional
    public int sendRemindersAndExpireOffers() {
        LocalDate today = LocalDate.now(ZONE);
        int changes = 0;
        List<Application> dueForReminder = applicationRepository
                .findByStatusAndReleasedTrueAndOfferStatusAndOfferReplyDeadline(
                        ApplicationStatus.SUCCESS, OfferStatus.PENDING, today.plusDays(1));
        for (Application application : dueForReminder) {
            if (emailLogRepository.existsByApplicationIdAndType(application.getId(), EmailType.REMINDER)) {
                continue;
            }
            mailService.send(
                    application.getStudent(),
                    application,
                    EmailType.REMINDER,
                    "CIS SAS offer reminder",
                    "Please accept or reject your Success offer by " + application.getOfferReplyDeadline() + "."
            );
            changes++;
        }
        List<Application> expired = applicationRepository
                .findByStatusAndReleasedTrueAndOfferStatusAndOfferReplyDeadlineBefore(
                        ApplicationStatus.SUCCESS, OfferStatus.PENDING, today);
        for (Application application : expired) {
            application.setOfferStatus(OfferStatus.EXPIRED);
            changes++;
        }
        return changes;
    }

    public int getOfferDays() {
        return offerDays;
    }

    private Application ownApplication(Long studentId, Long applicationId) {
        Application application = applicationRepository.findByIdWithDetails(applicationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Application not found."));
        if (!application.getStudent().getId().equals(studentId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only view your own application.");
        }
        return application;
    }

    private User requireStudent(Long studentId) {
        User user = userRepository.findById(studentId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Login required."));
        if (user.getRole() != UserRole.STUDENT) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only a member can apply.");
        }
        return user;
    }
}
