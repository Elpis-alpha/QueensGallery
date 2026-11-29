# Deployment

The plan is Docker on the VPS: Docker Compose, with Caddy for HTTPS and the API's memory capped. The Dockerfile and compose file aren't written yet. The template's Lambda packaging still works as a fallback.

## Build

`./gradlew clean bootJar` gives `build/libs/queensgallery-<version>.jar` (JDK 21; Gradle downloads it if missing). For Lambda instead, `./gradlew clean lambdaZip` gives `build/distributions/queensgallery-<version>-lambda.zip`.

## Configuration

Keys are Spring property names.
- **Locally:** they live in `application-dev.properties` as `<prefix>.<stage>.<rest>` (see `application-example.properties`).
- **On the VPS:** pass them as environment variables (`DATASOURCE_URL`, …) or a mounted properties file.
- **On Lambda:** a Secrets Manager secret `queensgallery/<stage>` with the bare keys:

```json
{
  "datasource.url": "jdbc:postgresql://<host>:5432/<db>",
  "datasource.username": "",
  "datasource.password": "",
  "cloudinary.cloudName": "",
  "cloudinary.apiKey": "",
  "cloudinary.apiSecret": "",
  "smtp.username": "<Brevo SMTP login>",
  "smtp.password": "<Brevo SMTP key>",
  "smtp.fromEmail": "<sender verified in Brevo>",
  "smtp.replyTo": "<her Gmail>",
  "smtp.ownerEmail": "<where new-order alerts go, if not replyTo>",
  "scheduler.key": "<long random string>",
  "admin.bootstrap.email": "",
  "admin.bootstrap.firstName": "",
  "admin.bootstrap.lastName": ""
}
```

`admin.bootstrap.*` creates the owner account on the first start against an empty database. With `admin.bootstrap.password` set, that is her starting password (give it to her directly); otherwise a random one is emailed, so mail must work by then. Either way she must change it at first sign-in. Later starts ignore these keys.

**Paystack:** add `paystack.secretKey` (the test key until launch, then the live one) and `paystack.callbackUrl` (the confirmation page, with `{ref}` where the order ref goes, e.g. `https://<site>/#/order/{ref}`). In the Paystack dashboard (Settings, API Keys & Webhooks), set the webhook URL to `https://<api host>/webhook/paystack`. The same secret key verifies webhook signatures.

**Cloudinary:** add `cloudinary.cloudName`, `cloudinary.apiKey` and `cloudinary.apiSecret` (Cloudinary console, Settings, API Keys). The free plan has 25 credits a month: 1 credit is 1 GB of storage, 1 GB of bandwidth or 1,000 transformations.

**Brevo:** in Brevo, add her Gmail as a sender (Senders & IP) and confirm it, then copy the SMTP login and create an SMTP key (Settings, SMTP & API). Host `smtp-relay.brevo.com` and port 587 are the defaults. Without her own domain, Brevo sends from an `@brevosend.com` address with her name, and replies go to `smtp.replyTo`. Before launch, place a test order and check the emails land in Gmail, Yahoo and Outlook inboxes, not spam.

## Routes

Routes are `/{stage}/...`, e.g. `/prod/product`. The exceptions are `/docs`, `/swagger-ui.html`, `/v3/api-docs` and `/webhook/...`, where the Paystack webhook will live.

## Scheduled jobs

None yet. `SchedulerKeyGuard` and `scheduler.key` are kept for the first one: it runs when a cron call hits its route with the header `X-Dispatch-Key: <scheduler.key>`.

## Migrations

SQL lives in `src/main/resources/db/migration/V<n>__<name>.sql`, applied in version order. The latest is `V11__admin_session.sql`; V10 is data only (the catalogue). Run each new file against the database **before** deploying the code that needs it, or set `spring.flyway.enabled=true` to have the app migrate on startup.

The database is Prisma Postgres, whose free plan has no backups, so add a nightly `pg_dump` on the VPS.
