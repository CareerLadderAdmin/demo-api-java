# Student API (Java 21 + Spring Boot)

CRUD API for the CodeLadder full stack course. The Node, Python and Java versions have the same endpoints, so the `student-web` website works with any of them.

## Run it

1. Create a database called `student_app` and run `schema.sql` in it.
2. Copy `.env.example` to `.env` and add your database details. Never push `.env` to GitHub.
3. Start the API:

```bash
./mvnw spring-boot:run      # Windows: mvnw.cmd spring-boot:run
```

Open http://localhost:8080/students

The database connection uses TLS by default, as cloud databases need. For MySQL in local Docker, set `DB_SSL_MODE=PREFERRED`.

## Endpoints

| Method | Path | Action |
|---|---|---|
| GET | `/health` | Check the API is running |
| GET | `/courses` | List courses |
| GET | `/students` | List students |
| POST | `/students` | Add a student |
| PUT | `/students/{id}` | Update a student |
| DELETE | `/students/{id}` | Delete a student |

Example body: `{ "name": "Asha", "email": "asha@example.com", "courseId": 1 }`

**This is a teaching project with no login yet.** Use made-up data only.
