# JobVerify

JobVerify is a Java Swing desktop application for a simplified applicant and HR workflow
(PBCST304 Object Oriented Programming project).

## Implemented workflow (end to end)

Applicant registers -> logs in -> completes profile -> browses/searches jobs ->
views job details -> applies (duplicate applications blocked) ->
submits credentials -> HR sees application in inbox -> HR views applicant details ->
HR reviews each verification item (PENDING / VERIFIED / FLAGGED / REJECTED + remarks) ->
HR approves/rejects application with remark -> Applicant sees resulting status.

## Features

- Applicant + HR registration, login, logout, role-based navigation (no hardcoded login)
- Applicant: view/edit profile, browse/search jobs, job details, apply, duplicate prevention,
  my applications, credential submission, verification/application status view
- HR: company profile edit, create/edit/close/delete jobs, my postings, applications inbox,
  applicant detail view, verification review with 4 statuses + remarks, approve/reject
- JDBC persistence with MySQL 8.x, centralized `DatabaseConnection` singleton,
  `PreparedStatement` + try-with-resources in all DAOs
- Architecture: Swing UI -> Controller/Service -> DAO -> JDBC -> MySQL
- OOP: encapsulation, abstraction (`User`), inheritance (`Applicant`/`HR extends User`),
  polymorphism, method overloading, method overriding, interfaces (`Verifiable`),
  constructors, access modifiers, packages, custom exceptions, static/final, singletons

## Tech stack

- Java 17+, Swing, JDBC + **MySQL 8.0 CE**, Maven (only dependency: `mysql-connector-j` 8.0.33)

### MySQL 8.0 CE compatibility notes

- Connector/J is pinned to `8.0.33` (`${mysql.connector.version}` in `pom.xml`) for 8.0 CE.
- JDBC URL uses `connectionTimeZone=UTC`; the old `serverTimezone` option was removed
  in Connector/J 8.0.23+ and is no longer used.
- `allowPublicKeyRetrieval=true` is required because MySQL 8.0 defaults to the
  `caching_sha2_password` authentication plugin.
- Upserts use the row-alias form (`... AS new ON DUPLICATE KEY UPDATE col = new.col`),
  which is valid on 8.0.19+ and 8.4. The older `VALUES(col)` form is deprecated in
  8.0.20+ and removed in 8.4.
- Host is given as `127.0.0.1` rather than `localhost` to avoid Windows resolving
  `localhost` to IPv6 `::1` when MySQL listens on IPv4 only.
- `CHECK` constraints are enforced from MySQL 8.0.16 onwards; the schema uses them.

## Database setup (required for full run)

1. Start MySQL 8.0 CE. If the `MySQL84` Windows service is present but stopped, an
   Administrator shell is needed to start it: `net start MySQL84`.
2. The app auto-creates `jobverify_db` + tables on launch via
   `DatabaseConnection.initializeDatabase()` (reads `database/schema.sql`).
   Or import manually:
   `"C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root -p < database/schema.sql`
3. Default credentials in code: user `root`, password `root`. Override without editing code:
   env vars `JOBVERIFY_DB_URL`, `JOBVERIFY_DB_USERNAME`, `JOBVERIFY_DB_PASSWORD`
   (or `-Djobverify.db.url=...` system properties). If the MySQL 8.0 `root` password is
   different, set `JOBVERIFY_DB_PASSWORD` rather than editing `DatabaseConnection.java`.
4. Demo seed rows: `hr@jobverify.com / admin123` (HR), `applicant@jobverify.com / pass123` (Applicant).

## Compile and run

```bash
cd JobVerify
mvn clean compile
mvn exec:java
# offline logic self-test (no MySQL needed) - run from cmd.exe:
# mvn compile org.codehaus.mojo:exec-maven-plugin:3.1.0:java -Dexec.mainClass=com.jobverify.main.SelfTest
# or: java -cp target/classes com.jobverify.main.SelfTest
```

## Project structure

- `src/main/java/com/jobverify/model` - domain objects (User, Applicant, HR, Job, Application, Verification, Verifiable)
- `src/main/java/com/jobverify/dao` - JDBC data access (User/Applicant/HR/Job/Application/Verification DAO)
- `src/main/java/com/jobverify/service` - business rules (Auth, Applicant, Hr, Job, Application, Verification)
- `src/main/java/com/jobverify/controller` - MainController orchestration (UI entry point)
- `src/main/java/com/jobverify/ui` - Swing screens (Login, Registration, Applicant + HR dashboards)
- `src/main/java/com/jobverify/util` - DatabaseConnection (singleton), SessionManager (singleton), ValidationUtil
- `src/main/java/com/jobverify/exception` - Validation/Authentication/DuplicateUser/DuplicateApplication/Database/InvalidOperation
- `src/main/java/com/jobverify/main` - JobVerifyApp entry point + SelfTest offline checks
- `database/schema.sql` - MySQL schema with PKs, FKs, UNIQUE(job, applicant), CHECK constraints

