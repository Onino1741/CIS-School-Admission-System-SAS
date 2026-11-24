# SEHS4701 Group Project — CIS School Admission System (SAS)

Course: SEHS4701 Advanced Information Systems Development, 2026–27 Semester One  
Client scenario: Christian International School (CIS), Hong Kong  
System: School Admission System (SAS)  
Deadline: 29 November 2026, 23:59 (Week 12). Late work is not accepted.

This repository is the single place for source code, database scripts, and the working draft of the functional specification. The group leader submits the final PDF and zip on Blackboard.

---

## 1. What we are building

A Spring Boot web application with a MySQL database. Members register, verify email with a 6-digit code, read school information, apply for a programme, and check the result. An administrator decides each application after the deadline. The system sends acknowledgement and result emails.

Required functions:

1. CIS Membership Registration
2. School and Facility Description (at least 5 pages)
3. School Admission Application
4. Online Enquiry for Admission Result
5. Admission Email Acknowledgement

Stack. Use the same tools as the SEHS4701 tutorials. The front end is static HTML, CSS and JavaScript under `sas/src/main/resources/static`. Pages call the Spring Boot REST API with `fetch()`. Thymeleaf is not used in this project. Pages use our own CSS file, as in the eShop tutorial.

- Java 21 (OpenJDK, Tutorial 4)
- Eclipse
- Maven
- Spring Boot 3.4.5
- Spring Web
- Static HTML / CSS / JavaScript (REST API)
- Spring Data JPA
- MySQL Driver
- MySQL 8
- Spring Mail, added the same way as the MySQL Driver, because the project must send email (SMTP when a mail server is configured; every email is also stored in `email_log` and can be read on the Demo Mailbox page)
- JUnit tests under `sas/src/test` (`mvn test`)

A newer JDK or MySQL already on a computer can stay. Set the Java release to 21, and write SQL that MySQL 8 accepts.

---

## 2. Repository layout

```text
.
|-- README.md
|-- schema.sql             # same content as sas/db/schema.sql
|-- seed.sql               # programmes and S1-S6 seats and deadlines
`-- sas/                   # Spring Boot project (open this folder in Eclipse / Maven)
    |-- pom.xml
    |-- db/
    |   |-- schema.sql
    |   `-- seed.sql
    |-- scripts/
    |   `-- e2e-smoke.ps1  # API smoke test of the full journey
    `-- src/
        |-- main/java/edu/sehs4701/sas/
        |-- main/resources/
        |   |-- application.yml
        |   |-- application-local.yml.example
        |   `-- static/    # HTML, css/, js/, img/
        `-- test/java/     # BusinessRuleTests
```

The marked specification is a PDF of at most 30 pages. Keep the working draft of the functional specification with the leader. Database scripts at the repo root match `sas/db/`.

---

## 3. Roles

| Person | Work | Owns |
| --- | --- | --- |
| Backend (1; the leader. Another person may join) | Code | Login, email OTP, acknowledgement and result emails, application status, seat limit |
| Frontend (1–2) | Code | Member pages, admin pages, and the 5 school pages, using the agreed screens |
| Background and rules (2) | Specification | Client background, requirement analysis, group assumptions, Business Rules table |
| UI (2) | Specification | Screen IDs, wireframes or mockups, English copy for the 5 school pages |
| Database and workflow (2) | Specification | ERD, data dictionary, `schema.sql`, `seed.sql`, four workflow diagrams |
| Test and edit (2) | Specification | UAT, traceability table, English edit, 30-page limit |
| Whole group (6) | Specification | Read the full functional specification again before it is submitted |

Backend uses the tutorial Spring Boot layers: controller, service, repository, and domain. Rules about application status, seats, and email are implemented in this part.

Frontend uses Spring Boot static pages (HTML, CSS and JavaScript) that call the REST API. The pages follow the business rules and the numbered screens.

Background and rules covers the five required functions and the full Business Rules table, including the assumptions in section 7. Every rule has an ID.

