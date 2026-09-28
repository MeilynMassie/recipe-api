# Recipe API: Detailed Notes

Technical reference for the Recipe API. For a high-level overview, see the [README](README.md).

## Architecture

The code follows a standard layered Spring Boot structure under `src/main/java/com/mjm/api/recipe/`:

| Package | Responsibility |
| --- | --- |
| `controller/` | REST endpoints |
| `service/` + `service/impl/` | Business logic behind service interfaces, including `UpdateRequestValidator` for partial updates |
| `repository/` | Spring Data JPA repositories |
| `model/` | JPA entities: `Chef`, `Recipe`, `Ingredient`, `Instruction` |
| `dto/` | Request/response objects for partial updates, AI extraction, and login |
| `security/` | `ChefUserDetails` / `ChefUserDetailsService` for Spring Security |
| `config/` | Security configuration (BCrypt password encoder, filter chain) |
| `exception/` | `GlobalExceptionHandler` and custom exceptions |

![Architecture diagram](src/main/resources/notes/diagram.png)

## Data Model

The schema is managed by Flyway (`src/main/resources/db/migration/`). `V1__init.sql` creates the tables and `V2__dummy_data.sql` seeds sample data. Hibernate runs with `ddl-auto=validate`, so Flyway is the only source of schema changes.

```text
chef (id, username*, password, email*)
 └── recipe (id, chef_id, name, description, prep_time, cook_time, servings)
      ├── ingredient (id, recipe_id, quantity, unit, name, section)
      └── instruction (id, recipe_id, step_number, description)

* unique
```

- All child rows use `ON DELETE CASCADE`, so deleting a chef removes their recipes, and deleting a recipe removes its ingredients and instructions.
- `(recipe_id, step_number)` is unique, so a recipe can't have two instructions with the same step number.
- `ingredient.section` groups ingredients within a recipe, such as "Sauce" or "Filling".

## API Endpoints

Base path: `/api/v1` (set by `app.api.base-path`).

### Auth

| Method | Path | Description |
| --- | --- | --- |
| POST | `/auth/login` | Authenticate with username and password |

### Chefs

| Method | Path | Description |
| --- | --- | --- |
| GET | `/chef?id={id}` or `/chef?username={username}` | Get one chef |
| GET | `/chef/all` | List all chefs |
| POST | `/chef` | Create a chef (password is BCrypt-hashed) |
| PATCH | `/chef/{id}` | Partially update a chef |
| DELETE | `/chef/{id}` | Delete a chef |

### Recipes

| Method | Path | Description |
| --- | --- | --- |
| GET | `/recipe/{chefId}` | List a chef's recipes |
| GET | `/recipe/{chefId}/{recipeId}` | Get one recipe |
| POST | `/recipe/{chefId}` | Create a recipe, with nested ingredients and instructions |
| PATCH | `/recipe/{chefId}/{recipeId}` | Partially update a recipe |
| DELETE | `/recipe/{chefId}/{recipeId}` | Delete a recipe |
| POST | `/recipe/{chefId}/extract/url` | Extract a recipe from a URL via the AI service |
| POST | `/recipe/{chefId}/extract/image` | Extract a recipe from uploaded images *(in progress)* |

### Ingredients and Instructions

Both follow the same pattern under a recipe:

| Method | Path | Description |
| --- | --- | --- |
| GET | `/recipe/{recipeId}/ingredient` | List ingredients for a recipe |
| GET | `/recipe/{recipeId}/ingredient/{ingredientId}` | Get one ingredient |
| POST | `/recipe/{recipeId}/ingredient` | Add an ingredient |
| PATCH | `/recipe/{recipeId}/ingredient/{ingredientId}` | Partially update an ingredient |
| DELETE | `/recipe/{recipeId}/ingredient/{ingredientId}` | Delete an ingredient |

Replace `ingredient` with `instruction` for the instruction endpoints.

## Response Conventions

| Request | Success status |
| --- | --- |
| GET | `200 OK` |
| POST | `201 Created` |
| PATCH | `204 No Content` |
| DELETE | `204 No Content` |

A parent that exists but has no children (for example, a recipe with no ingredients) returns an empty list, not a 404.

All errors go through `GlobalExceptionHandler` and share one JSON shape:

```json
{
  "timestamp": "2026-09-14T12:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Recipe not found with id: 123",
  "path": "/api/v1/recipe/1",
  "details": {}
}
```

Validation errors use the same shape and list field-level problems in `details`.

## Validation

- Create requests validate full entities with Jakarta Bean Validation (`@Valid`).
- Partial update DTOs (`dto/ChangeRequest/`) skip bean validation on purpose, because every field is optional. `UpdateRequestValidator` checks them in the service layer instead.

## AI Extraction

`ExtractionServiceImpl` uses Spring's `RestClient` to call **recipe-ai-service**, a Python/FastAPI service, at `app.fast.api.url`. The response is mapped into `RecipeExtraction`, which holds the name, times, servings, and lists of `IngredientExtraction` and `InstructionExtraction`.

The extraction is **not saved automatically**. The client reviews or edits it, then saves it with `POST /recipe/{chefId}`.

`src/main/resources/examples/` holds sample good and bad AI outputs for reference.

## Security

Current state:

- Passwords are hashed with BCrypt.
- `ChefUserDetailsService` loads chefs by username for Spring Security.
- `/auth/**` is public, and every other endpoint requires authentication.
- CSRF is disabled because this is a stateless JSON API.

Next steps: registration flow, JWT generation (the `jjwt` dependency is already included), a JWT validation filter, and scoping recipe endpoints to the logged-in chef.

## Running Locally

### Prerequisites

- Java 25
- PostgreSQL, run locally or in Docker
- recipe-ai-service running, for the extraction endpoints only

### Environment variables

| Variable | Purpose |
| --- | --- |
| `DB_URL` | JDBC URL, e.g. `jdbc:postgresql://localhost:5432/recipes` |
| `DB_USERNAME` / `DB_PASSWORD` | Database credentials |
| `FAST_API_URL` | Base URL of recipe-ai-service |
| `APP_URL` | This app's public URL |
| `SPRING_ACTIVE_PROFILE` | Active Spring profile |

### Commands

```bash
./mvnw spring-boot:run   # start the API (Flyway migrations run on startup)
./mvnw test              # run the test suite
```

See `src/main/resources/notes/DOCKER.md` for Docker commands.

## Testing

Unit tests live in `src/test/java/com/mjm/api/recipe/` and cover controllers, services, and exception handling.

## Known Gaps and Roadmap

- **Ownership checks:** ingredient and instruction operations should always check that the item belongs to the given recipe, to prevent edits across recipes.
- **Integration tests:** add MockMvc tests covering status codes, payloads, and error mapping end to end.
- **Response shaping:** return trimmed DTOs instead of full entities.
- **Edge cases:** decide how to handle null or empty PATCH bodies.
- **Features:** recipe source tracking, search and filtering, tags, favorites, image storage, unit conversion, ingredient substitutions, and recipe sharing.
