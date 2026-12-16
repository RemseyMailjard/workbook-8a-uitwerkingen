# Module 3 – Extending the App

**Code:** the app from module 2, plus the three exercises from Section 3-1.

| File | Change |
|---|---|
| `controller/CandidateController.java` | New endpoints `GET /search/name/{name}` and `GET /search/email/{email}` |
| `service/CandidateService.java` | `searchByName`, `searchByEmail`; `createCandidate` sets `registeredAt` and `visible`; `@Value("${candidates.visible-by-default}")` |
| `model/Candidate.java` | New fields `LocalDateTime registeredAt` and `boolean visible`, with getters and setters |
| `src/main/resources/application.properties` | `candidates.visible-by-default=false` |

Sample data for this version: [`database/sample-data-module-3-4.sql`](../database/sample-data-module-3-4.sql).

---

## Exercise – Adding Functionality

### Step 1 – Plan it out
- **URL:** `/api/candidates/search/name/{name}`.
- **HTTP method:** `GET`, because we only read data.
- **Order:** the controller calls a service method, so you need both. Write the service method first, otherwise the controller won't compile.
- **Model and repository:** no change needed. `findAll()` already exists, and so does the `name` field.

### Step 4 – Testing it
| Request | Result |
|---|---|
| `GET /api/candidates/search/name/megan` | Megan Clark |
| `GET /api/candidates/search/name/MEG` | Megan Clark (part of the name, any casing) |
| `GET /api/candidates/search/name/nobody` | `[]` |

### Step 5 – Search by email (on your own)
- **URL:** `GET /api/candidates/search/email/{email}`.
- **Partial match:** the solution uses a partial match (`contains`) and ignores upper/lower case, so `/search/email/example.com` finds everyone with an example.com address.
- **Exact match:** if you want to look up one specific person, an exact match (`equalsIgnoreCase`) makes sense too.
- **Changes:** a new method in the controller and a new method in the service. The model and repository stay the same.

### Think about it

**How does Spring know which method to call?**

It matches on the HTTP method **and** the URL pattern:

| URL | Method |
|---|---|
| `GET /api/candidates` | `getAllCandidates` |
| `GET /api/candidates/{id}` | `getCandidateById` (one segment after `/candidates`) |
| `GET /api/candidates/search/name/{name}` | `searchByName` (three segments, the first two fixed) |
| `GET /api/candidates/search/email/{email}` | `searchByEmail` |

- Nothing here is ambiguous: the patterns have different numbers of segments.
- When two patterns could both match, Spring prefers fixed text (`search`) over a variable (`{id}`).
- `/{id}` together with `/{name}` **would** be ambiguous: both are one variable segment.

**What if a candidate's name is `null`?**
- `c.getName().toLowerCase()` throws a NullPointerException, and the endpoint returns 500.
- Prevent it with a null check: `c.getName() != null && ...`. The solution does this.

**Adding an endpoint without a new service method?**
- **The logic already exists:** for example `GET /api/candidates/search/field/{field}`, which calls the existing `getCandidatesByFieldOfStudy`.
- **Only the HTTP behaviour changes:** for example returning `201 Created` instead of `200` for POST, or adding a header.

---

## Exercise – Adding to the Data Model

- **Model:** `private LocalDateTime registeredAt;` plus a getter and setter.
- **Service:** `createCandidate` calls `candidate.setRegisteredAt(LocalDateTime.now());` before `save`.
- **Database:** `spring.jpa.hibernate.ddl-auto=update` makes Hibernate add the `registered_at` column automatically when the app starts.

**Step 3 – result:**
- A POST response now contains, for example, `"registeredAt": "2026-12-16T23:00:46.373564"`.
- Candidates that already existed have `registeredAt: null`.

---

## Exercise – Changing the Model and Working with Config Values

- **Model:** `private boolean visible;` plus `isVisible()` / `setVisible()`.
- **`application.properties`:** `candidates.visible-by-default=false`.
- **Service:** `@Value("${candidates.visible-by-default}") private boolean visibleByDefault;`, and `createCandidate` calls `candidate.setVisible(visibleByDefault);`.

**Step 4 – result:**
- With `false`, POST returns `"visible": false`.
- Change it to `true` and restart: POST returns `"visible": true`, without changing any Java code.

### Think about it

**`getAllCandidates` should only return visible candidates. Which layers change?**
- Only the **service**: `return candidateRepository.findAll().stream().filter(Candidate::isVisible).collect(Collectors.toList());`. This is the same pattern as `isPublished` for internships.
- The controller stays the same.
- Alternative: a repository method `List<Candidate> findByVisibleTrue();` (Spring Data generates the query from the method name).

**What happens to candidates created before the `visible` field existed?**
- A Java `boolean` (primitive type) defaults to `false`.
- Hibernate adds the column as `visible bit not null`, so MySQL fills existing rows with `0` (= `false`).
- So old candidates are **not** visible.
- If you had used a `Boolean` (wrapper type), they would be `null`.

**Other config values that would make sense:**
- `internships.auto-publish` (already exists)
- the allowed CORS origins (now hardcoded as `@CrossOrigin(origins = "*")`)
- a maximum number of results or a page size
- a minimum length for search terms
- a default location for new internships
- whether deleting a candidate is allowed at all
