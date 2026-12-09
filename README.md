# DevConnect API (Lab 01)

## Student & Repository Details
- **Name:** Aryan Moorthy
- **Roll Number:** 10065
- **Group:** B
- **Batch:** 2029
- **Project:** DevConnect (Developer & Project modules)

## Setup & Database Instructions
1. Ensure **PostgreSQL** is running on `localhost:5432`.
2. Create the database and user matching `src/main/resources/application.properties` (or set your own local credentials without committing secrets):
   - Database: `devconnectB`
   - Username: `devconnect_b`
3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
   (On Windows PowerShell: `.\mvnw.cmd spring-boot:run`)

## Endpoints

### Developer Module (`/api/v1/developers`)
- `POST /api/v1/developers` — Create a developer (`201 Created`, or `409 Conflict` on duplicate `email`/`phoneNumber`)
- `GET /api/v1/developers` — List all developers (`200 OK` or `204 No Content`)
- `GET /api/v1/developers/{id}` — Retrieve a developer by ID (`200 OK` or `404 Not Found`)
- `PUT /api/v1/developers/{id}` — Full update of a developer (`200 OK` or `404 Not Found`)
- `PATCH /api/v1/developers/{id}` — Partial update of a developer (`200 OK` or `404 Not Found`)
- `GET /api/v1/developers/search?skill={skill}` — Search developers by skill name, case-insensitive (`200 OK` or `204 No Content`)
- `GET /api/v1/developers/{id}/projects` — List projects owned by a developer (`200 OK`, `204 No Content`, or `404 Not Found` if developer does not exist)

### Project Module (`/api/v1/projects`)
- `POST /api/v1/projects` — Create a project (`201 Created`, or `404 Not Found` if `ownerId` does not exist)
- `GET /api/v1/projects` — List all projects (`200 OK` or `204 No Content`)
- `GET /api/v1/projects/{id}` — Retrieve a project by ID (`200 OK` or `404 Not Found`)
- `PUT /api/v1/projects/{id}` — Full update of a project (`200 OK` or `404 Not Found`)
- `PATCH /api/v1/projects/{id}` — Partial update of a project (`200 OK` or `404 Not Found`)
- `GET /api/v1/projects/search?skill={skill}` — Search projects by skill name across owner/member skills (`200 OK` or `204 No Content`)
- `GET /api/v1/projects/developer/{developerId}` — List projects owned by a developer (`200 OK`, `204 No Content`, or `404 Not Found`)

## DTO Contracts & PATCH Null Handling
- **Server-controlled fields:** `developerId`, `projectId`, `createdAt`, `updatedAt` are never accepted in request DTOs.
- **Relationships:** `Developer` requests accept `skillIds` (`List<Long>`); `Project` requests accept `ownerId` (`Long`). Responses return bounded summary DTOs (`SkillSummaryDto`, `DeveloperSummaryDto`) instead of nested entity graphs.
- **PATCH behavior:** Any field omitted or explicitly `null` in `DeveloperPatchRequest` / `ProjectPatchRequest` is treated as "leave unchanged".

## Postman Verification Checklist
1. `POST /api/v1/developers` — Create developer, verify `201 Created` and `developerId`/`createdAt` returned.
2. `POST /api/v1/developers` (duplicate email/phone) — Verify `409 Conflict`.
3. `GET /api/v1/developers` and `GET /api/v1/developers/{id}` — Verify list and single-record retrieval; test unknown ID for `404 Not Found`.
4. `PUT /api/v1/developers/{id}` — Full update, verify all mutable fields updated.
5. `PATCH /api/v1/developers/{id}` — Partial update (e.g. only `city`), verify other fields remain unchanged.
6. `GET /api/v1/developers/search?skill=Java` and non-matching skill — Verify `200 OK` vs `204 No Content`.
7. `POST /api/v1/projects` with valid `ownerId` and invalid `ownerId` — Verify `201 Created` vs `404 Not Found`.
8. `GET /api/v1/projects`, `GET /api/v1/projects/{id}`, `PUT /api/v1/projects/{id}`, `PATCH /api/v1/projects/{id}`.
9. `GET /api/v1/projects/search?skill=Java` and `GET /api/v1/developers/{id}/projects`.
10. Restart application and re-run `GET` requests to confirm PostgreSQL persistence.
