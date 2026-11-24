package edu.sehs4701.sas.web;

import edu.sehs4701.sas.domain.Application;
import edu.sehs4701.sas.domain.ProgrammePlace;

import java.time.LocalDate;
import java.time.ZoneId;

public record ApplicationResponse(
        Long id,
        Long programmePlaceId,
        String programmeCode,
        String programmeName,
        String level,
        String status,
        boolean released,
        String offerStatus,
        String submittedAt,
        String offerReplyDeadline,
        String deadline,
        int capacity,
        boolean applicationClosed,
        String studentName,
        String studentEmail
) {
    private static final ZoneId ZONE = ZoneId.of("Asia/Hong_Kong");

    /**
     * owner = true: the caller may see the draft result (administrator, or the application being created).
     * owner = false: a member sees the result only after the administrator has released it.
     */
    public static ApplicationResponse from(Application application, boolean owner) {
        String status = null;
        String offerStatus = null;
        String replyDeadline = null;
        if (owner || application.isReleased()) {
            status = application.getStatus() == null ? null : application.getStatus().name();
            offerStatus = application.getOfferStatus().name();
            replyDeadline = application.getOfferReplyDeadline() == null ? null : application.getOfferReplyDeadline().toString();
        }
        ProgrammePlace place = application.getProgrammePlace();
        return new ApplicationResponse(
                application.getId(),
                place.getId(),
                place.getProgramme().getCode(),
                place.getProgramme().getName(),
                place.getLevel().name(),
                status,
                application.isReleased(),
                offerStatus,
                application.getSubmittedAt().toString(),
                replyDeadline,
                place.getDeadline().toString(),
                place.getCapacity(),
                LocalDate.now(ZONE).isAfter(place.getDeadline()),
                application.getStudent().getName(),
                application.getStudent().getEmail()
        );
    }
}
