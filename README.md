# Recipe API

A Spring Boot REST API for saving and managing recipes. Its main feature is **AI-powered recipe import**: send it a link to a recipe (photo upload is in progress) and it returns a structured recipe with ingredients and steps, ready to review and save.

This service is the core backend. The AI extraction is handled by a separate Python/FastAPI microservice, <https://github.com/MeilynMassie/recipe-ai-service>, which this API calls over HTTP.

## Features

- **Recipe management:** create, view, edit, and delete recipes, along with their ingredients and step-by-step instructions
- **AI recipe extraction:** turn a recipe URL into structured data (photo upload in progress)
- **User accounts:** chef accounts with hashed passwords and login through Spring Security
- **Consistent API:** standard HTTP status codes, request validation, and JSON error responses
- **Versioned database:** PostgreSQL schema managed with Flyway migrations

## How It Works

```text
Client ──► Recipe API (Java / Spring Boot) ──► PostgreSQL
                     │
                     └──► recipe-ai-service (Python / FastAPI)
```

1. A user sends a recipe link to the API.
2. The API forwards it to the AI service, which pulls out the name, times, servings, ingredients, and instructions.
3. The user reviews or edits the result, then saves it to their recipe collection.

![Architecture diagram](src/main/resources/notes/diagram.png)

## Tech Stack

| Area | Tools |
| --- | --- |
| Language | Java 25 |
| Framework | Spring Boot, Spring Web MVC, Spring Security |
| Data | PostgreSQL, Spring Data JPA / Hibernate, Flyway |
| Integration | Spring RestClient → Python FastAPI AI service |
| Testing | JUnit, Spring Boot Test |
| Tooling | Maven, Docker, Lombok |

## Project Status

In active development.

- ✅ Full CRUD for chefs, recipes, ingredients, and instructions
- ✅ Recipe extraction from URLs through the AI service
- ✅ Centralized error handling and validation
- 🚧 Authentication: account creation and login return JWTs through a reusable token service; refresh issuance and protected-route enforcement are still planned
- 🚧 Recipe extraction from uploaded photos
- 📋 Planned: search and filtering, tags, favorites, and recipe sharing

## Learn More

See [DETAILED_NOTES.md](DETAILED_NOTES.md) for the endpoint list, data model, local setup, and design decisions.
