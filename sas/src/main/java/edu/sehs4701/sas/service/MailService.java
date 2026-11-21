package edu.sehs4701.sas.service;

import edu.sehs4701.sas.domain.Application;
import edu.sehs4701.sas.domain.EmailLog;
import edu.sehs4701.sas.domain.EmailType;
import edu.sehs4701.sas.domain.User;
import edu.sehs4701.sas.repo.EmailLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailService {

    private static final Logger log = LoggerFactory.getLogger(MailService.class);

    private final EmailLogRepository emailLogRepository;
    private final ObjectProvider<JavaMailSender> mailSender;

    public MailService(EmailLogRepository emailLogRepository, ObjectProvider<JavaMailSender> mailSender) {
        this.emailLogRepository = emailLogRepository;
        this.mailSender = mailSender;
    }

    public void send(User user, Application application, EmailType type, String subject, String body) {
        EmailLog entry = new EmailLog();
        entry.setUser(user);
        entry.setApplication(application);
        entry.setType(type);
        emailLogRepository.save(entry);

        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null) {
            log.info("Mail is not configured. {} to {}: {}", type, user.getEmail(), body);
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(user.getEmail());
            message.setSubject(subject);
            message.setText(body);
            sender.send(message);
        } catch (RuntimeException ex) {
            log.warn("Could not send {} to {}. The email is still recorded. {}", type, user.getEmail(), ex.getMessage());
            log.info("Email body for {}: {}", user.getEmail(), body);
        }
    }
}