UI lists every screen and numbers it before the pages are built. Wireframes or mockups include success, failure, a wrong verification code, seats full, reject, and reassignment. This part also writes the English copy for the five school pages.

Database and workflow draws the ERD and data dictionary, and writes `schema.sql` and `seed.sql`. The seed data includes programmes and the S1–S6 seats and deadlines. The administrator account is created by the Spring Boot startup seeder (`DataSeeder`), not by public registration. The four workflows are registration, application submission, the administrator decision, and reassignment after a reject. Backend codes against these tables.

Test and edit writes the UAT. Each important rule has preconditions, steps, and an expected result, for both success and failure. This part edits the English, keeps the specification within 30 pages, and adds one traceability page linking each function, rule ID, screen ID, database table, and test ID.

One person may take more than one row. The programmers implement the tables in `db/` and the rules in the functional specification.

---

## 4. Branch rules

`main` is always runnable. Nobody commits directly to `main`.

Branch names:

- `feature/registration`
- `feature/school-pages`
- `feature/application`
- `feature/admin-decision`
- `feature/email`
- `docs/business-rules`
- `docs/wireframes`
- `docs/database`
- `docs/uat`
- `fix/seat-count`

Flow:

1. Update `main`.
2. Create a branch from `main`.
3. Commit on that branch.
4. Push the branch.
5. Open a Pull Request into `main`.
6. One other person reviews.
7. The leader merges.

Commit messages:

```text
feat: add email OTP on registration
fix: block Success when seats are full
docs: add S1-S6 seat rules
db: add application status table
test: add UAT for offer reject
```

---

## 5. Teammates: first time setup

Install Git. People who write code also install JDK 21 and MySQL 8, or use the database the leader provides. Accept the GitHub invite, then clone and create a branch:

```powershell
git clone https://github.com/Onino1741/sehs4701-sas.git
cd sehs4701-sas
git checkout main
git pull
git checkout -b docs/your-task
```

Replace `docs/your-task` with your branch name from section 4.


How to run the application (after clone):

1. Create MySQL database `cis_sas` and run `schema.sql`, then `seed.sql` (or only create the empty database; the app also seeds programmes and the administrator).
2. Copy `sas/src/main/resources/application-local.yml.example` to `application-local.yml` in the same folder. Put your MySQL password there. This file is ignored by Git.
3. In Eclipse: File → Import → Maven → Existing Maven Projects → select the `sas` folder. Run `SasApplication`.
   Or in a terminal: `cd sas` then `mvn spring-boot:run`.
4. Open http://localhost:8080
5. Administrator login (created by `DataSeeder`): `admin@cis.edu.hk` / `Admin#12345`
6. Email: the system tries SMTP first. On a computer without a mail server, open the **Mailbox** page (`mailbox.html`, link in the top menu and on the verification page) to read the 6-digit code and the acknowledgement / result emails. Every message is stored in `email_log`. To send real email, set `spring.mail.*` (for example a Gmail app password) in `application-local.yml`; set `app.demo-mailbox: false` to hide the Mailbox page.

Tests: `cd sas` then `mvn test` (8 JUnit tests). The functional specification lists 33 test cases (TC-01 to TC-33). Optional full journey: `sas/scripts/e2e-smoke.ps1` against a running server.

Daily habit:


```powershell
git checkout main
git pull
git checkout your-branch
git merge main
```

Do this before you start work, so your branch includes other people's merged work.

Save and upload:

```powershell
git status
git add path/to/your/files
git commit -m "docs: describe what changed"
git push -u origin your-branch
```

Then open GitHub → **Pull requests → New pull request**. Choose your branch into `main`. Write what you finished and which screens or rules it covers. Request the leader as reviewer.

If `git push` is rejected, that same branch on GitHub already has commits that are not on your computer. Stay on your branch and run:

```powershell
git pull
```

Fix the conflicted files, then:

```powershell
git add .
git commit -m "fix: merge the remote branch"
git push
```

---

## 6. Marking

Total: 100. The grade lines on the teacher's sheet are:

