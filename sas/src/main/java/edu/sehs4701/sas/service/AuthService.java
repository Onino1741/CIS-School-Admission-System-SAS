package edu.sehs4701.sas.service;

import edu.sehs4701.sas.domain.CodePurpose;
import edu.sehs4701.sas.domain.EmailType;
import edu.sehs4701.sas.domain.User;
import edu.sehs4701.sas.domain.UserRole;
import edu.sehs4701.sas.domain.VerificationCode;
import edu.sehs4701.sas.repo.UserRepository;
import edu.sehs4701.sas.repo.VerificationCodeRepository;
import edu.sehs4701.sas.web.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final VerificationCodeRepository codeRepository;
    private final MailService mailService;
    private final PasswordEncoder passwordEncoder;
    private final int otpMinutes;
    private final SecureRandom random = new SecureRandom();

    public AuthService(UserRepository userRepository,
                       VerificationCodeRepository codeRepository,
                       MailService mailService,
                       PasswordEncoder passwordEncoder,
                       @Value("${app.otp-minutes}") int otpMinutes) {
        this.userRepository = userRepository;
        this.codeRepository = codeRepository;
        this.mailService = mailService;
        this.passwordEncoder = passwordEncoder;
        this.otpMinutes = otpMinutes;
    }

    @Transactional
    public User register(String name, String hkid, String phone, String email, String password) {
        // BR-01 / TC-02: name, HKID, phone, email and password are all required.
        if (name == null || name.isBlank() || hkid == null || hkid.isBlank()
                || phone == null || phone.isBlank() || email == null || email.isBlank()
                || password == null || password.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Name, HKID, phone, email and password are required.");
        }
        String normalisedEmail = email.trim().toLowerCase();
        if (userRepository.existsByEmail(normalisedEmail)) {
            throw new ApiException(HttpStatus.CONFLICT, "This email is already registered.");
        }
        if (userRepository.existsByHkid(hkid.trim())) {
            throw new ApiException(HttpStatus.CONFLICT, "This HKID is already registered.");
        }
        User user = new User();
        user.setName(name.trim());
        user.setHkid(hkid.trim());
        user.setPhone(phone.trim());
        user.setEmail(normalisedEmail);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(UserRole.STUDENT);
        user.setEmailVerified(false);
        userRepository.save(user);
        issueCode(user);
        return user;
    }

    @Transactional
    public void resend(String email) {
        User user = findByEmail(email);
        if (user.isEmailVerified()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This email is already verified.");
        }
        issueCode(user);
    }

    @Transactional
    public void verify(String email, String code) {
        User user = findByEmail(email);
        if (user.isEmailVerified()) {
            return;
        }
        if (code == null || !code.matches("\\d{6}")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Enter the 6-digit verification code.");
        }
        VerificationCode saved = codeRepository
                .findFirstByUserAndPurposeAndUsedFalseOrderByIdDesc(user, CodePurpose.REGISTER)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Request a new verification code."));
        if (saved.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "The verification code has expired.");
        }
        if (!saved.getCode().equals(code)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "The verification code is incorrect.");
        }
        saved.setUsed(true);
        user.setEmailVerified(true);
    }

    @Transactional(readOnly = true)
    public User login(String email, String password) {
        User user = findByEmail(email);
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "The email or password is incorrect.");
        }
        if (user.getRole() == UserRole.STUDENT && !user.isEmailVerified()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Verify the email before login.");
        }
        return user;
    }

    private User findByEmail(String email) {
        return userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No account uses this email."));
    }

    private void issueCode(User user) {
        codeRepository.findByUserAndPurposeAndUsedFalse(user, CodePurpose.REGISTER)
                .forEach(existing -> existing.setUsed(true));
        String code = String.format("%06d", random.nextInt(1_000_000));
        VerificationCode verificationCode = new VerificationCode();
        verificationCode.setUser(user);
        verificationCode.setCode(code);
        verificationCode.setPurpose(CodePurpose.REGISTER);
        verificationCode.setExpiresAt(LocalDateTime.now().plusMinutes(otpMinutes));
        verificationCode.setUsed(false);
        codeRepository.save(verificationCode);
        mailService.send(
                user,
                null,
                EmailType.OTP,
                "CIS SAS email verification",
                "Your one-time verification code is " + code + ". It expires in " + otpMinutes + " minutes."
        );
    }
}
