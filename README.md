# CIS School Admission System (SAS)

Web-based admission platform for **Christian International School (CIS), Hong Kong**. Prospective members register and verify their email, browse school information, apply for a programme (S1–S6), and check admission results online. Administrators review applications after the deadline; the system sends acknowledgement and result emails.

---

## Features

1. **Membership registration** — account signup with 6-digit email verification (OTP)
2. **School & facility pages** — multi-page school introduction content
3. **Admission application** — apply for a programme and year level (S1–S6)
4. **Result enquiry** — members check application / offer status online
5. **Email notifications** — acknowledgement and result messages (SMTP when configured; all messages are also stored in `email_log` and readable via the Demo Mailbox)

---

## Tech stack

| Layer | Technology |
| --- | --- |
| Runtime | Java 21 |
| Framework | Spring Boot 3.4.5 |
| API | Spring Web (REST) |
| Persistence | Spring Data JPA, MySQL 8 |
| Front end | Static HTML, CSS, JavaScript (`fetch` → REST API) |
| Email | Spring Mail |
| Build | Maven |
| Tests | JUnit (`mvn test`) |

The UI lives under `sas/src/main/resources/static`. Thymeleaf is not used.

---

## Repository layout

```text
.
|-- README.md
|-- schema.sql             # mirrors sas/db/schema.sql
|-- seed.sql               # programmes, S1–S6 seats and deadlines
`-- sas/                   # Spring Boot application
    |-- pom.xml
    |-- db/
    |   |-- schema.sql
    |   `-- seed.sql
    |-- scripts/
    |   `-- e2e-smoke.ps1  # end-to-end API smoke test
    `-- src/
        |-- main/java/edu/sehs4701/sas/
        |-- main/resources/
        |   |-- application.yml
        |   |-- application-local.yml.example
        |   `-- static/          # HTML, css/, js/, img/
        `-- test/java/           # business-rule unit tests
```

---

## Getting started

### Prerequisites

- JDK 21+
- Maven 3.9+
- MySQL 8

### Database

1. Create a MySQL database named `cis_sas`.
2. Run `schema.sql`, then `seed.sql`  
   (or create an empty database only — the app also seeds programmes and the administrator on startup).

### Configuration

Copy the local config template and set your MySQL password (this file is gitignored):

```powershell
copy sas\src\main\resources\application-local.yml.example sas\src\main\resources\application-local.yml
```

### Run

```powershell
cd sas
mvn spring-boot:run
```

Or import the `sas` folder as a Maven project in your IDE and run `SasApplication`.

Open **http://localhost:8080**

### Demo administrator

| Field | Value |
| --- | --- |
| Email | `admin@cis.edu.hk` |
| Password | `Admin#12345` |

Created by `DataSeeder` on startup (not via public registration).

### Email / Demo Mailbox

- The app tries SMTP first when `spring.mail.*` is configured (e.g. Gmail app password in `application-local.yml`).
- Every message is written to `email_log`. Use **Mailbox** (`mailbox.html`) to read OTP codes and admission emails when no mail server is available.
- Set `app.demo-mailbox: false` to hide the Mailbox page.

---

## Testing

```powershell
cd sas
mvn test
```

Optional API journey against a running server:

```powershell
sas\scripts\e2e-smoke.ps1
```

---

## Business rules (summary)

| # | Rule |
| --- | --- |
| 1 | After a **Success** offer, the member must accept or reject within **7 days**. A reminder is sent the day before expiry; no reply → `offer_status` becomes `EXPIRED` and the seat is released. |
| 2 | A member may have only **one active application** per programme and year level (S1–S6). After the deadline, the application cannot be edited. |
| 3 | The administrator account is created by `DataSeeder`, not by public registration. |
| 4 | With SMTP configured, emails are sent normally; every message is also stored in `email_log` and can be viewed in the Demo Mailbox. |
| 5 | School address, staff names, and photo icons are demo content; the map uses a Google Maps search for Christian International School. |

---

## License

Private repository. All rights reserved.
