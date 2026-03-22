# GitHub Access Report Service

## Overview
This project is a Spring Boot backend service that integrates with the GitHub API to generate an access report for a given organization.
It provides visibility into which users have access to which repositories.

---

## Features
- Fetch all repositories of a GitHub organization  
- Fetch contributors/collaborators for each repository  
- Generate mapping of users to repositories  
- Expose REST API for access report  
- Handles large data efficiently using parallel processing  
- Global exception handling  
- Logging support  

---

## Architecture
The application follows a layered architecture:

Controller → Service → Client → GitHub API  

The controller handles API requests, the service layer processes the data, and the client layer is responsible for calling Github APIs.

Refer to the architecture diagram included in the repository.

---

## GitHub API Integration
This application uses the GitHub REST API to fetch data.

- It gets all repositories of an organization using:
  GET /orgs/{org}/repos
- It gets users (contributors) for each repository using:
  GET /repos/{owner}/{repo}/contributors

The API is called using Spring WebClient.

Authentication is done using a GitHub Personal Access Token, which is passed in the request header.

The WebClient is configured once and reused in the application.

---

## Authentication
- GitHub API is accessed using a Personal Access Token  
- The token is not hardcoded. It is configured using an environment variable and read in the application

  ### application.properties  
```properties
github.base-url=https://api.github.com
github.token=${GITHUB_TOKEN}
```

---

## API Endpoint
- Generate Access Report
  GET /api/access-report/{org}
- This endpoint returns a JSON response showing which users have access to which repositories. 
- Example
  GET /api/access-report/google
- JSON Response
  {
    "user1": ["repo1", "repo2"],
    "user2": ['repo3']
  }
  
---

## How to Run
1. Clone the repository:
   git clone https://github.com/devyanih/github-access-report.git
2. Set your GitHub token:
   GITHUB_TOKEN=your_token_here
3. Run the application:
   mvn spring-boot:run
4. Test using Postman or browser

---

## Design Choices
- Used WebClient for calling GitHub APIs
- Used CompletableFuture to make parallel API calls
- Used ConcurrentHashMap for thread-safe aggregation
- Added global exception handling for better error responses

---

## Scalability Considerations
- Supports organizations with many repositories
- Avoids sequential API calls
- Designed to handle large user data efficiently

---

## Assumptions 
- Contributors API is used for public repositories
- Proper permissions are required for private repositories
