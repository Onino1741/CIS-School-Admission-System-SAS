package edu.sehs4701.sas.web;

import edu.sehs4701.sas.domain.User;
import edu.sehs4701.sas.repo.UserRepository;
import edu.sehs4701.sas.service.AuthService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;

    public AuthController(AuthService authService, UserRepository userRepository) {
        this.authService = authService;
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    public Map<String, Object> register(@Valid @RequestBody RegisterRequest request) {
        User user = authService.register(request.name(), request.hkid(), request.phone(), request.email(), request.password());
        return Map.of("userId", user.getId(), "message", "Verification code sent.");
    }

    @PostMapping("/verify")
    public Map<String, String> verify(@Valid @RequestBody VerifyRequest request) {
        authService.verify(request.email(), request.code());
        return Map.of("message", "Email verified. You can log in.");
    }

    @PostMapping("/resend")
    public Map<String, String> resend(@Valid @RequestBody EmailRequest request) {
        authService.resend(request.email());
        return Map.of("message", "A new verification code has been sent.");
    }

    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody LoginRequest request, HttpSession session) {
        User user = authService.login(request.email(), request.password());
        SessionUser.save(session, user.getId(), user.getRole());
        return Map.of("userId", user.getId(), "role", user.getRole().name(), "name", user.getName());
    }

    @PostMapping("/logout")
    public Map<String, String> logout(HttpSession session) {
        session.invalidate();
        return Map.of("message", "Signed out.");
    }

    @GetMapping("/me")
    public Map<String, Object> me(HttpSession session) {
        Long id = SessionUser.requireId(session);
        User user = userRepository.findById(id).orElseThrow();
        return Map.of(
                "userId", user.getId(),
                "name", user.getName(),
                "email", user.getEmail(),
                "role", user.getRole().name(),
                "emailVerified", user.isEmailVerified()
        );
    }

    public record RegisterRequest(
            @NotBlank(message = "is required") String name,
            @NotBlank(message = "is required") String hkid,
            @NotBlank(message = "is required") String phone,
            @Email @NotBlank(message = "is required") String email,
            @NotBlank(message = "is required") @Size(min = 8, max = 72) String password
    ) {
    }

    public record VerifyRequest(@Email @NotBlank String email, @NotBlank String code) {
    }

    public record EmailRequest(@Email @NotBlank String email) {
    }

    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {
    }
}
