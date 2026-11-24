# SEHS4701 Group Project: CIS School Admission System (SAS)

Course: SEHS4701 Advanced Information Systems Development, 2026-27 Semester One  
Client scenario: Christian International School (CIS), Hong Kong  
Deadline: 29 November 2026, 23:59. Late work is not accepted.

SAS lets visitors read school information, register with e-mail verification, apply for a programme level, and check the result online. The administrator decides applications after the deadline, releases the results and reallocates seats. The system sends acknowledgement, result, reminder and status-change e-mails.

The functional specification (PDF, at most 30 pages) describes the same system: requirements, business rules BR-01 to BR-20, UI design (screens P01-P18, E01-E06, S01-S05), database design, workflow and test cases.

---

## 1. Technology

| Part | Technology |
| --- | --- |
| Back end | Java 21, Spring Boot 3.4.5 (Spring Web, Spring Data JPA, Validation, Spring Mail), Maven |
| Database | MySQL 8, database name `cis_sas` |
| Front end | Static HTML, CSS and JavaScript in `sas/src/main/resources/static`. Pages call the REST API with `fetch()`. No Thymeleaf is used. |
| Security | Session login (`HttpSession`), BCrypt password hash, role check for `ADMIN` |
| Tests | JUnit 5 and MockMvc (`mvn test`), PowerShell smoke test `sas/scripts/e2e-smoke.ps1` |

---

## 2. Repository layout

```text
.
|-- README.md
|-- schema.sql                   Database schema (same content as sas/db/schema.sql)
|-- seed.sql                     Programmes and S1-S6 seats and deadlines
`-- sas/
    |-- pom.xml
    |-- db/schema.sql, seed.sql
    |-- scripts/e2e-smoke.ps1    API smoke test of the full journey
    `-- src/
        |-- main/java/edu/sehs4701/sas/
        |   |-- config/          DataSeeder (programmes, administrator)
        |   |-- domain/          JPA entities and enums
        |   |-- repo/            Spring Data repositories
        |   |-- service/         Business rules, MailService, OfferMaintenanceJob
        |   `-- web/             REST controllers and DTOs
        |-- main/resources/
        |   |-- application.yml
        |   |-- application-local.yml.example
        |   `-- static/          Front end (HTML, css/, js/, img/)
        `-- test/java/...        BusinessRuleTests
```

---

## 3. Run the system

1. Install JDK 21 or newer, Maven (or use Eclipse / the Maven wrapper of your IDE) and MySQL 8.
2. Create the database. Run `schema.sql`, then `seed.sql` in MySQL Workbench or the `mysql` client. Only the tables are required; the application also creates the programmes and the administrator when it starts.
3. Copy `sas/src/main/resources/application-local.yml.example` to `application-local.yml` in the same folder. Put your MySQL password in it. This file is ignored by Git and must never be committed.
4. Start the application:
   - Eclipse: File, Import, Maven, Existing Maven Projects, choose the `sas` folder. Right-click `SasApplication.java`, Run As, Spring Boot App (or Java Application).
   - Command line: `cd sas` then `mvn spring-boot:run`.
5. Open http://localhost:8080

Accounts:

| Role | Login | Password |
| --- | --- | --- |
| Administrator (created by `DataSeeder`) | `admin@cis.edu.hk` | `Admin#12345` |
| Member | Register on the Register page | your own (8 characters or more) |

E-mail: no mail server is required. Every e-mail is stored in the table `email_log`, and its text (including the 6-digit code) is printed in the application console. To send real mail, set `spring.mail.*` in `application-local.yml`.

---

## 4. How to demonstrate the main flow

1. Open School Info (P02-P06): background with Google map and teachers, facilities, programmes, course description, seats and deadlines.
2. Register, read the 6-digit code from the console or from `verification_codes`, verify, log in.
3. Apply for a programme level (for example DSE S1) before its deadline. An acknowledgement e-mail is logged.
4. Log in as the administrator. Open Seats, Deadlines and Reallocation and set the deadline of that level to a past date (so the "decide after deadline" rule can be shown today).
5. In Application Review choose Success, Fail or Wait, Save draft, then Release.
6. Log in as the member, Accept or Reject the offer (7-day reply period).
7. After a Reject, the administrator reallocates one Wait application to Success.

Seed data: DSE S1 has 2 seats, other DSE levels 30, IB levels 20. DSE S2 has a deadline that has already passed, to show Application Closed (E05).

---

## 5. Group assumptions

| # | Assumption |
| --- | --- |
| A1 | After a Success offer the member has 7 days to accept or reject. One reminder e-mail is sent the day before. With no reply `offer_status` becomes `EXPIRED` and the seat is released. |
| A2 | One member can hold only one application for the same programme level. Different levels or programmes are separate applications. |
| A3 | The administrator account is created by `DataSeeder`. It cannot be registered on the public page. |

Business rules: see chapter 3 of the specification. Rules about seats, deadlines and e-mails are enforced in the service layer, not only on the screen.

---

## 6. Tests

```text
cd sas
mvn test
```

`BusinessRuleTests` covers duplicate e-mail, wrong and expired code, wrong password, no edit endpoint, acknowledgement e-mail, ownership of applications, offer reminder and expiry. Each test is rolled back, so the database keeps no test data.

`sas/scripts/e2e-smoke.ps1` runs the whole member and administrator journey against a running server (set the environment variable `SAS_LOG` to the console log file so the script can read the 6-digit codes).

The full test case list (32 cases with traceability to BR-01 to BR-20) is chapter 7 of the specification.

---

## 7. Team workflow

`main` is always runnable. Create a branch for each task (for example `feature/admin-decision` or `docs/uat`), open a Pull Request into `main`, and ask one person to review before merging. Commit messages use a prefix: `feat:`, `fix:`, `docs:`, `db:`, `test:`.

Marking (100): Problem Analysis 20, Design and Implementation 60 (Business Rules 10, UI and Database 10, System / Work Flow 15, Programming 15, Test Specification 10), Specification Writing and Presentation 20. A is 80 or above, A+ is 90 or above.

Submission on Blackboard: the specification as PDF, the source code and database scripts as one zip, and every member's peer evaluation form.

---

# 繁體中文簡介

CIS 入學系統（SAS）：Spring Boot 後端 + MySQL，前端是 `sas/src/main/resources/static` 內的靜態 HTML / CSS / JavaScript，透過 REST API 取資料（不使用 Thymeleaf）。

快速開始：

1. 建立資料庫：執行 `schema.sql`、`seed.sql`。
2. 複製 `application-local.yml.example` 為 `application-local.yml`，填入自己的 MySQL 密碼（不會上傳到 GitHub）。
3. 在 Eclipse 以 Maven 專案匯入 `sas`，執行 `SasApplication`，或在 `sas` 資料夾執行 `mvn spring-boot:run`。
4. 瀏覽 http://localhost:8080 ，管理員帳號 `admin@cis.edu.hk` / `Admin#12345`。
5. 沒有郵件伺服器時，驗證碼會印在 Console，也會記錄在 `email_log` / `verification_codes`。

測試：`cd sas` 後執行 `mvn test`；完整 32 個測試案例在功能規格第 7 章。
