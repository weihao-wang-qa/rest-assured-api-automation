# REST Assured + Java + TestNG API Test Framework

[中文 README](README.md)

This Maven project is a practice-oriented REST API automation framework. It uses REST Assured for HTTP calls, TestNG for test orchestration, Allure for reporting, and `.env` for local environment settings and test credentials.

## Features

- Logs in once and sends the authentication token with subsequent API requests
- Supports JSON-file-driven parameterized tests
- Covers an article CRUD (create, read, update, delete) workflow
- Attaches redacted request and response details to Allure reports
- Applies shared connection and response timeouts
- Can be integrated with GitHub Actions or Jenkins CI

## Prerequisites

- JDK 21
- Maven 3.9 or newer
- A reachable target API and valid test accounts

Verify the local tools:

```bash
java -version
.\mvnw.cmd --version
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
.\mvnw.cmd test
```

The `.env` file contains sensitive data and is ignored by Git. In CI, configure variables with the same names in GitHub Secrets or Jenkins Credentials instead of committing credentials.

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
.\mvnw.cmd test
```

The default suite runs only the core Conduit API tests. The HTTPBin syntax exercises are tagged
as the `practice` group and run separately, so a public echo service cannot make the core suite
flaky:

```powershell
.\mvnw.cmd "-Dtestng.suite.file=testng-practice.xml" test
```

Build and open an Allure report:

```bash
.\mvnw.cmd allure:serve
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
├── testdata/       # Test-scenario data objects
├── tests/          # TestNG test cases
└── utils/          # JSON reader and test-user provider
src/test/resources/
├── articles/       # JSON test data
└── allure.properties
```

## CI environments

Configuration is read from system environment variables first and falls back to `.env`. The same Java code can therefore run locally, in GitHub Actions, or in Jenkins without changes.

The included GitHub Actions workflow, `.github/workflows/api-tests.yml`, runs the core suite on
pushes to `main` and by manual dispatch. Configure these repository secrets before enabling it:

```text
BASE_URL
USER1_EMAIL
USER1_PASSWORD
USER2_EMAIL
USER2_PASSWORD
```

Run the suite through Maven Wrapper on a Linux CI agent:

```bash
./mvnw --batch-mode test
```

Keep `allure-results/` and `target/surefire-reports/` as CI build artifacts. Never commit generated outputs or real credentials.

## Suggested next exercises

- Add positive and negative API scenarios such as 401, 404, and 422.
- Separate request DTOs from response DTOs so server-generated fields are not sent back to the API.
- Use fixed test data and verify a 404 after deletion to expose incomplete test-data cleanup.
- Either split CRUD into independent API tests or explicitly retain it as an end-to-end workflow.
