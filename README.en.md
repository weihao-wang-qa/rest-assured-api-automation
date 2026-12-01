# REST Assured + Java + TestNG API Test Automation Framework

[中文 README](README.md)

A REST API automation framework built with REST Assured, Java, and TestNG. It
covers authenticated article API CRUD workflows and demonstrates practical API
test engineering through data-driven testing, redacted request/response
attachments, Allure reporting, Docker execution, and Jenkins, GitHub Actions,
and GitLab CI integration.

## Highlights

- **Authenticated API testing** — logs in once and reuses a token in the shared
  `RequestSpecification` for subsequent requests.
- **End-to-end CRUD workflow** — creates, reads, updates, deletes, and verifies
  a `404` response after deletion.
- **Data-driven tests** — parameterises scenarios from JSON files through a
  TestNG `DataProvider`.
- **Clear layers** — routes, client wrappers, DTOs, fixtures, test data,
  assertions, and test cases have separate responsibilities.
- **Traceable reports** — attaches HTTP request and response details to Allure,
  redacting `password` and `token` fields.
- **Stability safeguards** — shared connection/response timeouts and cleanup
  logic remove test data even when a scenario fails mid-flow.
- **CI/CD ready** — Docker execution plus Jenkins, GitHub Actions, and GitLab
  CI configurations are included.

## Technology Stack

| Area | Tooling |
| --- | --- |
| Language | Java 21 |
| Build and dependency management | Maven Wrapper / Maven 3.9+ |
| API automation | REST Assured |
| Test framework | TestNG |
| Serialization and validation | Jackson, JSON Schema Validator |
| Reporting | Allure, JUnit XML / Surefire reports |
| Container runtime | Docker, Eclipse Temurin 21 |
| CI/CD | Jenkins, GitHub Actions, GitLab CI |

## Architecture

```mermaid
flowchart TB
    Tests[tests\nTestNG tests] --> Setup[fixtures/TestSetup\nauthentication + shared config]
    Tests --> DataProvider[dataproviders\nJSON-driven inputs]
    Setup --> Users[TestUserProvider\nenvironment-based users]
    Setup --> Clients[scripts\nUserApiClient / ArticleApiClient]
    Clients --> Routes[endpoints/ApiRoutes]
    Clients --> DTO[payload\nrequest and response DTOs]
    Setup --> Filter[AllureRequestResponseFilter\nredacted HTTP attachments]
    Tests --> Assertions[AssertUtils\nHTTP and business assertions]
    Filter --> Allure[allure-results]
    CI[Jenkins / GitHub Actions / GitLab CI] --> Docker[Docker test runtime]
    Docker --> Tests
    Allure --> CI
```

## Project Structure

```text
.
├── .github/workflows/       # GitHub Actions workflow
├── src/test/java/api/
│   ├── dataproviders/       # TestNG data providers
│   ├── endpoints/           # API base URL and relative routes
│   ├── filters/             # Allure attachments and redaction
│   ├── fixtures/            # Login, timeouts, and shared RequestSpecification
│   ├── payload/             # Request and response DTOs
│   ├── scripts/             # Reusable API client wrappers
│   ├── testdata/            # Test-scenario data objects
│   ├── tests/               # TestNG test cases
│   └── utils/               # JSON reader, assertions, and test-user provider
├── src/test/resources/
│   ├── articles/            # JSON test data
│   ├── schemas/             # JSON Schema files
│   └── allure.properties    # Allure configuration
├── Dockerfile                # Java 21 test runtime
├── Jenkinsfile               # Jenkins Declarative Pipeline
├── .gitlab-ci.yml            # GitLab CI configuration
├── testng.xml                # Core API test suite
└── testng-practice.xml       # Separate HTTPBin practice suite
```

## How It Works

### Authentication and test setup

`TestSetup` runs before each TestNG class. It reads the `loginUser` parameter,
loads the matching account from environment variables or a local `.env` file,
then logs in and creates a shared request specification with an
`Authorization: Token ...` header. Environment variables override `.env`, so
the same source runs locally and in CI without code changes.

### Data-driven CRUD workflow

`ArticleDataProviders` reads scenario data from
`src/test/resources/articles/article.json`. `ArticleCrudTest` creates, reads,
updates, reads again, and deletes an article, then verifies that the deleted
article returns `404`. Its `finally` block attempts cleanup if a failure leaves
an article behind.

### Allure observability and redaction

`AllureRequestResponseFilter` attaches HTTP requests and responses to Allure
test results. `password` and `token` fields are replaced with `***`. This makes
the report useful for API diagnosis without intentionally exposing credentials;
generated reports, raw logs, and test results still must not be committed.

## Prerequisites

- JDK 21
- Maven 3.9+ (Maven Wrapper is recommended)
- A reachable target API and valid test accounts
- Docker (only for containerised local runs or the Jenkins pipeline)

Verify the local tools:

```powershell
java -version
.\mvnw.cmd --version
```

## Installation and Configuration

```bash
git clone <repository-url>
cd hello-cicd
```

Copy the environment template:

```powershell
Copy-Item .env.example .env
```

Edit `.env` with real test settings:

```env
BASE_URL=https://conduit-api.bondaracademy.com/api
ADMIN_EMAIL=
ADMIN_PASSWORD=
USER1_EMAIL=
USER1_PASSWORD=
USER2_EMAIL=
USER2_PASSWORD=
```

`.env` is ignored by Git and must never be committed. Use CI secrets or
credentials with these same names instead of committing account details.

## Running Tests and Reports

```powershell
# Run the core TestNG API suite
.\mvnw.cmd test

# Run the standalone HTTPBin syntax-practice suite
.\mvnw.cmd "-Dtestng.suite.file=testng-practice.xml" test

# Generate and open an Allure report
.\mvnw.cmd allure:serve
```

Raw Allure results are written to `allure-results/`; Surefire/TestNG outputs
are written to `target/surefire-reports/` and `test-output/`. All are generated
artifacts and ignored by Git.

## Docker

Build the test-runner image:

```bash
docker build -t hello-cicd-test-runner .
```

Run the suite with the local workspace mounted as the output directory. This is
a PowerShell example:

```powershell
docker run --rm `
  -e BASE_URL `
  -e USER1_EMAIL `
  -e USER1_PASSWORD `
  -e USER2_EMAIL `
  -e USER2_PASSWORD `
  -v "${PWD}:/workspace" `
  -w /workspace `
  hello-cicd-test-runner `
  sh -c 'chmod +x mvnw && ./mvnw --batch-mode --no-transfer-progress clean test'
```

Provide credentials through shell environment variables or a secure secret
injection mechanism; do not put passwords directly in command history.

## CI/CD

The repository includes three CI configurations:

| Platform | Configuration | Trigger / output |
| --- | --- | --- |
| Jenkins | `Jenkinsfile` | Runs every 30 minutes or manually; publishes Allure/JUnit and archives output |
| GitHub Actions | `.github/workflows/api-tests.yml` | Pushes to `main` or manual dispatch; uploads Allure and Surefire artifacts |
| GitLab CI | `.gitlab-ci.yml` | Runs Maven tests and preserves Allure and Surefire artifacts |

### Jenkins Pipeline

`Jenkinsfile` targets a Jenkins agent labelled `qa-agent` with Git and Docker
access:

```mermaid
flowchart LR
    A[Scheduled or manual build] --> B[Clean workspace and checkout]
    B --> C[Verify Git and Docker access]
    C --> D[Build Java 21 Docker image]
    D --> E[Validate build parameters]
    E --> F[Diagnose API login connectivity]
    F --> G[Run Maven/TestNG in container]
    G --> H[Publish JUnit and Allure results]
    H --> I[Archive reports and test output]
```

Configure the following in Jenkins:

- Build parameters: `BASE_URL`, `ADMIN_EMAIL`, `USER1_EMAIL`, and `USER2_EMAIL`.
- **Secret text** credentials: `ADMIN_PASSWORD`, `USER1_PASSWORD`, and
  `USER2_PASSWORD`.
- Jenkins Allure Plugin and a configured Allure command-line tool.

For GitHub Actions, create `BASE_URL`, `USER1_EMAIL`, `USER1_PASSWORD`,
`USER2_EMAIL`, and `USER2_PASSWORD` repository secrets. For GitLab CI, supply
equivalent protected CI/CD variables.

## Execution Evidence

Do not commit full Allure reports, raw Jenkins console logs, `allure-results/`,
or generated `target/` output. For the project home page, retain only three
small, sanitised, representative screenshots:

| Evidence | Destination | Demonstrates |
| --- | --- | --- |
| Allure test result | `docs/images/allure-suite.png` | Real API execution, pass status, and request/response attachments |
| Jenkins build history | `docs/images/jenkins-build-history.png` | Repeated pipeline execution and test trend |
| Successful Jenkins log | `docs/images/jenkins-success-log.png` | Maven test run, Allure publishing/archival, and successful completion |

### Allure Test Execution

![Allure test execution](docs/images/allure-suite.png)

### Jenkins Pipeline History

![Jenkins pipeline history](docs/images/jenkins-build-history.png)

### Successful Jenkins Build

![Successful Jenkins build](docs/images/jenkins-success-log.png)

Before committing, mask or crop internal IP addresses, hostnames, usernames,
build paths, tokens, email addresses, passwords, and other environment data.
Keep full reports and raw logs as CI artifacts instead.

## Security Notes

- Never commit `.env`, tokens, passwords, real accounts, or generated reports.
- Do not log complete authentication tokens, passwords, or sensitive request data.
- Use Jenkins Credentials, GitHub Secrets, or GitLab CI/CD Variables for secrets.
- Rotate credentials immediately if they appear in a screenshot, log, or commit.

## Extending the Framework

1. Add API clients for new business resources in `scripts/` and centralise their
   paths in `ApiRoutes`.
2. Add positive, authentication-failure, missing-resource, and validation-failure
   scenarios for each endpoint.
3. Add reusable JSON inputs and `DataProvider`s instead of repeating values in
   test cases.
4. Add DTO-level assertions or JSON Schema validation for important responses.
5. Put independently runnable practice or non-core service scenarios into a
   separate TestNG suite so they do not destabilise the core suite.
