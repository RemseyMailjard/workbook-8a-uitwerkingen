# Module 4 – Testing the Layers of a Spring Boot App

**Code:** the app from module 3, unchanged, plus tests for all three layers:

| Test class | Workbook section | Number of tests | Type |
|---|---|---|---|
| `controller/CandidateControllerTest` | 4-1 Testing the Controllers | 9 | `@WebMvcTest` + `MockMvc` + `@MockitoBean` service |
| `service/CandidateServiceTest` | 4-2 Testing the Service Layer | 15 | `@ExtendWith(MockitoExtension.class)` + `@Mock` repository + `@InjectMocks` |
| `repository/CandidateRepositoryTest` | 4-3 Testing the Data Layer | 7 | `@DataJpaTest` + `TestEntityManager` + in-memory H2 |

Run them: right-click a test class → **Run**, or `./mvnw test -pl module-4-testing-the-layers` from the root folder.

---

## 4-1 Controller tests

### Step 1 – Studying the existing tests (`InternshipControllerTest`)

1. **`@WebMvcTest(InternshipController.class)`** loads only the web layer, and only that one controller: no services, no repositories, no database. This makes the test fast and isolated. If it fails, the problem is in the controller.
2. **`MockMvc`** simulates HTTP requests *inside* the test. No real server starts and nothing goes over the network. Spring still handles the request exactly as it would a real one: URL mapping, JSON conversion, status codes.
3. **`@MockitoBean` instead of `@Autowired`:**
   - `@WebMvcTest` doesn't load the real service, so `@Autowired` would fail with "no bean found".
   - Even if it did load, the real service would need a repository and a database. Then you'd be testing three layers at once.
   - The mock is a fake service whose behaviour we control.
4. **`when(...).thenReturn(...)`** tells the mock: "if `getAllInternships()` is called, return this list". Without it, a mock returns an empty list or `null`, and there's nothing to check.
5. **`jsonPath`:**
   - `$` is the root of the response.
   - `$[0].title` is the `title` of the first item in the list.
   - `$.length()` is the number of items in the list.
6. **`verify(internshipService, times(1)).deleteInternship(id)`** checks that the controller called the service **exactly once**, with that ID. A delete returns no body, so this is the way to prove the controller actually delegated the work.

### Step 2 – Test plan
| Test | Expectation |
|---|---|
| GET all, with candidates | 200, 2 items, correct name/email/fieldOfStudy |
| GET all, no candidates | 200, `[]` |
| GET by ID | 200, correct candidate; service called with the right ID |
| POST | 200 (not 201, a known flaw), response with `id` 10 and the sent fields |
| PUT | 200, updated fields come back |
| DELETE | 204, service called once |
| GET with `?fieldOfStudy=` (module 2) | filter method called, `getAllCandidates` **not** called |
| GET `/search/name/{name}` and `/search/email/{email}` (module 3) | 200, matching candidates |

**JsonPath for the first candidate's email:** `$[0].email`.

### Think about it
- **Not touching the database is good:**
  - The tests are fast.
  - They don't need MySQL, so they also run on a build server.
  - They give the same result every time: no leftover data.
  - When one fails, you know the problem is in the controller.
- **Someone changes an endpoint's URL:** the **controller test** catches it (404). The service test never touches URLs.
- **A candidate that doesn't exist:**
  - `getCandidateById` throws a plain `RuntimeException`.
  - There's no `@ExceptionHandler` / `@ControllerAdvice` turning it into a 404.
  - The request fails with a 500, or in MockMvc the exception surfaces in the test as a `ServletException`. Neither is a clean status code you can assert on.
  - The proper fix is a custom `CandidateNotFoundException` with a handler that returns 404.

---

## 4-2 Service tests

### Step 1 – Studying the existing tests (`InternshipServiceTest`)

1. **`@ExtendWith(MockitoExtension.class)` instead of `@WebMvcTest`:** no Spring context starts at all, only Mockito. We call service methods directly and don't need HTTP, so this is the fastest kind of test.
2. **`@Mock` vs `@MockitoBean`:**
   - `@Mock` is plain Mockito: it creates a mock object.
   - `@MockitoBean` is Spring: it creates a mock **and** puts it in the Spring context in place of the real bean.
