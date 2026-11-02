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

## 5. Leader: create the GitHub repo (Windows)

Install Git from https://git-scm.com/download/win and sign in at https://github.com.

Create a **Private** repository named `sehs4701-sas`. Do not add a README on GitHub if this file is already on your computer. Private keeps the coursework off the public internet.

In PowerShell, from the folder that contains this README:

```powershell
git init
git add README.md
git commit -m "docs: add team workflow"
git branch -M main
git remote add origin https://github.com/Onino1741/sehs4701-sas.git
git push -u origin main
```

Then on GitHub: **Settings → Collaborators → Add people**. Invite all five teammates. Ask them to accept the email invite before they clone.

Suggested protection: **Settings → Branches → Add branch ruleset** for `main`, require a pull request before merging.

Add a `.gitignore` before the first Java commit. It should ignore `.idea/`, `*.iml`, `target/`, `.env`, and `application-local.yml`.

---

## 6. Teammates: first time setup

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

## 7. What stays out of Git

- Database passwords, Gmail app passwords, and `.env`
- `application-local.yml` with real SMTP secrets
- ZIP files of the whole project
- The final submission PDF if it is only a Blackboard upload (drafts in `docs/` are fine)
- Real HKID numbers. Use fake sample data such as `A123456(3)` only in seed data if the format is required, and say in the spec that values are fictitious

Share secrets in the group chat, not in a commit.

---

## 8. Issues

Use GitHub Issues as the task list. One issue per deliverable. Title format: `[role] short task`.

Labels: `rules`, `ui`, `db`, `backend`, `pages`, `test`, `docs`.

Each issue states: owner, due date, and the file that will be added. Close the issue in the pull request (`Fixes #12`).

---

## 9. Definition of done for a feature

A feature is done when all of these exist:

- The screen ID in `docs/ui` matches the page
- The business rule is implemented, including the failure case
- Email or status change is recorded
- A UAT case in `docs/uat` can be executed
- The pull request is merged to `main`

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

## 5. 組長：在 Windows 建立 GitHub repo

到 https://git-scm.com/download/win 安裝 Git，並登入 https://github.com。

建立一個 **Private**（私人）倉庫，名稱 `sehs4701-sas`。如果這份 README 已經在你電腦上，建立倉庫時不要勾選 GitHub 自動產生 README。私人倉庫可以避免功課被公開複製。

在放有這份 README 的資料夾開啟 PowerShell：

```powershell
git init
git add README.md
git commit -m "docs: add team workflow"
git branch -M main
git remote add origin https://github.com/Onino1741/sehs4701-sas.git
git push -u origin main
```

然後在 GitHub：**Settings → Collaborators → Add people**，邀請其餘五位組員。請他們先接受電郵邀請，再 clone。

建議再加上保護：**Settings → Branches → Add branch ruleset**，目標分支 `main`，要求先開 Pull Request 才能合併。

第一個 Java commit 之前加上 `.gitignore`，忽略 `.idea/`、`*.iml`、`target/`、`.env`、`application-local.yml`。

## 6. 組員：第一次使用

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

## 7. 不要放上 Git 的東西

- 資料庫密碼、Gmail 應用程式密碼、`.env`
- 含真實 SMTP 密碼的 `application-local.yml`
- 整個專案的 zip
- 只供 Blackboard 上傳的最終 PDF（`docs/` 裡的草稿可以放）
- 真實身份證號碼。規格若要示範格式，seed 資料用虛構號碼，並註明是虛構

密碼放在群組對話，不要放進 commit。

## 8. Issues（任務欄）

用 GitHub Issues 當任務清單。一件交付開一張 issue。標題格式：`[角色] 短任務`。

標籤：`rules`、`ui`、`db`、`backend`、`pages`、`test`、`docs`。

每張 issue 寫：負責人、完成日期、會新增哪個檔案。Pull Request 說明寫 `Fixes #12`，合併後 issue 會自動關閉。

## 9. 一個功能怎樣才算完成

以下全部都有，才算完成：

- `docs/ui` 的畫面編號和真正頁面一致
- 業務規則已做進系統，包括失敗情況
- 電郵或狀態改變有記錄
- `docs/uat` 有一條可以照著執行的測試
- Pull Request 已合併到 `main`
