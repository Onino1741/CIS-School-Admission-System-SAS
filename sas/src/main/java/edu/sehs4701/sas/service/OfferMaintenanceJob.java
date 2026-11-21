package edu.sehs4701.sas.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OfferMaintenanceJob {

    private static final Logger log = LoggerFactory.getLogger(OfferMaintenanceJob.class);
    private final ApplicationService applicationService;

    public OfferMaintenanceJob(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @Scheduled(cron = "0 15 8 * * *", zone = "Asia/Hong_Kong")
    public void run() {
        int changes = applicationService.sendRemindersAndExpireOffers();
        log.info("Offer reminder and expiry job updated {} application(s).", changes);
    }
}
