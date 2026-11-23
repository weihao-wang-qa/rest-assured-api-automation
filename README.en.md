# REST Assured + Java + TestNG API Test Framework

[中文 README](README.md)

This Maven project is a practice-oriented REST API automation framework. It uses REST Assured for HTTP calls, TestNG for test orchestration, Allure for reporting, and `.env` for local environment settings and test credentials.

## Features

- Logs in once and sends the authentication token with subsequent API requests
- Supports JSON-file-driven parameterized tests
- Covers an article CRUD (create, read, update, delete) workflow
- Attaches redacted request and response details to Allure reports
- Applies shared connection and response timeouts
- Includes a GitLab CI pipeline that preserves Surefire and Allure outputs

## Prerequisites

- JDK 21
- Maven 3.9 or newer
- A reachable target API and valid test accounts

Verify the local tools:

```bash
java -version
mvn -version
```

## Quick start

1. Clone the repository and enter its directory.
2. Create a local environment file:

```bash
cp .env.example .env
```

On Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

3. Edit `.env` and supply `BASE_URL` plus valid `USER1_EMAIL` and `USER1_PASSWORD` values.
4. Run the suite:

```bash
mvn test
```

The `.env` file contains sensitive data and is ignored by Git. In CI, create variables with the same names instead of committing credentials.

## Environment variables

| Variable | Required | Description |
| --- | --- | --- |
| `BASE_URL` | Yes | API base URL, for example `https://example.com/api` |
| `ADMIN_EMAIL` / `ADMIN_PASSWORD` | When needed | Administrator test account |
| `USER1_EMAIL` / `USER1_PASSWORD` | Required by current suite | Account selected in `testng.xml` |
| `USER2_EMAIL` / `USER2_PASSWORD` | When needed | Second standard test account |

System environment variables take precedence over `.env` values, so the same source works locally and in CI.

## Running tests and reports

Run the full TestNG suite:

```bash
mvn test
```

Build and open an Allure report:

```bash
mvn allure:serve
```

Raw test results are written to `allure-results/`. This directory is generated output and must not be committed.

## Project layout

```text
src/test/java/api/
├── dataproviders/  # TestNG data providers
├── endpoints/      # API base URL and relative routes
├── filters/        # Allure attachments and redaction
├── fixtures/       # Test setup and shared RequestSpecification
├── payload/        # Request and response data objects
├── scripts/        # API client wrappers
├── tests/          # TestNG test cases
└── utils/          # JSON reader and test-user provider
src/test/resources/
├── articles/       # JSON test data
└── allure.properties
```

## GitLab CI

The included `.gitlab-ci.yml` uses a JDK 21 Maven image to run `mvn test`. It retains the following outputs after every job:

- `allure-results/`, for Allure report generation;
- `target/surefire-reports/`, for JUnit-style results and Surefire reports.

Configure `BASE_URL`, `USER1_EMAIL`, `USER1_PASSWORD`, and other required values as protected GitLab CI/CD variables. Never commit real credentials.

## Suggested next exercises

- Add positive and negative API scenarios such as 401, 404, and 422.
- Separate request DTOs from response DTOs so server-generated fields are not sent back to the API.
- Generate unique article titles with UUID or Data Faker to avoid conflicts between runs.
- Either split CRUD into independent API tests or explicitly retain it as an end-to-end workflow.
