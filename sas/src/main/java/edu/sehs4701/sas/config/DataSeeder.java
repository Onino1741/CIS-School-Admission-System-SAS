package edu.sehs4701.sas.config;

import edu.sehs4701.sas.domain.Programme;
import edu.sehs4701.sas.domain.ProgrammePlace;
import edu.sehs4701.sas.domain.SchoolLevel;
import edu.sehs4701.sas.domain.User;
import edu.sehs4701.sas.domain.UserRole;
import edu.sehs4701.sas.repo.ProgrammePlaceRepository;
import edu.sehs4701.sas.repo.ProgrammeRepository;
import edu.sehs4701.sas.repo.UserRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataSeeder implements ApplicationRunner {

    public static final String ADMIN_EMAIL = "admin@cis.edu.hk";
    public static final String ADMIN_PASSWORD = "Admin#12345";

    private final ProgrammeRepository programmeRepository;
    private final ProgrammePlaceRepository placeRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(ProgrammeRepository programmeRepository,
                      ProgrammePlaceRepository placeRepository,
                      UserRepository userRepository,
                      PasswordEncoder passwordEncoder) {
        this.programmeRepository = programmeRepository;
        this.placeRepository = placeRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (programmeRepository.count() == 0) {
            Programme dse = programme("DSE", "Hong Kong Diploma of Secondary Education", "CIS DSE secondary programme.");
            Programme ib = programme("IB", "International Baccalaureate", "CIS IB secondary programme.");
            for (SchoolLevel level : SchoolLevel.values()) {
                place(dse, level, level == SchoolLevel.S1 ? 2 : 30, level == SchoolLevel.S2 ? LocalDate.of(2026, 11, 1) : LocalDate.of(2026, 12, 31));
                place(ib, level, 20, LocalDate.of(2026, 12, 31));
            }
        }
        if (userRepository.findByEmail(ADMIN_EMAIL).isEmpty()) {
            User admin = new User();
            admin.setName("SAS Administrator");
            admin.setHkid("A000000(0)");
            admin.setPhone("20000000");
            admin.setEmail(ADMIN_EMAIL);
            admin.setPasswordHash(passwordEncoder.encode(ADMIN_PASSWORD));
            admin.setRole(UserRole.ADMIN);
            admin.setEmailVerified(true);
            userRepository.save(admin);
        }
    }

    private Programme programme(String code, String name, String description) {
        Programme programme = new Programme();
        programme.setCode(code);
        programme.setName(name);
        programme.setDescription(description);
        return programmeRepository.save(programme);
    }

    private void place(Programme programme, SchoolLevel level, int capacity, LocalDate deadline) {
        ProgrammePlace place = new ProgrammePlace();
        place.setProgramme(programme);
        place.setLevel(level);
        place.setCapacity(capacity);
        place.setDeadline(deadline);
        placeRepository.save(place);
    }
}