3. **`@InjectMocks`** creates a real `InternshipService` and injects the `@Mock` repository into it, through the constructor.
4. **`getAllInternships_shouldReturnOnlyPublished`** tests the business rule "only published internships are visible": 3 in, 2 out, and the unpublished one is filtered out.
5. **`ReflectionTestUtils.setField(...)`:**
   - In the real app, Spring fills `@Value` fields from `application.properties`.
   - Without Spring there's no one to do that, so `autoPublish` stays at its default (`false`).
   - `setField` sets the private field directly, so you can test both config values.
6. **No MockMvc or HTTP:** the service knows nothing about HTTP. Its input and output are Java objects, so we call the methods directly.

### Step 3 – Test plan
| Method | Tests |
|---|---|
| `getAllCandidates` | 3 candidates → 3 back; none → empty list |
| `getCandidateById` | found → candidate; not found → `RuntimeException` with message (`assertThrows`) |
| `createCandidate` | `registeredAt` is not `null` (also with `verify(...save(argThat(...)))`); `visibleByDefault` true → visible; false → not visible, even if the input said `visible = true` |
| `updateCandidate` | fields copied and saved; ID not found → exception and `save` is **never** called |
| `deleteCandidate` | `deleteById` called once |
| `getCandidatesByFieldOfStudy` | 3 candidates, 2 "Computer Science" → exactly those 2; lowercase search works; `null` field of study doesn't crash |
| `searchByName`, `searchByEmail` | case-insensitive, partial match |

**About `when(save(...)).thenReturn(...)`:**
- If the mock returns a fixed object, you're testing your own test data, not the service.
- The solution uses `thenAnswer(inv -> inv.getArgument(0))`: the mock returns the **same object** the service passed to `save()`. That way you check what the service really set.

### Think about it
- **Controller tests mock the service, service tests mock the repository:**
  - Every layer is tested **in isolation**, and the layer below it is faked.
  - When a test fails, you know which layer the bug is in.
  - The tests stay fast.
- **Why `registeredAt` / `visible` are tested in the service:** that's business logic, and it lives in the service. In a controller test the service is a mock, so that logic wouldn't run at all.
- **`getCandidatesByFieldOfStudy` becomes case-sensitive:** `getCandidatesByFieldOfStudy_shouldBeCaseInsensitive` catches the regression.

---

## 4-3 Repository tests

### Step 1 – Studying the existing tests (`InternshipRepositoryTest`)

1. **`@DataJpaTest`** loads only the JPA layer: entities, repositories and an in-memory H2 database. No controllers or services.
   - `@WebMvcTest` = only the web layer.
   - `MockitoExtension` = no Spring at all.
   - Each test runs in a transaction that is rolled back afterwards.
2. **No mocks:** we want to know whether the real repository and the real mapping work with a real database. A mocked repository would prove nothing.
3. **`TestEntityManager`** lets you put data in the database *without* the repository. If you're testing `findById`, you don't want `save` to also be part of the test. Then a failure always points to the method you're testing.
4. **`persistAndFlush`:** `persist` hands the entity to JPA; `flush` forces the actual `INSERT` to the database right away, instead of at the end of the transaction. Only then is the data really in the database.
5. **Saving through the repository, checking through the entityManager:** you check the result in a different way from how you wrote it. Then the test doesn't "check itself".
6. **`Optional` after a delete:** `findById` returns `Optional.empty()` instead of `null` or an exception. `assertFalse(found.isPresent())` shows clearly that the record is gone.

### Step 2 – Test plan
| Test | Expectation |
|---|---|
| save | ID generated; name, email, fieldOfStudy correct in the database |
| save with every field | `registeredAt` and `visible` stored correctly too (with `flush` + `clear`, so the data really comes from the database and not from the cache) |
| findById | candidate found |
| findById(999) | `Optional.empty()` |
| findAll | 3 persisted → 3 back |
| update | persist → findById → change → save → read again through the entityManager → the change is stored |
| delete | after `deleteById` + `flush`, `findById` is empty |

### Think about it
- **Why the data layer is where we stop mocking:** the repository's job is talking to a database. You can only test that against a database: mapping, generated SQL, constraints. Mocking it would leave nothing to test.
- **A renamed field without an updated getter:**
  - The **data layer test** catches it first: the full-field test checks every column through its getters.
  - The **controller test** catches it if the JSON name changes (Jackson builds the JSON names from the getters).
  - Service tests with `thenAnswer` can catch it too.
- **An empty database for every test:**
  - Tests must be independent, so you can run them in any order and alone.
  - Shared data makes results depend on order: `findAll_shouldReturnAllCandidates` expects exactly 3, and would fail if another test had left data behind.
  - `@DataJpaTest` rolls every test back for this reason.
