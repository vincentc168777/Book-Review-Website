# Book Review App

A full-stack book review web app. Browse and search a catalog of books, read reviews, and post your own ratings. The backend is a Spring Boot REST API backed by MongoDB, and the frontend is a React single-page app.

> **Status: work in progress.** Authentication, automated tests, and deployment are still on the roadmap (see below). Reviews currently use a temporary "acting as" user instead of real accounts.

<img width="1206" height="824" alt="image" src="https://github.com/user-attachments/assets/536194a0-bbed-4a2e-88c2-d8c63e148f53" />

<img width="1117" height="1247" alt="image" src="https://github.com/user-attachments/assets/500816d5-2476-4063-aced-eb3ef4911aef" />



## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 4.2, Spring Web, Spring Data MongoDB, Bean Validation, Lombok |
| Database | MongoDB 7 (runs in Docker) |
| Frontend | React, Vite, React Router |
| External data | Google Books API (book metadata and covers) |
| Tooling | Maven, Docker Compose, VS Code |

## Features

- Browse books in a paginated grid with cover art, authors, genres, and average rating
- Search by title or author, and filter by genre (state is kept in the URL, so links and the Back button work)
- Book detail page with description and reviews
- Post, edit, and delete reviews (1 to 5 stars plus optional text)
- One review per user per book, enforced by a unique database index
- Rating totals kept correct with atomic updates
- Request validation with consistent JSON error responses
- Book catalog imported automatically from the Google Books API at startup

## Design notes

- **Schema:** small, bounded data (authors, genres) is embedded in each book document. Reviews are unbounded, so they live in their own collection and reference books by id.
- **Fast reads:** each book stores `ratingCount` and `ratingSum`, so the average rating is computed without scanning reviews. Review create, edit, and delete adjust these with atomic `$inc` updates.
- **Integrity:** a unique compound index on `(userId, bookId)` rejects duplicate reviews at the database level.
- **Layering:** controllers handle HTTP, services hold business rules, repositories handle data access, and DTOs define the JSON the API returns.
- **Secrets:** the Google Books API key is loaded from an ignored properties file and is never committed.

## Project structure

```
book-review/
├── docker-compose.yml
├── backend/                     Spring Boot app
│   └── src/main/java/com/vincent/backend/
│       ├── controller/          REST endpoints
│       ├── service/             Business logic, Google Books client
│       ├── repository/          Spring Data MongoDB repositories
│       ├── model/               MongoDB documents (Book, Review)
│       ├── dto/                 Request and response objects
│       └── exception/           Global error handling
└── frontend/                    React app (Vite)
    └── src/
        ├── pages/               BookList, BookDetail
        └── components/          BookCard, ReviewForm, Stars
```

## Getting started

### Prerequisites

- JDK 21 or newer
- Node.js (LTS)
- Docker Desktop
- A Google Books API key (create one in the Google Cloud Console and enable the Books API)

### 1. Start MongoDB

From the project root:

```
docker compose up -d
```

### 2. Add your API key

Create `backend/src/main/resources/secrets.properties` (this file is git-ignored):

```
google.books.api-key=YOUR_KEY_HERE
```

### 3. Run the backend

```
cd backend
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

The API starts on http://localhost:8080. On first run it imports a starter set of books from Google Books, which takes a few seconds.

### 4. Run the frontend

In a second terminal:

```
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. The Vite dev server proxies `/api` requests to the backend.

## API overview

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/books?q=&genre=&page=&size=` | List books with search, genre filter, and pagination |
| GET | `/api/books/{id}` | Get one book |
| GET | `/api/books/genres` | List available genres |
| GET | `/api/books/{id}/reviews?page=&size=` | List reviews for a book, newest first |
| POST | `/api/books/{id}/reviews` | Create a review |
| PUT | `/api/reviews/{reviewId}` | Edit a review (author only) |
| DELETE | `/api/reviews/{reviewId}?userId=` | Delete a review (author only) |

Example request body for creating or editing a review:

```json
{ "userId": "u1", "rating": 5, "body": "Loved it" }
```

Errors return JSON with `status`, `error`, `message`, and, for validation failures, a `fields` object. Duplicate reviews return `409`, and editing someone else's review returns `403`.