| From | Grade |
| --- | --- |
| 90 | A+ |
| 80 | A |
| 75 | A- |
| 70 | B+ |
| 65 | B |
| 61 | B- |
| 57 | C+ |
| 53 | C |
| 49 | C- |
| 45 | D+ |
| 40 | D |
| 0 | F |

Each row is marked Well Completed, Good, Fair, Poor, or Missing.

| Aspect | Criteria | Weight |
| --- | --- | --- |
| Problem Analysis | Project understanding | 5 |
| Problem Analysis | Requirement analysis | 5 |
| Problem Analysis | Reasonable assumptions | 5 |
| Problem Analysis | Organization background | 5 |
| Design and Implementation | Business Rules | 10 |
| Design and Implementation | UI and Database Designs | 10 |
| Design and Implementation | System / Work Flow | 15 |
| Design and Implementation | Programming Skills | 15 |
| Design and Implementation | Test Specification | 10 |
| Specification Writing and Presentation | Content organization | 5 |
| Specification Writing and Presentation | Clarity (tables, charts) | 5 |
| Specification Writing and Presentation | Use of English | 5 |
| Specification Writing and Presentation | Group Presentation | 5 |

The heavy rows are System / Work Flow (15), Programming Skills (15), Business Rules (10), UI and Database Designs (10), and Test Specification (10). A rule that is only written in the specification, and is missing from the program and the tests, loses marks in more than one row.

## 7. Group assumptions

The complete business-rule table (BR-01 to BR-20) is in Section 3 of the functional specification. It covers every requirement in the brief, and each rule has an ID. The five rows below are group assumptions. The brief does not fix these. Each one still needs a business-rule entry, working code, and a test case.

| # | Assumption |
| --- | --- |
| 1 | After a Success offer, the member has 7 days to accept or reject. One reminder email is sent the day before. With no reply, `offer_status` becomes `EXPIRED` and the seat is released. |
| 2 | One member can hold only one active application for the same programme and level (S1–S6). After that programme’s deadline, the member cannot change the application. |
| 3 | The administrator account is created by the Spring Boot startup seeder (`DataSeeder`). It cannot be registered from the public registration page. |
| 4 | Email is sent by SMTP when a mail server is configured. Every message (type, subject, text, delivery) is also saved in `email_log` and can be read on the Demo Mailbox page (`mailbox.html`), so the system works on a computer without a mail server. |
| 5 | The school address, teacher names and photo icons are illustrative. The location map is a Google Maps search for Christian International School. |

---

# 繁體中文

## 1. 我們在做什麼

用 Spring Boot 做一個網頁系統，資料放在 MySQL。會員註冊後以 6 位驗證碼確認電郵，然後查看學校資料、遞交入學申請、查詢結果。管理員在截止日期後決定每份申請。系統要寄出確認信和結果信。

五個必備功能：

1. CIS 會員註冊
2. 學校與設施介紹（最少 5 頁）
3. 入學申請
4. 入學結果網上查詢
5. 入學電郵確認

技術跟 SEHS4701 tutorial 同一套。前端是 `sas/src/main/resources/static` 內的靜態 HTML、CSS 和 JavaScript，用 `fetch()` 呼叫 Spring Boot REST API。本專案沒有使用 Thymeleaf。頁面用自己的 CSS 檔，跟 eShop tutorial 一樣。

- Java 21（OpenJDK，Tutorial 4）
- Eclipse
- Maven
- Spring Boot 3.4.5
- Spring Web
- 靜態 HTML / CSS / JavaScript（REST API）
- Spring Data JPA
- MySQL Driver
- MySQL 8
- Spring Mail：專案必須寄信，加入方式和 MySQL Driver 相同（有郵件伺服器時用 SMTP 寄出；每封信同時存入 `email_log`，可在 Demo Mailbox 頁面閱讀）
- JUnit 測試：`sas/src/test`（`mvn test`）

電腦裡已有較新版本的人不用重裝。Java 釋放版本設成 21，SQL 只寫 MySQL 8 看得懂的語法。

