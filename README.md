# EkoLagja

A digital platform that connects residents with their municipality: notices, complaints, polls and neighbourly help.

The municipality publishes notices for neighbourhoods and runs polls to hear what residents think. Residents submit complaints to the municipality and follow how they are handled, while neighbours can ask for or offer help within their neighbourhood.

Group project for the Software System Design course (Dizajni i Sistemit të Softuerit), UBT College, 2026.

## Team

- Edin Kamberi (project manager)
- Ediar Halili
- Erjon Demiri
- Endrit Abdullahu

## Responsibilities

Each member owns one module: they describe it in the SAD, design it in the DDD and implement it in every layer of the code.

| Module | Member | Responsibility | Packages / classes |
|---|---|---|---|
| Complaints | Edin Kamberi | Submitting a complaint to the municipality, handling by an official, complaint status and its history, internal staff notes and the official response | `com.ekolagja.eko_lagja.complaints` (ComplaintsApi; domain: Complaint, ComplaintCategory, ComplaintStatus, StatusChange, InternalNote, OfficialResponse), `frontend/src/complaints` |
| Neighbourly Help | Ediar Halili | Posts requesting or offering help between neighbours, and residents' responses | `com.ekolagja.eko_lagja.help` (NeighbourlyHelpApi; domain: HelpPost, HelpPostType, HelpPostStatus, HelpResponse, HelpResponseStatus), `frontend/src/help` |
| Notices | Erjon Demiri | Publishing official notices for one or more neighbourhoods, urgent notices and expiry | `com.ekolagja.eko_lagja.notices` (NoticesApi; domain: Notice, NoticeStatus, Attachment, AttachmentOwner, Notification, NotificationType), `frontend/src/notices` |
| Polls | Endrit Abdullahu | Creating polls with options, residents voting, and results | `com.ekolagja.eko_lagja.polls` (domain: Poll, PollOption, Vote), `frontend/src/polls` |
| Shared work | Whole group | Conceptual model, architecture skeleton, authentication and roles, administration (neighbourhoods, departments, staff accounts) and configuration | `com.ekolagja.eko_lagja.users` (UsersApi; domain: User, UserRole), `com.ekolagja.eko_lagja.shared` (events, security, web), `com.ekolagja.eko_lagja.config`, `frontend/src/common`, `frontend/src/home`, `frontend/src/auth`, `frontend/src/admin` |

Each module package has the same sub-packages: `domain`, `application.port.in`, `application.port.out`, `application.service`, `adapter.in` and `adapter.out` (see the DDD, Table 3-1).

## Documentation

The documents are written in one shared [project document](https://docs.google.com/document/d/1NRYlMGPVfswp8pZLUSGlMV-oXvCjMspelUcUIGQGy0s/edit) (in Albanian). The repository keeps the diagram sources and a PDF of the whole document, [docs/EkoLagja_Projekt.pdf](docs/EkoLagja_Projekt.pdf).

| Document | Status | Location |
|---|---|---|
| Conceptual model | Done | Chapter 1 of the project document, [diagram](docs/Conceptual_Model_EkoLagja.drawio) |
| Software Architecture Document (SAD) | Done | Chapter 2 of the project document, diagrams in `docs/SAD/` |
| Detailed Design Document (DDD) | Done | Chapter 3 of the project document |

## Technologies

- **Backend:** Java 17, Spring Boot, Maven
- **Frontend:** React (Vite)
- **Database:** PostgreSQL, with Flyway migrations

## Repository structure

```
.
├── backend/     Spring Boot (Java, Maven)
├── frontend/    React (Vite)
└── docs/        Diagram sources (draw.io) and PDFs of the finished documents
```

The package structure and classes follow the DDD.

## Running in development

Backend (http://localhost:8080). It needs a local PostgreSQL database named `ekolagja` and the environment variables `DB_PASSWORD` and `JWT_SECRET` (optionally `DB_URL` and `DB_USER`). Flyway creates the tables on start:

```bash
cd backend
./mvnw spring-boot:run
```

Frontend (http://localhost:5173, forwards `/api` requests to the backend):

```bash
cd frontend
npm install
npm run dev
```
