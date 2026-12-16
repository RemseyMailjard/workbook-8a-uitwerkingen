# Workbook 8a – Getting to Know Spring Boot: Uitwerkingen

Solutions for every exercise in *Workbook 8a – Getting to Know Spring Boot (v7.2)*, as one Maven multi-module project.

Each workbook module has its own Maven module. Each Maven module holds the **Internship Manager** app as it looks **at the end of that workbook module**, plus a `README.md` with the answers to the questions in that module. To see what changed between modules, compare two of them, for example `module-2-…` and `module-3-…`.

## Structure

```
workbook-8a-uitwerkingen/
├── pom.xml                          parent pom (Spring Boot 3.4.3, Java 17)
├── database/
│   ├── setup.sql                    creates the `internships` database
│   ├── sample-data-module-1-2.sql   sample rows for module 1 and 2
│   └── sample-data-module-3-4.sql   sample rows for module 3 and 4 (extra candidate columns)
├── module-1-a-spring-boot-app/      starting app + JSON exercises as tests + answers for exercises 1–12
├── module-2-changing-the-app/       + optional ?fieldOfStudy= filter on GET /api/candidates
├── module-3-extending-the-app/      + search endpoints, registeredAt, visible-by-default config
└── module-4-testing-the-layers/     + controller, service and repository tests for candidates
```

All modules use the package `com.pluralsight.demo.internship`, the same as the demo project in the workbook:

```
com.pluralsight.demo.internship
├── InternshipManagerApplication     main class
├── controller                       InternshipController, CandidateController
├── service                          InternshipService, CandidateService
├── repository                       InternshipRepository, CandidateRepository
└── model                            Internship, Candidate
```

## Where to find each exercise

| Workbook | Exercise | Location |
|---|---|---|
| 1-1 | Ex 1 DevTools, Ex 2 Reading JSON, Ex 3 Writing JSON, Ex 4 Calling an API | [module-1 README](module-1-a-spring-boot-app/README.md); Ex 2 and 3 also as tests in `module-1-…/src/test/java/…/exercises/json` |
| 1-2 | Ex 5 Spinning up the Backend, Ex 6 Calling your own API | [module-1 README](module-1-a-spring-boot-app/README.md), [`database/`](database) |
| 1-3 | Ex 7 Calling a Free API Pt. 2 | [module-1 README](module-1-a-spring-boot-app/README.md) |
| 1-4 | Draw the Architecture | [module-1 README](module-1-a-spring-boot-app/README.md) |
| 1-5 | Ex 8–12 Insomnia + bonus | [module-1 README](module-1-a-spring-boot-app/README.md) |
| 2-1 | Changing an Endpoint | [module-2](module-2-changing-the-app/README.md) |
| 3-1 | Adding Functionality, Adding to the Data Model, Config Values | [module-3](module-3-extending-the-app/README.md) |
| 4-1 | Adding Controller Tests | [module-4](module-4-testing-the-layers/README.md): `CandidateControllerTest` |
| 4-2 | Adding Service Tests | [module-4](module-4-testing-the-layers/README.md): `CandidateServiceTest` |
| 4-3 | Adding Data Layer Tests | [module-4](module-4-testing-the-layers/README.md): `CandidateRepositoryTest` |

## Building and testing

You don't need MySQL for the tests: every module has a `src/test/resources/application.properties` that uses an in-memory H2 database.

```bash
./mvnw verify                                   # build and test all modules (Windows: mvnw.cmd verify)
./mvnw test -pl module-4-testing-the-layers     # test a single module
```

In IntelliJ: open the root folder (`File → Open` → `workbook-8a-uitwerkingen`). IntelliJ recognises all modules. Right-click a test class and choose **Run**.

## Running the app (with MySQL)

1. Run `database/setup.sql` in MySQL Workbench.
2. Put your own MySQL username and password in `src/main/resources/application.properties` of the module you want to run.
3. Start it from IntelliJ (`InternshipManagerApplication` → Run), or from the command line:
   ```bash
   ./mvnw spring-boot:run -pl module-3-extending-the-app
   ```
4. After the first start, the tables exist. Run the matching `database/sample-data-…sql` script.
5. Open http://localhost:8080/api/candidates. Swagger UI is at http://localhost:8080/swagger-ui.html.

All modules use port 8080, so run one module at a time. Modules 3 and 4 add two columns to the `candidates` table. If you switch from module 1/2 to module 3/4, Hibernate adds those columns automatically (`ddl-auto=update`).

## Differences from the original demo project

- **Parent pom:** a parent pom with four modules instead of one standalone project.
- **Test configuration:** `src/test/resources/application.properties` with H2 in every module. This lets `contextLoads` run without MySQL.
- **Database scripts:** `setup.sql` is split into a setup script and sample-data scripts. In `demo-backend/setup.sql`, the first `INSERT` was uncommented while its values were not, which caused a syntax error.