## 2. 資料夾

```text
.
|-- README.md
|-- schema.sql             # 與 sas/db/schema.sql 相同
|-- seed.sql               # 課程與 S1–S6 學位、截止日期
`-- sas/                   # Spring Boot 專案（用 Eclipse / Maven 開這個資料夾）
    |-- pom.xml
    |-- db/
    |-- scripts/e2e-smoke.ps1
    `-- src/
        |-- main/java/...
        |-- main/resources/static/   # HTML、css/、js/、img/
        `-- test/java/               # BusinessRuleTests
```

評分用的規格是一份最多 30 頁的 PDF。功能規格草稿由組長保管。根目錄的資料庫腳本與 `sas/db/` 一致。

## 3. 角色

| 人 | 工作 | 負責 |
| --- | --- | --- |
| Backend（1 人，組長負責；想一起做的可以加入） | 程式 | 登入、電郵驗證碼、確認信和結果信、申請狀態、學位上限 |
| Frontend（1–2 人） | 程式 | 照已定畫面做會員頁、管理員頁、5 頁學校介紹 |
| 背景與規則（2 人） | 規格 | 客戶背景、需求分析、組內假設、Business Rules 表 |
| UI（2 人） | 規格 | 畫面編號、wireframe／mockup、五頁學校介紹的英文文案 |
| 資料庫與流程（2 人） | 規格 | ERD、資料字典、`schema.sql`、`seed.sql`、四張流程圖 |
| 測試與統稿（2 人） | 規格 | UAT、對照表、英文校對、30 頁以內 |
| 全組（6 人） | 規格 | 交卷前再檢視整份 functional specification |

Backend 用課堂的 Spring Boot：controller、service、repository、domain。和申請狀態、學位、電郵有關的規則，由這裡做進系統。

Frontend 用課堂的 Spring Boot 靜態頁（HTML、CSS、JavaScript）呼叫 REST API。業務規則由規格組寫，頁面照著做。

背景與規則要寫五個必備功能，以及完整 Business Rules（包括第 7 節的組內假設）。每條規則要有編號。

UI 先列出全部畫面並編號，再畫 wireframe 或 mockup。要包括成功、失敗、驗證碼錯誤、學位已滿、拒絕和改派。五頁學校介紹的英文內容也由這裡寫。Frontend 按這些編號做網頁。

資料庫與流程負責 ERD、資料字典、`schema.sql` 和 `seed.sql`。seed 要有課程，以及 S1–S6 的學位和截止日期。管理員帳號由 Spring Boot 啟動時的 seeder（`DataSeeder`）建立，不能經公開註冊頁註冊。四張流程是：註冊、遞交申請、管理員審批、拒絕後改派。Backend 按這些資料表寫程式。

測試與統稿負責 UAT。每條重要規則都要有前置條件、操作步驟和預期結果，成功和失敗都要測。最後校對全份英文，把規格收在 30 頁以內，並做一頁對照：功能、規則編號、畫面編號、資料表、測試編號。

一個人可以負責多於一個分類。寫程式的人照 `db/` 裡的資料表和功能規格裡的規則實作。

## 4. 分支規則

`main` 必須隨時可以行。不要直接 commit 到 `main`。

分支名稱：

- `feature/registration`
- `feature/school-pages`
- `feature/application`
- `feature/admin-decision`
- `feature/email`
- `docs/business-rules`
- `docs/wireframes`
- `docs/database`
- `docs/uat`
- `fix/seat-count`

流程：

1. 先更新 `main`。
2. 從 `main` 開分支。
3. 在自己的分支 commit。
4. 推上 GitHub。
5. 開 Pull Request 合併入 `main`。
6. 另一個人 review。
7. 組長按 merge。

Commit 訊息例子：

```text
feat: add email OTP on registration
fix: block Success when seats are full
docs: add S1-S6 seat rules
db: add application status table
test: add UAT for offer reject
```

## 5. 組員：第一次使用

先安裝 Git。寫程式的人再安裝 JDK 21 和 MySQL 8，或使用組長提供的資料庫。接受 GitHub 邀請後，先 clone 再開分支：

```powershell
git clone https://github.com/Onino1741/sehs4701-sas.git
cd sehs4701-sas
git checkout main
git pull
git checkout -b docs/your-task
```

把 `docs/your-task` 換成第 4 節你的分支名稱。


如何啟動系統（clone 之後）：

1. 在 MySQL 建立資料庫 `cis_sas`，執行 `schema.sql`，再執行 `seed.sql`（也可以只建空庫；程式啟動時會建立課程和管理員）。
2. 複製 `sas/src/main/resources/application-local.yml.example` 為同資料夾的 `application-local.yml`，填入自己的 MySQL 密碼（此檔不會上傳到 GitHub）。
3. Eclipse：File → Import → Maven → Existing Maven Projects → 選 `sas` 資料夾，執行 `SasApplication`。
   或在終端機：`cd sas` 後執行 `mvn spring-boot:run`。
4. 開啟 http://localhost:8080
5. 管理員帳號（`DataSeeder` 建立）：`admin@cis.edu.hk` / `Admin#12345`
6. 電郵：系統先嘗試 SMTP。沒有郵件伺服器的電腦，請開啟 **Mailbox** 頁面（`mailbox.html`，頂部選單和驗證頁都有連結）閱讀 6 位驗證碼、申請確認信和結果信，所有郵件都記錄在 `email_log`。要寄出真實電郵，在 `application-local.yml` 設定 `spring.mail.*`（例如 Gmail 應用程式密碼）；設 `app.demo-mailbox: false` 可隱藏 Mailbox 頁面。

