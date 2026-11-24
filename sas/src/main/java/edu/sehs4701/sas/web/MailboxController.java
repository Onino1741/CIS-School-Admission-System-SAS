package edu.sehs4701.sas.web;

import edu.sehs4701.sas.domain.EmailLog;
import edu.sehs4701.sas.domain.EmailType;
import edu.sehs4701.sas.domain.User;
import edu.sehs4701.sas.domain.UserRole;
import edu.sehs4701.sas.repo.EmailLogRepository;
import edu.sehs4701.sas.repo.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/**
 * Demo Mailbox: stand-in for a mail client when no SMTP server is available.
 * Members always see only their own messages. Only the administrator may search by email.
 * Guests may read OTP messages for one address (registration before login).
 * Switch off with app.demo-mailbox=false when real SMTP is used.
 */
@RestController
@RequestMapping("/api/mailbox")
public class MailboxController {

    public record MailItem(Long id, String type, String subject, String body, String delivery, LocalDateTime sentAt) {
    }

    private final EmailLogRepository emailLogRepository;
    private final UserRepository userRepository;
    private final boolean enabled;

    public MailboxController(EmailLogRepository emailLogRepository,
                             UserRepository userRepository,
                             @Value("${app.demo-mailbox:true}") boolean enabled) {
        this.emailLogRepository = emailLogRepository;
        this.userRepository = userRepository;
        this.enabled = enabled;
    }

    @GetMapping
    public List<MailItem> messages(@RequestParam(required = false) String email, HttpSession session) {
        if (!enabled) {
            throw new ApiException(HttpStatus.NOT_FOUND, "The demo mailbox is switched off.");
        }

        Object sessionUserId = session.getAttribute(SessionUser.USER_ID);
        if (sessionUserId instanceof Long userId) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Login required."));

            if (user.getRole() == UserRole.ADMIN) {
                if (email == null || email.isBlank()) {
                    throw new ApiException(HttpStatus.BAD_REQUEST, "Email is required.");
                }
                return listAll(email.trim().toLowerCase(Locale.ROOT));
            }

            // Members: always own inbox; searching another address is not allowed.
            if (email != null && !email.isBlank()
                    && !user.getEmail().equalsIgnoreCase(email.trim())) {
                throw new ApiException(HttpStatus.FORBIDDEN, "Only the administrator can look up another email.");
            }
            return listAll(user.getEmail().toLowerCase(Locale.ROOT));
        }

        if (email == null || email.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Email is required.");
        }
        // Guests (registration): verification codes only.
        return emailLogRepository.findTop30ByUserEmailOrderByIdDesc(email.trim().toLowerCase(Locale.ROOT)).stream()
                .filter(log -> log.getType() == EmailType.OTP)
                .map(this::toItem)
                .toList();
    }

    private List<MailItem> listAll(String email) {
        return emailLogRepository.findTop30ByUserEmailOrderByIdDesc(email).stream()
                .map(this::toItem)
                .toList();
    }

    private MailItem toItem(EmailLog log) {
        return new MailItem(log.getId(), log.getType().name(), log.getSubject(), log.getBody(),
                log.getDelivery() == null ? "LOCAL" : log.getDelivery().name(), log.getSentAt());
    }
}
