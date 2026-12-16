# Module 1 – A Spring Boot App

**Code:** the Internship Manager exactly as provided (the starting point). The only additions are the JSON exercises, written as tests:

- `src/test/java/com/pluralsight/demo/internship/exercises/json/Exercise2ReadingJsonTest.java`: one test per question. The JsonPath in each test is the path to the answer.
- `src/test/java/com/pluralsight/demo/internship/exercises/json/Exercise3WritingJsonTest.java`: checks that the JSON files are valid and have the right types.
- `src/test/resources/exercises/json/`: the JSON files themselves.

**Not included:** exercises 1 and 5 are about your own browser and your own database. For those, this README describes what you should see.

---

## Section 1-1 – Requests and Responses

### Exercise 1 – DevTools Network Tab
1. Press F12 (Mac: Cmd + Option + I) and open the **Network** tab.
2. Choose **Fetch/XHR** and reload the page.
3. Click a request:
   - **Headers** tab: the *Request URL* and *Request Method* (usually GET, sometimes POST).
   - **Response** / **Preview** tabs: the JSON the frontend received. You can usually match it to something on the page, such as product names, prices or recommendations.

### Exercise 2 – Reading JSON
Also written as tests in `Exercise2ReadingJsonTest`.

| # | Question | Answer | Path |
|---|---|---|---|
| 1 | Year founded | **2019** | `$.founded` |
| 2 | Number of departments | **3** (HR, IT, Sales) | `$.departments.length()` |
| 3 | Floor of IT | **3** | `$.departments[1].floor` |
| 4 | Employees in Sales | **3** | `$.departments[2].employees.length()` |
| 5 | SpongeBob's third hobby | **bubble blowing** | `$.departments[0].employees[0].hobbies[2]` (lists start at 0) |
| 6 | Lives at 122 Conch Street | **Squidward Tentacles** | `$.departments[1].employees[1].address.street` |
| 7 | Karen Plankton's job title | **Database Administrator** | `$.departments[1].employees[2].jobTitle` |
| 8 | Not full-time | **Gary the Snail, Pearl Krabs** | every `employees[*].fullTime` set to `false` |
| 9 | Same address | **SpongeBob & Gary** (124 Conch Street), **Mr. Krabs & Pearl** (3541 Anchor Way) | Gary is SpongeBob's pet snail; Pearl is Mr. Krabs' daughter, so they live together |
| 10 | Patrick's second interest | **doing nothing professionally** | `$.departments[2].employees[0].interests[1]` |
| 11 | Sandy's number of hobbies | **4** | `$.departments[1].employees[0].hobbies.length()` |
| 12 | Zip code of the clarinet player | **BB-1003** (Squidward) | find "clarinet" in a `hobbies` list → `address.zipCode` |
| 13 | Youngest employee | **Pearl Krabs (23)** | compare every `age` |
| 14 | Department with the most employees | **IT (4)** (HR 2, Sales 3) | length of each `employees` list |
| 15 | Type of `active` | **boolean** (`true` without quotes) | `$.active` |

### Exercise 3 – Writing JSON
- **Answer files:** `src/test/resources/exercises/json/exercise-3-best-friend.json` (steps 1–4) and `exercise-3-friends.json` (step 5).
- **Checklist from step 4:**
  - strings in double quotes
  - numbers and booleans without quotes
  - a comma between key-value pairs, but no comma after the last item

### Exercise 4 – Calling public APIs in your browser

| API | Example response | Keys and types |
|---|---|---|
| https://catfact.ninja/fact | `{"fact":"A cat sees about 6 times better…","length":172}` | `fact` string, `length` number. A different fact on every refresh. |
| https://official-joke-api.appspot.com/random_joke | `{"type":"general","setup":"…","punchline":"…","id":123}` | `type`, `setup`, `punchline` strings; `id` number. *(This API was sometimes down with a 503 when we tested it.)* |
| https://api.agify.io?name=maaike | `{"count":2067,"name":"maaike","age":42}` | `count` number, `name` string, `age` number |
| https://dog.ceo/api/breeds/image/random | `{"message":"https://images.dog.ceo/breeds/…jpg","status":"success"}` | `message` string (an image URL), `status` string |

**One object or a list?**
- All four return one object `{ … }`.
- https://dog.ceo/api/breeds/image/random/3 returns an object whose `message` is a list `[ … ]` of 3 URLs.
- Our own `GET /api/candidates` returns a list at the top level: `[ {…}, {…} ]`.

## Section 1-2 – Running the Backend

### Exercise 5 – Spinning up the Backend
1. Open the project in IntelliJ.
2. Run [`database/setup.sql`](../database/setup.sql).
3. Put your own MySQL username and password in `src/main/resources/application.properties`.
4. Run `InternshipManagerApplication` and look for `Started InternshipManagerApplication` in the console.
5. Open http://localhost:8080/api/candidates. You should see `[]`: the app is running, but there's no data yet.
6. Run [`database/sample-data-module-1-2.sql`](../database/sample-data-module-1-2.sql) and refresh. You should now see 3 candidates as JSON.
7. Start the frontend: see the frontend's README.

### Exercise 6 – Calling your own API
**Similarities with the public APIs:**
- A client sends a GET request to a URL and gets JSON back.
- The building blocks are the same: keys in quotes; values that are strings, numbers or booleans.

**Differences:**
- Our API returns a **list** at the top level.
- It runs on `localhost:8080` instead of on the internet.