測試：`cd sas` 後執行 `mvn test`（8 個 JUnit 測試）。功能規格列出 33 個測試案例（TC-01 至 TC-33）。可選完整流程：對已啟動的伺服器執行 `sas/scripts/e2e-smoke.ps1`。

每天開工前：


```powershell
git checkout main
git pull
git checkout your-branch
git merge main
```

這樣你的分支會包含別人已經合併的內容。

儲存並上傳：

```powershell
git status
git add path/to/your/files
git commit -m "docs: describe what changed"
git push -u origin your-branch
```

之後到 GitHub → **Pull requests → New pull request**。Base 選 `main`，compare 選你的分支。寫明完成了什麼、對應哪個畫面或哪條規則，並請組長 review。

如果 `git push` 被拒絕，代表 GitHub 上你的這條分支已經有你電腦沒有的 commit。留在自己的分支，執行：

```powershell
git pull
```

打開有衝突的檔案，改完後：

```powershell
git add .
git commit -m "fix: merge the remote branch"
git push
```

## 6. 評分表

總分 100。老師表格上的等級線：

| 由 | 等級 |
| --- | --- |
| 90 | A+ |
| 80 | A |
| 75 | A- |
| 70 | B+ |
| 65 | B |
| 61 | B- |
| 57 | C+ |
| 53 | C |
| 49 | C- |
| 45 | D+ |
| 40 | D |
| 0 | F |

每一項分為 Well Completed、Good、Fair、Poor、Missing。

| 部分 | 項目 | 分數 |
| --- | --- | --- |
| Problem Analysis | Project understanding | 5 |
| Problem Analysis | Requirement analysis | 5 |
| Problem Analysis | Reasonable assumptions | 5 |
| Problem Analysis | Organization background | 5 |
| Design and Implementation | Business Rules | 10 |
| Design and Implementation | UI and Database Designs | 10 |
| Design and Implementation | System / Work Flow | 15 |
| Design and Implementation | Programming Skills | 15 |
| Design and Implementation | Test Specification | 10 |
| Specification Writing and Presentation | Content organization | 5 |
| Specification Writing and Presentation | Clarity（表、圖） | 5 |
| Specification Writing and Presentation | Use of English | 5 |
| Specification Writing and Presentation | Group Presentation | 5 |

