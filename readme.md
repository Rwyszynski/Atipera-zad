# GitHub Repositories API

## 📌 Application Overview

This application is a REST API that communicates with the public GitHub API and exposes
repository information in a simplified and well-structured format.

For a given GitHub username, the API:
- fetches all repositories
- filters out forked repositories
- retrieves branches for each repository
- returns repository name, owner login, and branch names with last commit SHA

The application acts as a data aggregation layer and does not persist any data.

---

## 🧠 Business Rules

- Forked repositories are excluded from the response
- Empty repository list is a valid response
- Empty branch list is a valid response
- Non-existing GitHub user returns **HTTP 404**


---

## 🚀 Technologies Used

- Java 25
- Spring Boot 4
- Spring Web
- RestClient (Spring HTTP client)
- Jackson (JSON serialization/deserialization)
- Maven
- JUnit 5
- WireMock (integration testing)

---

## 🔗 API Endpoints

### ✅ Get repositories for a GitHub user

**GET**

#### Example response – 200 OK
```json
{
  "repositories": [
    {
      "repositoryName": "example",
      "ownerLogin": "pap",
      "branches": [
        {
          "name": "main",
          "lastCommitSha": "123"
        }
      ]
    }
  ]
}

User not Found
{
  "status": 404,
  "message": "User 'unknownuser' not found"
}

