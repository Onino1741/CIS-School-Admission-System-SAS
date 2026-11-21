package edu.sehs4701.sas.web;

public record PlaceResponse(Long id, Long programmeId, String programmeCode, String level, int capacity, String deadline) {
}