分數最重的是 System / Work Flow（15）、Programming Skills（15）、Business Rules（10）、UI and Database Designs（10）、Test Specification（10）。一條規則如果只寫在規格裡，程式和測試都沒有，會在多於一個項目失分。

## 7. 組內假設

完整 Business Rules（BR-01 至 BR-20）在功能規格第 3 節，涵蓋題目全部要求，每條有編號。下面 5 條是題目沒有寫死、由本組決定的假設。每一條都要寫進規格、做成程式，並有測試。

| # | 假設 |
| --- | --- |
| 1 | Success 取錄後 7 日內必須接受或拒絕。到期前一天寄一封提醒。沒有回覆則 `offer_status` 變為 `EXPIRED`，學位釋出。 |
| 2 | 同一會員對同一課程、同一級別（S1–S6）只能有一份有效申請。截止日期後，會員不能再修改該申請。 |
| 3 | 管理員帳號由 Spring Boot 啟動時的 seeder（`DataSeeder`）建立，不能經公開註冊頁註冊。 |
| 4 | 有郵件伺服器時以 SMTP 寄信。每封信（類型、主旨、內容、寄送方式）同時存入 `email_log`，並可在 Demo Mailbox 頁面（`mailbox.html`）閱讀，所以沒有郵件伺服器的電腦也能完整示範。 |
| 5 | 學校地址、教師名稱和相片圖示是示範資料。地圖是以 Christian International School 做的 Google Maps 搜尋。 |

---

# 简体中文

## 1. 我们在做什么

用 Spring Boot 做一个网页系统，数据放在 MySQL。会员注册后以 6 位验证码确认电邮，然后查看学校资料、递交入学申请、查询结果。管理员在截止日期后决定每份申请。系统要寄出确认信和结果信。

五个必备功能：

1. CIS 会员注册
2. 学校与设施介绍（最少 5 页）
3. 入学申请
4. 入学结果网上查询
5. 入学电邮确认

技术跟 SEHS4701 tutorial 同一套。前端是 `sas/src/main/resources/static` 内的静态 HTML、CSS 和 JavaScript，用 `fetch()` 调用 Spring Boot REST API。本项目没有使用 Thymeleaf。页面用自己的 CSS 文件，跟 eShop tutorial 一样。

- Java 21（OpenJDK，Tutorial 4）
- Eclipse
- Maven
- Spring Boot 3.4.5
- Spring Web
- 静态 HTML / CSS / JavaScript（REST API）
- Spring Data JPA
- MySQL Driver
- MySQL 8
- Spring Mail：项目必须寄信，加入方式和 MySQL Driver 相同（有邮件服务器时用 SMTP 寄出；每封信同时存入 `email_log`，可在 Demo Mailbox 页面阅读）
- JUnit 测试：`sas/src/test`（`mvn test`）

电脑里已有较新版本的人不用重装。Java 发布版本设成 21，SQL 只写 MySQL 8 看得懂的语法。

## 2. 文件夹

```text
.
|-- README.md
|-- schema.sql             # 与 sas/db/schema.sql 相同
|-- seed.sql               # 课程与 S1–S6 学位、截止日期
`-- sas/                   # Spring Boot 项目（用 Eclipse / Maven 打开这个文件夹）
    |-- pom.xml
    |-- db/
    |-- scripts/e2e-smoke.ps1
    `-- src/
        |-- main/java/...
        |-- main/resources/static/   # HTML、css/、js/、img/
        `-- test/java/               # BusinessRuleTests
