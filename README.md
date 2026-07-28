# Blogging Application System

A full-stack web platform for creating, managing, and publishing blogs and posts in a structured, collaborative environment. Built as a Course End Project (CEP) for Database Management Systems (24CS), applying relational database design principles to a real-world application.

## Overview

The system enables content creators to register, maintain their own blogs, write posts, categorize content, upload attachments, and engage with readers through comments. Readers can follow blogs of interest and submit feedback. Access is role-based, with an admin approval workflow required before new users can publish content.

**Project Version:** 1.0

## Tech Stack

| Layer | Technology | Purpose |
|---|---|---|
| Frontend | Angular (TypeScript) | Single Page Application — UI for blog/post interactions |
| Backend | Spring Boot (Java) | RESTful API server, business logic, auth |
| Database | MySQL 8.0 | Relational data storage with ACID-compliant transactions |
| ORM | Hibernate / JPA | Object-relational mapping |
| Security | Spring Security + JWT | Stateless authentication |
| Build Tool | Maven | Dependency management and build lifecycle |
| API Testing | Postman | Manual endpoint testing |
| Version Control | Git / GitHub | Source management and collaboration |

## Architecture

The system follows a three-tier architecture:

- **Presentation Tier (Frontend):** Angular app rendering the UI, handling user input, and communicating with the backend via REST calls. Provides distinct views for guests, regular users, and admins.
- **Business Logic Tier (Backend):** Spring Boot exposes REST APIs, enforces business rules, and handles authentication/authorization via Spring Security + JWT, communicating with the data tier through JPA/Hibernate.
- **Data Tier (Database):** MySQL 8.0 with 11 normalized tables and enforced foreign key constraints, covering users, roles, blogs, posts, categories, comments, attachments, following relationships, settings, and feedback.

### Authentication Flow

1. User submits credentials to `/auth/login`.
2. Backend validates credentials, checks `is_approved` and `is_active` status, and issues a signed JWT.
3. Angular stores the token and attaches it as a Bearer token on subsequent requests.
4. A JWT filter validates the token on every protected request and sets the security context.

## Features / Scope

- **User lifecycle management** — registration, admin approval, role assignment, deactivation
- **Blog management** — create, update, delete blogs
- **Post management** — authoring, editing, publishing, featured images, status control
- **Category system** — admin-managed categories tagged to posts
- **Comment system** — user comments with moderation
- **Follow system** — follow/unfollow blogs
- **Attachment management** — upload and associate files with posts
- **Feedback collection** — open form for guests and authenticated users
- **Settings module** — per-user key-value configuration

### Out of Scope (Current Version)

- Real-time notifications / WebSockets
- Third-party social login / OAuth
- Email verification during registration
- Full-text search
- Multi-language (i18n) support

## Database Design

The schema follows **Third Normal Form (3NF)** with 11 tables and enforced referential integrity.

| Table | Primary Key | Foreign Keys |
|---|---|---|
| role | role_id | — |
| user | user_id | role_id → role |
| blog | blog_id | user_id → user |
| post | post_id | blog_id → blog |
| post_comment | post_comment_id | post_id → post, user_id → user |
| category | category_id | — |
| post_category | post_category_id | post_id → post, category_id → category |
| post_attachment | post_attachment_id | post_id → post |
| following_blog | follow_id | follower_id → user, blog_following_id → blog |
| setting | setting_id | user_id → user |
| user_feedback | feedback_id | user_id → user (nullable) |

**Key design decisions:**
- Soft deletion via `is_active` / `is_approved` boolean flags instead of hard deletes
- Nullable `user_id` in `user_feedback` to support anonymous/guest feedback
- `created_at` / `updated_at` timestamps on every table for audit tracking
- Junction tables (`post_category`, `following_blog`) for many-to-many relationships

## Requirements

### Functional Requirements (Highlights)

| ID | Requirement | Priority |
|---|---|---|
| FR-01 | User Registration and Role Assignment | High |
| FR-02 | User Authentication and Login | High |
| FR-03 | Admin Approval of User Accounts | High |
| FR-04 | Blog Creation and Management | High |
| FR-05 | Post Creation with Rich Content | High |
| FR-06 | Category Assignment to Posts | Medium |
| FR-07 | Post Comment System | Medium |
| FR-08 | Follow / Unfollow Blogs | Medium |
| FR-09 | Post Attachment Upload | Low |
| FR-10 | User Feedback Submission | Low |
| FR-11 | User Profile and Settings Management | Medium |
| FR-12 | Admin Dashboard for Content Oversight | High |

### Non-Functional Requirements

- **Performance:** CRUD API responses within 500ms under normal load; indexing on high-frequency lookup columns (`email`, `user_id`, `blog_id`, `post_id`)
- **Security:** JWT bearer auth on all non-public endpoints; BCrypt-hashed passwords; protected admin routes
- **Scalability:** Schema designed to support horizontal scaling and independent module extension
- **Data Integrity:** Enforced foreign keys; soft-delete flags; full timestamp tracking
- **Usability:** Responsive Angular UI with client-side form validation

