package edu.sehs4701.sas.web;

import edu.sehs4701.sas.service.ProgrammeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/programmes")
public class ProgrammeController {

    private final ProgrammeService programmeService;

    public ProgrammeController(ProgrammeService programmeService) {
        this.programmeService = programmeService;
    }

    @GetMapping
    public List<ProgrammeResponse> list() {
        return programmeService.list();
    }

    @GetMapping("/places")
    public List<PlaceResponse> allPlaces() {
        return programmeService.allPlaces();
    }

    @GetMapping("/{id}/places")
    public List<PlaceResponse> places(@PathVariable Long id) {
        return programmeService.places(id);
    }
}