```

评分用的规格是一份最多 30 页的 PDF。功能规格草稿由组长保管。根目录的数据库脚本与 `sas/db/` 一致。

## 3. 角色

| 人 | 工作 | 负责 |
| --- | --- | --- |
| Backend（1 人，组长负责；想一起做的可以加入） | 程序 | 登录、电邮验证码、确认信和结果信、申请状态、学位上限 |
| Frontend（1–2 人） | 程序 | 按照已定画面做会员页、管理员页、5 页学校介绍 |
| 背景与规则（2 人） | 规格 | 客户背景、需求分析、组内假设、Business Rules 表 |
| UI（2 人） | 规格 | 画面编号、wireframe／mockup、五页学校介绍的英文文案 |
| 数据库与流程（2 人） | 规格 | ERD、数据字典、`schema.sql`、`seed.sql`、四张流程图 |
| 测试与统稿（2 人） | 规格 | UAT、对照表、英文校对、30 页以内 |
| 全组（6 人） | 规格 | 交卷前再检视整份 functional specification |

Backend 用课堂的 Spring Boot：controller、service、repository、domain。和申请状态、学位、电邮有关的规则，由这里做进系统。

Frontend 用课堂的 Spring Boot 静态页（HTML、CSS、JavaScript）调用 REST API。业务规则由规格组写，页面照着做。

背景与规则要写五个必备功能，以及完整 Business Rules（包括第 7 节的组内假设）。每条规则要有编号。

UI 先列出全部画面并编号，再画 wireframe 或 mockup。要包括成功、失败、验证码错误、学位已满、拒绝和改派。五页学校介绍的英文内容也由这里写。Frontend 按这些编号做网页。

数据库与流程负责 ERD、数据字典、`schema.sql` 和 `seed.sql`。seed 要有课程，以及 S1–S6 的学位和截止日期。管理员账号由 Spring Boot 启动时的 seeder（`DataSeeder`）建立，不能经公开注册页注册。四张流程是：注册、递交申请、管理员审批、拒绝后改派。Backend 按这些数据表写程序。

测试与统稿负责 UAT。每条重要规则都要有前置条件、操作步骤和预期结果，成功和失败都要测。最后校对全份英文，把规格收在 30 页以内，并做一页对照：功能、规则编号、画面编号、数据表、测试编号。

一个人可以负责多于一个分类。写程序的人照 `db/` 里的数据表和功能规格里的规则实现。

## 4. 分支规则

`main` 必须随时可以运行。不要直接 commit 到 `main`。

分支名称：

- `feature/registration`
- `feature/school-pages`
- `feature/application`
- `feature/admin-decision`
- `feature/email`
- `docs/business-rules`
- `docs/wireframes`
- `docs/database`
- `docs/uat`
- `fix/seat-count`

流程：

1. 先更新 `main`。
2. 从 `main` 开分支。
3. 在自己的分支 commit。
4. 推上 GitHub。
5. 开 Pull Request 合并入 `main`。
6. 另一个人 review。
7. 组长按 merge。

Commit 讯息例子：

```text
feat: add email OTP on registration
fix: block Success when seats are full
docs: add S1-S6 seat rules
db: add application status table
test: add UAT for offer reject
```

## 5. 组员：第一次使用

先安装 Git。写程序的人再安装 JDK 21 和 MySQL 8，或使用组长提供的数据库。接受 GitHub 邀请后，先 clone 再开分支：

```powershell
git clone https://github.com/Onino1741/sehs4701-sas.git
cd sehs4701-sas
git checkout main
git pull
git checkout -b docs/your-task
```

把 `docs/your-task` 换成第 4 节你的分支名称。


如何启动系统（clone 之后）：

1. 在 MySQL 建立数据库 `cis_sas`，执行 `schema.sql`，再执行 `seed.sql`（也可以只建空库；程序启动时会建立课程和管理员）。
2. 复制 `sas/src/main/resources/application-local.yml.example` 为同文件夹的 `application-local.yml`，填入自己的 MySQL 密码（此文件不会上传到 GitHub）。
3. Eclipse：File → Import → Maven → Existing Maven Projects → 选 `sas` 文件夹，执行 `SasApplication`。
   或在终端：`cd sas` 后执行 `mvn spring-boot:run`。
4. 打开 http://localhost:8080
5. 管理员账号（`DataSeeder` 建立）：`admin@cis.edu.hk` / `Admin#12345`
6. 电邮：系统先尝试 SMTP。没有邮件服务器的电脑，请打开 **Mailbox** 页面（`mailbox.html`，顶部菜单和验证页都有链接）阅读 6 位验证码、申请确认信和结果信，所有邮件都记录在 `email_log`。要寄出真实电邮，在 `application-local.yml` 设置 `spring.mail.*`（例如 Gmail 应用密码）；设 `app.demo-mailbox: false` 可隐藏 Mailbox 页面。

