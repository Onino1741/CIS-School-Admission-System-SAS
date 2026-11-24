package edu.sehs4701.sas.service;

import edu.sehs4701.sas.domain.Programme;
import edu.sehs4701.sas.domain.ProgrammePlace;
import edu.sehs4701.sas.repo.ProgrammePlaceRepository;
import edu.sehs4701.sas.repo.ProgrammeRepository;
import edu.sehs4701.sas.web.ApiException;
import edu.sehs4701.sas.web.PlaceResponse;
import edu.sehs4701.sas.web.ProgrammeResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProgrammeService {

    private final ProgrammeRepository programmeRepository;
    private final ProgrammePlaceRepository placeRepository;

    public ProgrammeService(ProgrammeRepository programmeRepository, ProgrammePlaceRepository placeRepository) {
        this.programmeRepository = programmeRepository;
        this.placeRepository = placeRepository;
    }

    @Transactional(readOnly = true)
    public List<ProgrammeResponse> list() {
        return programmeRepository.findAll().stream()
                .map(programme -> new ProgrammeResponse(
                        programme.getId(),
                        programme.getCode(),
                        programme.getName(),
                        programme.getDescription()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PlaceResponse> allPlaces() {
        return placeRepository.findAllWithProgramme().stream()
                .map(place -> new PlaceResponse(
                        place.getId(),
                        place.getProgramme().getId(),
                        place.getProgramme().getCode(),
                        place.getLevel().name(),
                        place.getCapacity(),
                        place.getDeadline().toString()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PlaceResponse> places(Long programmeId) {
        Programme programme = programmeRepository.findById(programmeId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "That programme does not exist."));
        List<ProgrammePlace> places = placeRepository.findByProgrammeIdOrderByLevelAsc(programmeId);
        return places.stream()
                .map(place -> new PlaceResponse(
                        place.getId(),
                        programme.getId(),
                        programme.getCode(),
                        place.getLevel().name(),
                        place.getCapacity(),
                        place.getDeadline().toString()))
                .toList();
    }
}
