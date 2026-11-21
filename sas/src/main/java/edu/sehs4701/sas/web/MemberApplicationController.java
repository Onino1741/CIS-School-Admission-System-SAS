package edu.sehs4701.sas.web;

import edu.sehs4701.sas.domain.Application;
import edu.sehs4701.sas.service.ApplicationService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class MemberApplicationController {

    private final ApplicationService applicationService;

    public MemberApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    public ApplicationResponse submit(@Valid @RequestBody SubmitRequest request, HttpSession session) {
        Application application = applicationService.submit(SessionUser.requireId(session), request.programmePlaceId());
        return ApplicationResponse.from(application, true);
    }

    @GetMapping("/mine")
    public List<ApplicationResponse> mine(HttpSession session) {
        return applicationService.mine(SessionUser.requireId(session)).stream()
                .map(application -> ApplicationResponse.from(application, false))
                .toList();
    }

    @PostMapping("/{id}/accept")
    public ApplicationResponse accept(@PathVariable Long id, HttpSession session) {
        return ApplicationResponse.from(applicationService.respond(SessionUser.requireId(session), id, true), false);
    }

    @PostMapping("/{id}/reject")
    public ApplicationResponse reject(@PathVariable Long id, HttpSession session) {
        return ApplicationResponse.from(applicationService.respond(SessionUser.requireId(session), id, false), false);
    }

    public record SubmitRequest(@NotNull Long programmePlaceId) {
    }
}
