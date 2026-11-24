package edu.sehs4701.sas.web;

import edu.sehs4701.sas.domain.ApplicationStatus;
import edu.sehs4701.sas.service.AdminService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/applications")
    public List<ApplicationResponse> list(@RequestParam(required = false) Long programmePlaceId, HttpSession session) {
        return adminService.list(SessionUser.requireId(session), programmePlaceId).stream()
                .map(application -> ApplicationResponse.from(application, true))
                .toList();
    }

    @PostMapping("/applications/{id}/decision")
    public ApplicationResponse saveDecision(@PathVariable Long id,
                                            @Valid @RequestBody DecisionRequest request,
                                            HttpSession session) {
        return ApplicationResponse.from(
                adminService.saveDecision(SessionUser.requireId(session), id, request.status()),
                true
        );
    }

    @PostMapping("/applications/{id}/release")
    public ApplicationResponse release(@PathVariable Long id, HttpSession session) {
        return ApplicationResponse.from(adminService.release(SessionUser.requireId(session), id), true);
    }

    @PostMapping("/programme-places/{id}/promote")
    public ApplicationResponse promote(@PathVariable Long id, HttpSession session) {
        return ApplicationResponse.from(adminService.promoteOneWait(SessionUser.requireId(session), id), true);
    }

    @PostMapping("/programme-places/{id}")
    public PlaceResponse updatePlace(@PathVariable Long id,
                                     @RequestBody PlaceUpdateRequest request,
                                     HttpSession session) {
        var place = adminService.updatePlace(SessionUser.requireId(session), id, request.deadline(), request.capacity());
        return new PlaceResponse(place.getId(), place.getProgramme().getId(), place.getProgramme().getCode(),
                place.getLevel().name(), place.getCapacity(), place.getDeadline().toString());
    }

    public record DecisionRequest(@NotNull ApplicationStatus status) {
    }

    public record PlaceUpdateRequest(java.time.LocalDate deadline, Integer capacity) {
    }
}
