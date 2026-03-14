# Limiter

Limiter is a service that implements **token bucket rate limiting** using Redis. Requests are tracked per client IP address, and clients that exceed the limit receive a `429 Too Many Requests` response.

## How It Works

Each client IP gets a token bucket in Redis. Tokens refill at 1 per second up to a capacity of 10. Every request consumes 1 token. The check-and-decrement is performed atomically via a Lua script to prevent race conditions in distributed environments.

```
Request → RateLimitFilter → RateLimitService → Redis (Lua script)
                                                    ↓
                                         allowed → Controller
                                         denied  → 429 response
```

## Prerequisites

- Java 25+
- Redis (running on `localhost:6379` by default)

## Running

```bash
# Build
./mvnw clean install

# Run
./mvnw spring-boot:run
```

The service starts on port `8080`.

## API

| Method | Path    | Description       |
|--------|---------|-------------------|
| GET    | `/test` | Test endpoint     |

**Responses:**
- `200 OK` — request allowed, returns `"this is a test"`
- `429 Too Many Requests` — rate limit exceeded
  ```json
  { "error": "Too many requests" }
  ```

## Rate Limit Configuration

The token bucket parameters are set in `RateLimitService.java`:

| Parameter    | Value                    |
|--------------|--------------------------|
| Capacity     | 10 tokens                |
| Refill rate  | 1 token/second           |
| Cost/request | 1 token                  |
| Key TTL      | 60 seconds               |

Rate limit keys are namespaced by client IP: `rate_limit:<ip>`.

## Project Structure

```
src/main/java/com/winnerx0/test_rate_limiting_service/
├── TestRateLimitingServiceApplication.java   # Entry point
├── controller/
│   └── TestController.java                   # REST endpoints
├── filter/
│   └── RateLimitFilter.java                  # Intercepts all requests
└── service/
    └── RateLimitService.java                 # Token bucket logic

src/main/resources/
├── application.yaml
└── lua/
    └── token-bucket.lua                      # Atomic Redis rate check
```

## Tech Stack

- **Java 25** / **Spring Boot 4.0.3**
- **Spring Data Redis** — token bucket state
- **Lua scripting** — atomic token bucket operations
- **Lombok** — boilerplate reduction
- **Maven**
