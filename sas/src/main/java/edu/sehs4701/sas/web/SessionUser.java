package edu.sehs4701.sas.web;

import edu.sehs4701.sas.domain.UserRole;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;

public final class SessionUser {

    public static final String USER_ID = "userId";
    public static final String ROLE = "role";

    private SessionUser() {
    }

    public static void save(HttpSession session, Long userId, UserRole role) {
        session.setAttribute(USER_ID, userId);
        session.setAttribute(ROLE, role.name());
    }

    public static Long requireId(HttpSession session) {
        Object value = session.getAttribute(USER_ID);
        if (!(value instanceof Long id)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Login required.");
        }
        return id;
    }
}