The Network tab shows the same pattern as on the real websites in exercise 1.

## Section 1-3 – APIs and REST

**URL for one candidate by ID:** `GET /api/candidates/{id}`, for example `/api/candidates/1`.

### Exercise 7 – Calling a Free API Pt. 2
The page shows "Irish Wolfhound" or "Scottish Terrier". If you put that name in a URL as-is, the API answers **404 "Breed not found (main breed does not exist)"**:
- `…/breed/irish%20wolfhound/images/random` → 404
- `…/breed/irishwolfhound/images/random` → 404

The Network tab shows the URL the site **really** calls:

```
https://dog.ceo/api/breed/wolfhound/irish/images/random
https://dog.ceo/api/breed/terrier/scottish/images/random
```

The API sees these as a **main breed plus a sub-breed**: `/breed/{breed}/{sub-breed}`, in reverse order compared to the displayed name. A breed without a space, such as Chihuahua, has only one part: `/api/breed/chihuahua/images/random`.

Lesson: what a page *shows* isn't always what it *sends*. The Network tab shows the real request.

## Section 1-4 – Understanding the Structure

### Exercise – Draw the Architecture (reference)

```
   CLIENT  (browser / demo frontend / Insomnia)
      │  HTTP request (GET, POST, PUT, DELETE + JSON)      ▲ HTTP response (JSON + status code)
      ▼                                                    │
┌──────────────────────────────────────────────────────────┐
│ CONTROLLER  – receives HTTP requests, maps URL → method,  │
│               returns responses with status codes         │      ┌──────────────────────┐
│   InternshipController, CandidateController               │      │ MODEL (entities)     │
└──────────────────────────────────────────────────────────┘      │ the shape of the     │
      ▼ calls                                              ▲       │ data, mapped to the  │
┌──────────────────────────────────────────────────────────┐      │ database tables      │
│ SERVICE     – business rules and logic (filtering,       │◄────►│                      │
│               auto-publish, …)                            │      │ Internship,          │
│   InternshipService, CandidateService                     │      │ Candidate            │
└──────────────────────────────────────────────────────────┘      │                      │
      ▼ calls                                              ▲       │ used by ALL layers:  │
┌──────────────────────────────────────────────────────────┐      │ "the shared language"│
│ REPOSITORY  – talks to the database (CRUD); Spring Data   │      └──────────────────────┘
│               JPA generates the SQL                       │
│   InternshipRepository, CandidateRepository               │
└──────────────────────────────────────────────────────────┘
      ▼ SQL (via JPA/Hibernate)                            ▲ rows
   DATABASE  (MySQL: database `internships`, tables `internships` and `candidates`)
```

Rules:
- Requests go down, responses go back up.
- A layer only talks to the layer directly below it.
- A service never calls a controller.
- The model isn't a step in the flow: all layers use it.

## Section 1-5 – Testing APIs with Insomnia

Results from running the app:

| Ex | Request | Result |
|---|---|---|
| 8 | `GET /api/candidates` | **200**: list of all candidates (`[]` when empty) |
| 9 | `GET /api/candidates/1` | **200**: one candidate |
| 9 | `GET /api/candidates/999` (does not exist) | **500 Internal Server Error**, because the service throws a plain `RuntimeException` that nothing handles. Correct REST would be 404. |
| 10 | `POST /api/candidates` (body below) | **200** (should be 201, a known flaw), with a generated `id` |
| 11 | `PUT /api/candidates/1` (complete object) | **200**: updated candidate |
| 12 | `DELETE /api/candidates/1` | **204 No Content** |
| 12 | `DELETE /api/candidates/1` again | **204 again**: Spring Data JPA 3.x silently ignores `deleteById` for an ID that doesn't exist |

**Exercise 10 body.** The keys match the fields of the `Candidate` model. `id` is left out because the database generates it (`@GeneratedValue`).
```json
{ "name": "Megan Clark", "email": "megan.clark@email.com", "fieldOfStudy": "Computer Science" }
```

**Exercise 11 body** (change the field of study; send **all** fields):
```json
{ "name": "Megan Clark", "email": "megan.clark@email.com", "fieldOfStudy": "Software Engineering" }
```
Why send the complete object? A PUT with only `{"fieldOfStudy":"AI"}` returns the candidate with `name: null` and `email: null`. The service copies every field, so any field you leave out is overwritten with `null`.

### Bonus – the same for /api/internships

```json
POST /api/internships
{
  "title": "Java Developer Intern",
  "company": "Tech Corp",
  "description": "Build Spring Boot applications",
  "location": "Amsterdam",
  "published": true
}
```
- PUT `/api/internships/1` takes the same body with, for example, `"location": "Utrecht"`.
- DELETE returns 204.
- `GET /api/internships` only returns **published** internships, because `InternshipService.getAllInternships()` filters out the others. An internship created with `"published": false` won't show up in GET all.

### The same requests with curl

```bash
curl http://localhost:8080/api/candidates
curl http://localhost:8080/api/candidates/1
curl -X POST http://localhost:8080/api/candidates -H "Content-Type: application/json" \
     -d '{"name":"Megan Clark","email":"megan.clark@email.com","fieldOfStudy":"Computer Science"}'
curl -X PUT http://localhost:8080/api/candidates/1 -H "Content-Type: application/json" \
     -d '{"name":"Megan Clark","email":"megan.clark@email.com","fieldOfStudy":"Software Engineering"}'
curl -i -X DELETE http://localhost:8080/api/candidates/1
```
