# Queensgallery API

The backend for the Queensgallery shop in `../web`: products, checkout and orders, and the shop settings (delivery fees by distance, dates, contact). Kotlin / Spring Boot, Postgres through JDBI and raw SQL, built from the Qucoon backend template.

## Run locally

1. Create a database, e.g. `queensgallery_dev`.
2. Copy `src/main/resources/application-example.properties` to `application-dev.properties` in the same folder and fill it in. Never commit the copy.
3. Apply `src/main/resources/db/migration/V*.sql` in order, or set `spring.flyway.enabled=true` in the local file. The last migration loads the Christmas catalogue.
4. Run `./gradlew bootRun` (`gradlew.bat` on Windows). The API docs are at http://localhost:8080/swagger-ui.html.

## Test

`./gradlew test`. No database or network needed.

## Where to read next

- `CLAUDE.md`: conventions, the data model and what's left to build.
- `docs/fe/README.md`: every route, for the website.
- `docs/DEPLOYMENT.md`: configuration and deploying.
