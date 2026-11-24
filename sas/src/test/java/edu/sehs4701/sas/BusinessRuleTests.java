package edu.sehs4701.sas;

import edu.sehs4701.sas.domain.Application;
import edu.sehs4701.sas.domain.ApplicationStatus;
import edu.sehs4701.sas.domain.CodePurpose;
import edu.sehs4701.sas.domain.EmailType;
import edu.sehs4701.sas.domain.OfferStatus;
import edu.sehs4701.sas.domain.ProgrammePlace;
import edu.sehs4701.sas.domain.User;
import edu.sehs4701.sas.domain.UserRole;
import edu.sehs4701.sas.repo.ApplicationRepository;
import edu.sehs4701.sas.repo.EmailLogRepository;
import edu.sehs4701.sas.repo.ProgrammePlaceRepository;
import edu.sehs4701.sas.repo.UserRepository;
import edu.sehs4701.sas.repo.VerificationCodeRepository;
import edu.sehs4701.sas.service.ApplicationService;
import edu.sehs4701.sas.service.AuthService;
import edu.sehs4701.sas.web.ApiException;
import edu.sehs4701.sas.web.SessionUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Automated checks for the test cases marked "Planned" in the Functional Specification (Chapter 7).
 * Every test runs in a transaction that is rolled back, so the database keeps no test data.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BusinessRuleTests {

    @Autowired AuthService authService;
    @Autowired ApplicationService applicationService;
    @Autowired ApplicationRepository applicationRepository;
    @Autowired ProgrammePlaceRepository placeRepository;
    @Autowired EmailLogRepository emailLogRepository;
    @Autowired VerificationCodeRepository codeRepository;
    @Autowired UserRepository userRepository;
    @Autowired MockMvc mockMvc;

    private User register(String email) {
        String hkid = "T" + UUID.randomUUID().toString().substring(0, 7).toUpperCase() + "(1)";
        User user = authService.register("Test " + email, hkid, "60000000", email, "Passw0rd!1");
        return user;
    }

    private User verifiedMember() {
        String email = "m" + UUID.randomUUID().toString().substring(0, 8) + "@example.com";
        User user = register(email);
        String code = codeRepository.findByUserAndPurposeAndUsedFalse(user, CodePurpose.REGISTER).get(0).getCode();
        authService.verify(email, code);
        return user;
    }

    private ProgrammePlace openPlace() {
        return placeRepository.findAll().stream()
                .filter(p -> !p.getDeadline().isBefore(LocalDate.now()))
                .findFirst().orElseThrow();
    }

    private ApiException failure(Runnable action) {
        return assertThrows(ApiException.class, action::run);
    }

    @Test
    void tc03_duplicateEmailIsRejected() {
        String email = "dup" + UUID.randomUUID().toString().substring(0, 6) + "@example.com";
        register(email);
        ApiException ex = failure(() -> register(email));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
    }

    @Test
    void tc05_wrongAndExpiredCodesAreRejected() {
        String email = "otp" + UUID.randomUUID().toString().substring(0, 6) + "@example.com";
        User user = register(email);
        ApiException wrong = failure(() -> authService.verify(email, "000000"));
        assertEquals(HttpStatus.BAD_REQUEST, wrong.getStatus());
        codeRepository.findByUserAndPurposeAndUsedFalse(user, CodePurpose.REGISTER)
                .forEach(c -> c.setExpiresAt(LocalDateTime.now().minusMinutes(1)));
        ApiException expired = failure(() -> authService.verify(email, "123456"));
        assertEquals(HttpStatus.BAD_REQUEST, expired.getStatus());
        assertTrue(expired.getMessage().contains("expired"));
    }

    @Test
    void tc08_wrongPasswordIsRejected() {
        User member = verifiedMember();
        ApiException ex = failure(() -> authService.login(member.getEmail(), "not-the-password"));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
    }

    @Test
    void tc16_submittedApplicationHasNoEditEndpoint() throws Exception {
        int put = mockMvc.perform(MockMvcRequestBuilders.put("/api/applications/1")).andReturn().getResponse().getStatus();
        int delete = mockMvc.perform(MockMvcRequestBuilders.delete("/api/applications/1")).andReturn().getResponse().getStatus();
        assertTrue(put == 404 || put == 405, "PUT status " + put);
        assertTrue(delete == 404 || delete == 405, "DELETE status " + delete);
    }

    @Test
    void tc17_acknowledgementEmailIsRecorded() {
        User member = verifiedMember();
        Application application = applicationService.submit(member.getId(), openPlace().getId());
        assertTrue(emailLogRepository.existsByApplicationIdAndType(application.getId(), EmailType.APPLICATION_ACK));
    }

    @Test
    void tc33_demoMailboxShowsVerificationAndAcknowledgementEmails() throws Exception {
        User member = verifiedMember();
        applicationService.submit(member.getId(), openPlace().getId());

        String guestJson = mockMvc.perform(MockMvcRequestBuilders.get("/api/mailbox").param("email", member.getEmail()))
                .andReturn().getResponse().getContentAsString();
        assertTrue(guestJson.contains("\"type\":\"OTP\""), guestJson);
        assertFalse(guestJson.contains("\"type\":\"APPLICATION_ACK\""), guestJson);

        String ownJson = mockMvc.perform(MockMvcRequestBuilders.get("/api/mailbox")
                        .sessionAttr(SessionUser.USER_ID, member.getId())
                        .sessionAttr(SessionUser.ROLE, member.getRole().name()))
                .andReturn().getResponse().getContentAsString();
        assertTrue(ownJson.contains("\"type\":\"OTP\""), ownJson);
        assertTrue(ownJson.contains("\"type\":\"APPLICATION_ACK\""), ownJson);
        assertTrue(ownJson.contains("\"subject\""), ownJson);
        assertTrue(ownJson.contains("\"body\""), ownJson);

        int forbidden = mockMvc.perform(MockMvcRequestBuilders.get("/api/mailbox")
                        .param("email", "other@example.com")
                        .sessionAttr(SessionUser.USER_ID, member.getId())
                        .sessionAttr(SessionUser.ROLE, member.getRole().name()))
                .andReturn().getResponse().getStatus();
        assertEquals(403, forbidden);

        User admin = userRepository.findByEmail("admin@cis.edu.hk").orElseThrow();
        assertEquals(UserRole.ADMIN, admin.getRole());
        String adminJson = mockMvc.perform(MockMvcRequestBuilders.get("/api/mailbox")
                        .param("email", member.getEmail())
                        .sessionAttr(SessionUser.USER_ID, admin.getId())
                        .sessionAttr(SessionUser.ROLE, UserRole.ADMIN.name()))
                .andReturn().getResponse().getContentAsString();
        assertTrue(adminJson.contains("\"type\":\"APPLICATION_ACK\""), adminJson);
    }

    @Test
    void tc25_memberCannotUseAnotherMembersApplication() {
        User a = verifiedMember();
        User b = verifiedMember();
        Application application = applicationService.submit(a.getId(), openPlace().getId());
        assertTrue(applicationService.mine(b.getId()).stream().noneMatch(x -> x.getId().equals(application.getId())));
        ApiException ex = failure(() -> applicationService.respond(b.getId(), application.getId(), true));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
    }

    @Test
    void tc30_reminderIsSentAndUnansweredOfferExpires() {
        User member = verifiedMember();
        User other = verifiedMember();
        ProgrammePlace place = openPlace();
        LocalDate today = LocalDate.now(java.time.ZoneId.of("Asia/Hong_Kong"));

        Application dueTomorrow = released(member, place, today.plusDays(1));
        Application pastDue = released(other, place, today.minusDays(1));

        applicationService.sendRemindersAndExpireOffers();

        assertTrue(emailLogRepository.existsByApplicationIdAndType(dueTomorrow.getId(), EmailType.REMINDER));
        assertEquals(OfferStatus.PENDING, dueTomorrow.getOfferStatus());
        assertEquals(OfferStatus.EXPIRED, pastDue.getOfferStatus());
    }

    private Application released(User member, ProgrammePlace place, LocalDate replyDeadline) {
        Application application = new Application();
        application.setStudent(member);
        application.setProgrammePlace(place);
        application.setStatus(ApplicationStatus.SUCCESS);
        application.setReleased(true);
        application.setOfferStatus(OfferStatus.PENDING);
        application.setOfferReplyDeadline(replyDeadline);
        return applicationRepository.saveAndFlush(application);
    }
}
