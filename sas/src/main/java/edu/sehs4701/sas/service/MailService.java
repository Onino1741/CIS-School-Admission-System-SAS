package edu.sehs4701.sas.service;

import edu.sehs4701.sas.domain.Application;
import edu.sehs4701.sas.domain.EmailDelivery;
import edu.sehs4701.sas.domain.EmailLog;
import edu.sehs4701.sas.domain.EmailType;
import edu.sehs4701.sas.domain.User;
import edu.sehs4701.sas.repo.EmailLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Sends every SAS e-mail through SMTP when a mail server is available. Whatever happens, the full message
 * (subject and text) is stored in email_log, so the Demo Mailbox page can show it on a machine without a
 * mail server.
 */
@Service
public class MailService {

    private static final Logger log = LoggerFactory.getLogger(MailService.class);

    private final EmailLogRepository emailLogRepository;
    private final ObjectProvider<JavaMailSender> mailSender;
    private final String from;

    public MailService(EmailLogRepository emailLogRepository,
                       ObjectProvider<JavaMailSender> mailSender,
                       @Value("${app.mail-from:no-reply@cis.edu.hk}") String from) {
        this.emailLogRepository = emailLogRepository;
        this.mailSender = mailSender;
        this.from = from;
    }

    public void send(User user, Application application, EmailType type, String subject, String body) {
        EmailDelivery delivery = deliver(user.getEmail(), type, subject, body);

        EmailLog entry = new EmailLog();
        entry.setUser(user);
        entry.setApplication(application);
        entry.setType(type);
        entry.setSubject(subject);
        entry.setBody(body);
        entry.setDelivery(delivery);
        emailLogRepository.save(entry);
    }

    private EmailDelivery deliver(String to, EmailType type, String subject, String body) {
        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender != null) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(from);
                message.setTo(to);
                message.setSubject(subject);
                message.setText(body);
                sender.send(message);
                return EmailDelivery.SMTP;
            } catch (RuntimeException ex) {
                log.warn("No SMTP server accepted {} to {} ({}). The message is kept in email_log and the Demo Mailbox.",
                        type, to, ex.getClass().getSimpleName());
            }
        }
        log.info("Email body for {}: {}", to, body);
        return EmailDelivery.LOCAL;
    }
}
