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

Stack. Use the same tools as the SEHS4701 tutorials. Thymeleaf is a Spring Boot library added at https://start.spring.io/. It is not a separate program. Pages use our own CSS file, as in the eShop tutorial.

- Java 21 (OpenJDK, Tutorial 4)
- Eclipse
- Maven
- Spring Boot
- Spring Web
- Thymeleaf (Tutorial 7b)
- Spring Data JPA
- MySQL Driver
- MySQL 8
- Spring Mail, added the same way as the MySQL Driver, because the project must send email

A newer JDK or MySQL already on a computer can stay. Set the Java release to 21, and write SQL that MySQL 8 accepts.

---

## 2. Repository layout

```text
sas/
├── README.md
├── docs/                  # spec drafts, wireframes, diagrams (not the final 30-page PDF)
│   ├── business-rules/
│   ├── ui/
│   ├── database/
│   ├── workflow/
│   └── uat/
├── src/                   # Spring Boot project
└── db/
    ├── schema.sql
    └── seed.sql
```

The marked specification is a PDF of at most 30 pages. Keep drafts in `docs/`. The leader assembles the final PDF outside the page-count drafts.

---

## 3. Roles

| Person | Work | Owns |
| --- | --- | --- |
| Leader | Code | Login, email OTP, acknowledgement emails, application status, seat limit |
| Pages | Code | Member pages, admin pages, 5 school pages |
| Background and rules | Specification | Client background, assumptions, business rules |
| Interface | Specification | Screen IDs, wireframes, English copy for the 5 school pages |
| Database and workflow | Specification | ERD, data dictionary, `schema.sql`, `seed.sql`, workflow diagrams |
| Test and edit | Specification | UAT cases, traceability table, English edit, 30-page limit |

Two people write the application: Leader and Pages. The other four write the functional specification. The programmers implement the files in `docs/` and `db/`.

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

Install Git and JDK 17. Install MySQL 8 locally, or use the database the leader provides. Accept the GitHub invite, then:

```powershell
git clone https://github.com/Onino1741/sehs4701-sas.git
cd sehs4701-sas
git checkout main
git pull
git checkout -b docs/your-task
```

Replace `docs/your-task` with your branch name from section 4.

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

If `git push` is rejected, someone else changed `main`. Run:

```powershell
git checkout main
git pull
git checkout your-branch
git merge main
```

Fix the conflicted files, then:

```powershell
git add .
git commit -m "fix: merge main into your-branch"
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
| 49 | C |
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

## 7. Rules this group will implement

All six are in scope. Three come from the brief. Three are group assumptions, included so the assumptions mark is earned. Each rule needs a business-rule entry, working code, and a test case.

| # | Rule | Source |
| --- | --- | --- |
| 1 | After an offer, the member has 7 days to accept or reject. One reminder email is sent before that deadline. No reply counts as a reject. | Group assumption. The brief uses a reminder email as its example. |
| 2 | One member can hold only one active application for the same programme. | Group assumption |
| 3 | Before the programme deadline, the administrator cannot set a result. After the deadline, the member cannot change the application. | Brief: the administrator determines each application after the deadline. |
| 4 | The number of Success results cannot exceed the seats at that programme level. The system refuses another Success when the level is full. | Brief |
| 5 | When a member rejects an offer, that seat becomes free. The administrator may change one Wait application to Success, and the system emails that member. | Brief |
| 6 | The administrator account is created in `seed.sql`. It cannot be registered from the public registration page. | Group assumption |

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

技術跟 SEHS4701 tutorial 同一套。Thymeleaf 是在 https://start.spring.io/ 勾選的 Spring Boot 函式庫，不是另外一套軟體。頁面用自己的 CSS 檔，跟 eShop tutorial 一樣。

- Java 21（OpenJDK，Tutorial 4）
- Eclipse
- Maven
- Spring Boot
- Spring Web
- Thymeleaf（Tutorial 7b）
- Spring Data JPA
- MySQL Driver
- MySQL 8
- Spring Mail：專案必須寄信，加入方式和 MySQL Driver 相同

電腦裡已有較新版本的人不用重裝。Java 釋放版本設成 21，SQL 只寫 MySQL 8 看得懂的語法。

## 2. 資料夾

```text
sas/
├── README.md
├── docs/                  # 規格草稿、線框、流程圖（不是最終 30 頁 PDF）
│   ├── business-rules/
│   ├── ui/
│   ├── database/
│   ├── workflow/
│   └── uat/
├── src/                   # Spring Boot 專案
└── db/
    ├── schema.sql
    └── seed.sql
```

評分用的規格是一份最多 30 頁的 PDF。草稿放 `docs/`。組長最後才合併成交卷 PDF。

## 3. 角色

| 人 | 工作 | 負責 |
| --- | --- | --- |
| 組長 | 程式 | 登入、電郵驗證碼、確認與結果電郵、申請狀態、學位上限 |
| 頁面 | 程式 | 會員頁、管理員頁、5 頁學校介紹 |
| 背景與規則 | 規格 | 客戶背景、假設、Business Rules |
| 介面 | 規格 | 畫面編號、wireframe、五頁學校介紹的英文文案 |
| 資料庫與流程 | 規格 | ERD、資料字典、`schema.sql`、`seed.sql`、流程圖 |
| 測試與統稿 | 規格 | UAT、需求對照表、英文校對、控制在 30 頁以內 |

程式由兩人寫：組長和頁面。其餘四人寫 functional specification。兩位寫程式的人照 `docs/` 和 `db/` 裡的規格實作。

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

安裝 Git 和 JDK 17。本機安裝 MySQL 8，或使用組長提供的資料庫。先接受 GitHub 邀請，然後：

```powershell
git clone https://github.com/Onino1741/sehs4701-sas.git
cd sehs4701-sas
git checkout main
git pull
git checkout -b docs/your-task
```

把 `docs/your-task` 換成第 4 節你的分支名稱。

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

如果 `git push` 被拒絕，代表 `main` 已有新內容。執行：

```powershell
git checkout main
git pull
git checkout your-branch
git merge main
```

打開有衝突的檔案，改完後：

```powershell
git add .
git commit -m "fix: merge main into your-branch"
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
| 49 | C |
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

## 7. 本組要做的六條規則

六條都在範圍內。三條來自題目，三條是組內假設，用來取得 Reasonable assumptions 的分數。每一條都要有業務規則、可運行的程式，以及一條測試。

| # | 規則 | 來源 |
| --- | --- | --- |
| 1 | 取錄後 7 日內必須接受或拒絕。到期前寄一封提醒。沒有回覆當作拒絕。 | 組內假設。題目用提醒信作為可以加的例子。 |
| 2 | 同一會員對同一課程只能有一份有效申請。 | 組內假設 |
| 3 | 課程截止日期前，管理員不能填結果。截止日期後，會員不能再改申請。 | 題目：管理員在截止日期後才決定每份申請。 |
| 4 | Success 人數不可以超過該課程級別的學位。學位已滿時，系統拒絕再填 Success。 | 題目 |
| 5 | 會員拒絕取錄後，該學位空出。管理員可以把一份 Wait 改成 Success，系統寄信給該會員。 | 題目 |
| 6 | 管理員帳號寫在 `seed.sql`。不可以用公開註冊頁自己註冊。 | 組內假設 |
