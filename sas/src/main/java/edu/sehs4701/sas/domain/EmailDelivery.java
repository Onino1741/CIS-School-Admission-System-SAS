package edu.sehs4701.sas.domain;

/** How an e-mail left the system. */
public enum EmailDelivery {
    /** Accepted by the configured SMTP server. */
    SMTP,
    /** No SMTP server answered; the message is kept in email_log and shown in the Demo Mailbox. */
    LOCAL
}
