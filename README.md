# BOOKSPACE — Online Library Management System

Web-based library management system built for the Final Exam Project. Supports catalog browsing, search and category filtering, user registration and authentication, book borrowing/returning with circulation history, librarian administration, dynamic offline SVG book covers, and controlled one-time metadata import from Open Library.

## Key Features

- **Smart Catalog & Search**: Filter books by category (`Fiction`, `Science`, `History`), search by title or author, view ISBN and live copy availability.
- **Dynamic Offline Covers (`/covers/{id}.svg`)**: Generates unique SVG book covers directly from book metadata (`id`, title, author, category) without relying on external image hosts during demos.
- **Borrowing & Return Rules**:
  - Standard 14-day loan period.
  - Blocks duplicate active loans of the same book (`BORROWED`).
  - Enforces a maximum of 5 active borrowed books per reader.
  - Preserves borrowing history after returns (`RETURNED`).
- **Role-Based Access**: Separate flows for readers (`USER`) and administrators (`ADMIN`) with BCrypt password hashing.
- **Controlled Open Library Import**: One-time metadata importer (`BookImportService` + `OpenLibraryImportRunner`) with ISBN deduplication; normal runtime stays offline.

## Tech Stack

- **Backend**: Java, Spring Boot 4.2.1, Spring Web (`RestClient`), Spring Data JPA, Spring Security
- **Frontend**: Thymeleaf, HTML/CSS (`static/css/style.css`), local SVG assets
- **Database**: PostgreSQL 18.6 (`library_db`)
- **Build Tool**: Maven (`./mvnw`)

## Architecture & Data Flow

```text
Browser (Thymeleaf / /covers/{id}.svg)
   │
   ▼
Controllers (Auth, Book, Borrowing, Admin, BookCoverController)
   │
   ▼
Services (BookService, UserService, BorrowingService, BookImportService)
   │
   ▼
Repositories (Spring Data JPA) ──► PostgreSQL (library_db)
                                        ▲
Open Library API (/search.json) ────────┘ (only when import flag is enabled)
