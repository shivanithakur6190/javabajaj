# BFHL API — Chitkara Java Round (27 June 2026)

A Spring Boot REST API built for the BFHL qualifier challenge.

---

## ⚡ Quick Setup (IMPORTANT — do this first)

Open `src/main/resources/application.properties` and fill in **your** details:

```properties
app.user.full-name=shivani sharma       # your actual full name (lowercase ok, spaces ok)
app.user.dob=17092003                   # ddmmyyyy format
app.user.email=shivani@example.com
app.user.roll-number=2310990XXX
```

---

## Project Structure

```
bfhl-api/
├── src/
│   ├── main/java/com/chitkara/bfhl/
│   │   ├── BfhlApplication.java          ← Spring Boot entry point
│   │   ├── controller/
│   │   │   └── BfhlController.java       ← POST /bfhl
│   │   ├── service/
│   │   │   ├── BfhlService.java          ← Interface
│   │   │   └── BfhlServiceImpl.java      ← Business logic
│   │   ├── dto/
│   │   │   ├── BfhlRequest.java          ← Request DTO
│   │   │   ├── BfhlResponse.java         ← Response DTO
│   │   │   └── ErrorResponse.java        ← Error DTO
│   │   └── exception/
│   │       └── GlobalExceptionHandler.java
│   ├── resources/
│   │   └── application.properties
│   └── test/java/com/chitkara/bfhl/
│       └── BfhlApplicationTests.java     ← 11 test cases
├── Dockerfile
├── railway.json
├── render.yaml
└── pom.xml
```

---

## Run Locally

```bash
# Build
mvn clean package

# Run
java -jar target/bfhl-*.jar

# Test
curl -X POST http://localhost:8080/bfhl \
  -H "Content-Type: application/json" \
  -d '{"data": ["a", "1", "334", "4", "R", "$"]}'
```

### Run Tests
```bash
mvn test
```

---

## Deploy to Railway (Recommended)

1. Push this folder to a GitHub repository.
2. Go to [railway.app](https://railway.app) → New Project → Deploy from GitHub.
3. Select your repo.
4. Add environment variables in Railway dashboard:
   - `APP_USER_FULL_NAME` = your name
   - `APP_USER_DOB` = ddmmyyyy
   - `APP_USER_EMAIL` = your email
   - `APP_USER_ROLL_NUMBER` = your roll number
5. Railway auto-builds using the `Dockerfile`. Done!
6. Submit the URL: `https://your-app.railway.app/bfhl`

---

## Deploy to Render

1. Push to GitHub.
2. Go to [render.com](https://render.com) → New Web Service → Connect repo.
3. Render auto-detects `render.yaml` and sets up the service.
4. Update env vars in Render dashboard.
5. Submit: `https://your-app.onrender.com/bfhl`

---

## API Reference

### POST /bfhl

**Request:**
```json
{
  "data": ["a", "1", "334", "4", "R", "$"]
}
```

**Response (200 OK):**
```json
{
  "is_success": true,
  "user_id": "shivani_sharma_17092003",
  "email": "shivani@example.com",
  "roll_number": "2310990XXX",
  "odd_numbers": ["1"],
  "even_numbers": ["334", "4"],
  "alphabets": ["A", "R"],
  "special_characters": ["$"],
  "sum": "339",
  "concat_string": "Ra"
}
```

**Error Response (400):**
```json
{
  "is_success": false,
  "error": "data field must not be null"
}
```

---

## concat_string Logic

1. Collect all alphabet characters from the input in order (flattening multi-char tokens)
2. Reverse the sequence
3. Apply alternating caps: index 0 → UPPER, index 1 → lower, index 2 → UPPER, …

Example C: `["A", "ABCD", "DOE"]`
- Collect: A, A, B, C, D, D, O, E
- Reverse:  E, O, D, D, C, B, A, A
- Alternate: **E** o **D** d **C** b **A** a → `EoDdCbAa` ✓
