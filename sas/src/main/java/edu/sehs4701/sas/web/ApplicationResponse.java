package edu.sehs4701.sas.web;

import edu.sehs4701.sas.domain.Application;

public record ApplicationResponse(
        Long id,
        Long programmePlaceId,
        String programmeCode,
        String level,
        String status,
        boolean released,
        String offerStatus,
        String submittedAt,
        String offerReplyDeadline
) {
    public static ApplicationResponse from(Application application, boolean owner) {
        String status = null;
        String offerStatus = null;
        String replyDeadline = null;
        if (owner || application.isReleased()) {
            status = application.getStatus() == null ? null : application.getStatus().name();
            offerStatus = application.getOfferStatus().name();
            replyDeadline = application.getOfferReplyDeadline() == null ? null : application.getOfferReplyDeadline().toString();
        }
        return new ApplicationResponse(
                application.getId(),
                application.getProgrammePlace().getId(),
                application.getProgrammePlace().getProgramme().getCode(),
                application.getProgrammePlace().getLevel().name(),
                status,
                application.isReleased(),
                offerStatus,
                application.getSubmittedAt().toString(),
                replyDeadline
        );
    }
}