测试：`cd sas` 后执行 `mvn test`（8 个 JUnit 测试）。功能规格列出 33 个测试用例（TC-01 至 TC-33）。可选完整流程：对已启动的服务器执行 `sas/scripts/e2e-smoke.ps1`。

每天开工前：


```powershell
git checkout main
git pull
git checkout your-branch
git merge main
```

这样你的分支会包含别人已经合并的内容。

保存并上传：

```powershell
git status
git add path/to/your/files
git commit -m "docs: describe what changed"
git push -u origin your-branch
```

之后到 GitHub → **Pull requests → New pull request**。Base 选 `main`，compare 选你的分支。写明完成了什么、对应哪个画面或哪条规则，并请组长 review。

如果 `git push` 被拒绝，代表 GitHub 上你的这条分支已经有你电脑没有的 commit。留在自己的分支，执行：

```powershell
git pull
```

打开有冲突的文件，改完后：

```powershell
git add .
git commit -m "fix: merge the remote branch"
git push
```

## 6. 评分表

总分 100。老师表格上的等级线：

| 由 | 等级 |
| --- | --- |
| 90 | A+ |
| 80 | A |
| 75 | A- |
| 70 | B+ |
| 65 | B |
| 61 | B- |
| 57 | C+ |
| 53 | C |
| 49 | C- |
| 45 | D+ |
| 40 | D |
| 0 | F |

每一项分为 Well Completed、Good、Fair、Poor、Missing。

| 部分 | 项目 | 分数 |
| --- | --- | --- |
| Problem Analysis | Project understanding | 5 |
| Problem Analysis | Requirement analysis | 5 |
| Problem Analysis | Reasonable assumptions | 5 |
| Problem Analysis | Organization background | 5 |
| Design and Implementation | Business Rules | 10 |
| Design and Implementation | UI and Database Designs | 10 |
| Design and Implementation | System / Work Flow | 15 |
| Design and Implementation | Programming Skills | 15 |
| Design and Implementation | Test Specification | 10 |
| Specification Writing and Presentation | Content organization | 5 |
| Specification Writing and Presentation | Clarity（表、图） | 5 |
| Specification Writing and Presentation | Use of English | 5 |
| Specification Writing and Presentation | Group Presentation | 5 |

分数最重的是 System / Work Flow（15）、Programming Skills（15）、Business Rules（10）、UI and Database Designs（10）、Test Specification（10）。一条规则如果只写在规格里，程序和测试都没有，会在多于一个项目失分。

## 7. 组内假设

完整 Business Rules（BR-01 至 BR-20）在功能规格第 3 节，涵盖题目全部要求，每条有编号。下面 5 条是题目没有写死、由本组决定的假设。每一条都要写进规格、做成程序，并有测试。

| # | 假设 |
| --- | --- |
| 1 | Success 录取后 7 日内必须接受或拒绝。到期前一天寄一封提醒。没有回复则 `offer_status` 变为 `EXPIRED`，学位释出。 |
| 2 | 同一会员对同一课程、同一级别（S1–S6）只能有一份有效申请。截止日期后，会员不能再修改该申请。 |
| 3 | 管理员账号由 Spring Boot 启动时的 seeder（`DataSeeder`）建立，不能经公开注册页注册。 |
| 4 | 有邮件服务器时以 SMTP 寄信。每封信（类型、主题、内容、寄送方式）同时存入 `email_log`，并可在 Demo Mailbox 页面（`mailbox.html`）阅读，所以没有邮件服务器的电脑也能完整演示。 |
| 5 | 学校地址、教师名称和相片图标是示范数据。地图是以 Christian International School 做的 Google Maps 搜索。 |
