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

Stack (lock this before coding):

- Java 17
- Spring Boot
- Spring Security
- Thymeleaf + Bootstrap
- MySQL 8
- Spring Mail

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

| Person | Owns | Does not need to code features |
| --- | --- | --- |
| Leader | Scope, GitHub, final PDF, zip, Blackboard | Review only |
| Backend | Auth, OTP, email, application status, seat limit | — |
| Pages | Member pages, admin pages, 5 school pages | — |
| Rules & data | Business rules, ERD, `schema.sql`, `seed.sql` | SQL only |
| UI & flow | Screen IDs, wireframes, workflow diagrams, page copy | — |
| Test & English | UAT cases, English edit, requirement traceability | — |

Two people write application features (Backend and Pages). Rules & data writes SQL and checks that the code follows each rule.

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

# 繁體中文

## 1. 我們在做什麼

用 Spring Boot 做一個網頁系統，資料放在 MySQL。會員註冊後以 6 位驗證碼確認電郵，然後查看學校資料、遞交入學申請、查詢結果。管理員在截止日期後決定每份申請。系統要寄出確認信和結果信。

五個必備功能：

1. CIS 會員註冊
2. 學校與設施介紹（最少 5 頁）
3. 入學申請
4. 入學結果網上查詢
5. 入學電郵確認

技術先鎖定，再開始寫功能：

- Java 17
- Spring Boot
- Spring Security
- Thymeleaf + Bootstrap
- MySQL 8
- Spring Mail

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

| 人 | 負責 | 要不要寫功能程式 |
| --- | --- | --- |
| 組長 | 範圍、GitHub、最終 PDF、zip、Blackboard 交卷 | 只負責審核 |
| 後端 | 登入、驗證碼、電郵、申請狀態、學位上限 | 要 |
| 頁面 | 會員頁、管理員頁、5 頁學校介紹 | 要 |
| 規則與資料 | Business Rules、ERD、`schema.sql`、`seed.sql` | 只寫 SQL |
| 介面與流程 | 畫面編號、wireframe、流程圖、頁面文案 | 不要 |
| 測試與英文 | UAT、英文校對、需求對照表 | 不要 |

功能程式由兩人寫（後端、頁面）。規則與資料負責 SQL，並核對程式有沒有做到每一條規則。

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