## Testing

Backend endpoints were tested with Postman; database operations verified in MySQL Workbench. All 10 primary test cases (user registration, login success/failure, admin approval, blog/post creation, commenting, following, feedback, attachment upload) passed. Edge cases covered included duplicate email registration (409), unauthenticated protected access (401), and commenting when disallowed (403).

## Future Enhancements

- Email notification system (Spring Mail + Thymeleaf)
- Real-time updates via WebSocket/STOMP
- Full-text search (Elasticsearch or MySQL FULLTEXT)
- OAuth2 social login (Google, GitHub)
- Content versioning for posts
- Analytics dashboard (views, comments, follower growth)
- Mobile application (React Native / Flutter) consuming the existing API

## Screenshots

### Entity-Relationship Diagram
![ER Diagram](screenshots/er-diagram.png)

### Database Schema / DDL Script
| | |
|---|---|
| ![DDL Script 1](screenshots/ddl-script-1.png) | ![DDL Script 2](screenshots/ddl-script-2.png) |
| ![DDL Script 3](screenshots/ddl-script-3.png) | ![DDL Script 4](screenshots/ddl-script-4.png) |
| ![DDL Script 5](screenshots/ddl-script-5.png) | |

### Admin Creation via Postman
![Creating Admin by Postman](screenshots/postman-create-admin.png)

### Frontend Functional Validation
![Frontend Validation Overview](screenshots/frontend-validation-overview.png)

### Admin Login & Dashboard
| | |
|---|---|
| ![Admin 1](screenshots/admin-login-1.png) | ![Admin 2](screenshots/admin-login-2.png) |
| ![Admin 3](screenshots/admin-login-3.png) | ![Admin 4](screenshots/admin-login-4.png) |
| ![Admin 5](screenshots/admin-login-5.png) | ![Admin 6](screenshots/admin-login-6.png) |

### User Login & Application Walkthrough
<details>
<summary>Click to expand all 29 screenshots (login, blogs, posts, comments, follow, settings, etc.)</summary>

| | |
|---|---|
| ![App 1](screenshots/app-walkthrough-1.png) | ![App 2](screenshots/app-walkthrough-2.png) |
| ![App 3](screenshots/app-walkthrough-3.png) | ![App 4](screenshots/app-walkthrough-4.png) |
| ![App 5](screenshots/app-walkthrough-5.png) | ![App 6](screenshots/app-walkthrough-6.png) |
| ![App 7](screenshots/app-walkthrough-7.png) | ![App 8](screenshots/app-walkthrough-8.png) |
| ![App 9](screenshots/app-walkthrough-9.png) | ![App 10](screenshots/app-walkthrough-10.png) |
| ![App 11](screenshots/app-walkthrough-11.png) | ![App 12](screenshots/app-walkthrough-12.png) |
| ![App 13](screenshots/app-walkthrough-13.png) | ![App 14](screenshots/app-walkthrough-14.png) |
| ![App 15](screenshots/app-walkthrough-15.png) | ![App 16](screenshots/app-walkthrough-16.png) |
| ![App 17](screenshots/app-walkthrough-17.png) | ![App 18](screenshots/app-walkthrough-18.png) |
| ![App 19](screenshots/app-walkthrough-19.png) | ![App 20](screenshots/app-walkthrough-20.png) |
| ![App 21](screenshots/app-walkthrough-21.png) | ![App 22](screenshots/app-walkthrough-22.png) |
| ![App 23](screenshots/app-walkthrough-23.png) | ![App 24](screenshots/app-walkthrough-24.png) |
| ![App 25](screenshots/app-walkthrough-25.png) | ![App 26](screenshots/app-walkthrough-26.png) |
| ![App 27](screenshots/app-walkthrough-27.png) | ![App 28](screenshots/app-walkthrough-28.png) |
| ![App 29](screenshots/app-walkthrough-29.png) | |

</details>

### DQL Query Verification (Frontend → Backend → Database Consistency)
| | |
|---|---|
| ![DQL 1](screenshots/dql-query-1.png) | ![DQL 2](screenshots/dql-query-2.png) |
| ![DQL 3](screenshots/dql-query-3.png) | ![DQL 4](screenshots/dql-query-4.png) |
| ![DQL 5](screenshots/dql-query-5.png) | |

## Project Structure Summary

- `role → user`: every user must have a valid role
- `user → blog`: every blog is owned by a valid user
- `blog → post`: every post belongs to a valid blog
- `post → post_comment`: comments reference post and user
- `post → post_category`: posts linked to categories via junction table
- `post → post_attachment`: attachments linked to their post
- `user + blog → following_blog`: follow relationship references both

## License

Academic project — Course End Project (CEP) for Database Management Systems (24CS), 2024-25.
