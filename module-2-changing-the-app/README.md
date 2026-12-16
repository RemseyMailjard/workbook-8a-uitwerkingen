# Module 2 – Changing the Spring Boot App

**Code:** the app from module 1, plus the exercise **Changing an Endpoint**.

| File | Change |
|---|---|
| `controller/CandidateController.java` | `getAllCandidates` takes an optional `@RequestParam(required = false) String fieldOfStudy`. If it's present, the controller calls the filter method; if not, it calls `getAllCandidates()`. |
| `service/CandidateService.java` | New method `getCandidatesByFieldOfStudy(String)`: `findAll()` → `stream()` → `filter(... equalsIgnoreCase ...)` → `collect(Collectors.toList())` |

## Step 3 – Testing it

| Request | Result |
|---|---|
| `GET /api/candidates` | all candidates, same as before |
| `GET /api/candidates?fieldOfStudy=Computer%20Science` | only Computer Science candidates. `computer science` in lowercase matches too. |
| `GET /api/candidates?fieldOfStudy=Biology` | `[]` (no matches) |

`%20` is a space encoded for a URL. In the browser you can also just type a space.

## Reflection

**Why did we need to change both the controller and the service?**
- The controller only handles HTTP: it reads the query parameter from the URL and decides which service method to call.
- The filtering itself is business logic, so it belongs in the service.
- That service method didn't exist yet.

**What if a candidate has `null` as their field of study?**
- The workbook code calls `c.getFieldOfStudy().equalsIgnoreCase(fieldOfStudy)`. Calling a method on `null` throws a **NullPointerException**, and the endpoint returns a 500 error.
- The solution checks for null first (`c.getFieldOfStudy() != null && ...`).
- Another option is to turn the call around: `fieldOfStudy.equalsIgnoreCase(c.getFieldOfStudy())`. `equalsIgnoreCase(null)` simply returns `false`.

**How would you add a second optional filter, for example by name?**
- Add another parameter: `@RequestParam(required = false) String name`.
- Combine the filters in the service.
- The URL has two query parameters, separated by `&`:

```
GET /api/candidates?fieldOfStudy=Computer%20Science&name=megan
```
