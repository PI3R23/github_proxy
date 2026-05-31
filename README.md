# GitHub Repositories API

Simple Spring Boot application that acts as a proxy to the GitHub REST API.

The application exposes an endpoint that returns all public repositories for a given GitHub user excluding forked repositories. For each repository, the response contains repository information together with branch names and the SHA of the latest commit.

## Tech Stack

* Java 25
* Spring Boot 4.0.6
* Gradle Kotlin DSL
* Spring MVC
* RestClient
* JUnit 5
* WireMock

## Architecture

The application follows a simple layered architecture:

```text
Controller
    ↓
Service
    ↓
Client
    ↓
GitHub REST API
```

## Running the Application

### Prerequisites

* Java 25
* Gradle (or use the included Gradle Wrapper)

### Start application

```bash
./gradlew bootRun
```

The application starts on:

```text
http://localhost:8080
```

---

## API Endpoint

### Get user repositories

```http
GET /api/github/users/{username}
```

### Example request

```http
GET /api/github/users/octocat
```

### Successful response

```json
[
  {
    "repositoryName": "repository",
    "ownerLogin": "octocat",
    "branches": [
      {
        "name": "main",
        "lastCommitSha": "a561dsf..."
      }
    ]
  }
]
```


## Error Handling

If the provided GitHub user does not exist, the application returns:

### Response

```http
404 Not Found
```

```json
{
  "status": 404,
  "message": "User not found on GitHub: unknown-user"
}
```

---

## GitHub API Integration

The application consumes the following GitHub REST API endpoints:

### List repositories

```http
GET https://api.github.com/users/{username}/repos
```

### List branches

```http
GET https://api.github.com/repos/{owner}/{repository}/branches
```

Only repositories with:

```text
fork = false
```

are included in the response.

---

## Running Tests

Execute all tests:

```bash
./gradlew test
```

The project contains integration tests using:

* Spring Boot Test
* WireMock

Covered scenarios:

1. Returning repositories excluding forks.
2. Returning 404 response for a non-existing GitHub user.

---

## Build

Create executable jar:

```bash
./gradlew build
```

The generated artifact will be available in:

```text
build/libs/
```

---

## Assumptions

* Only public repositories are returned.
* Forked repositories are excluded.
* Pagination is not supported.
* Security is not implemented.
* The application acts as a proxy over the GitHub API.
* Integration tests are implemented without mocks using WireMock.
* Error responses follow the format required in the task.
* Repository branches are fetched directly from the GitHub REST API.
