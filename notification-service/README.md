# InternTrack Notification Service

Standalone Spring Boot microservice that sends email notifications over SMTP.  
Runs on **port 8082**; the main InternTrack API runs on **8081**.

## Requirements

- Java 26
- Maven 3.9+
- SMTP account (Gmail App Password, SendGrid SMTP, Mailtrap, etc.)

## Configure SMTP (environment variables)

| Variable | Description |
|----------|-------------|
| `MAIL_HOST` | SMTP host (e.g. `smtp.gmail.com`) |
| `MAIL_PORT` | SMTP port (often `587`) |
| `MAIL_USERNAME` | SMTP username |
| `MAIL_PASSWORD` | SMTP password or app password |
| `MAIL_FROM` | From address (defaults to `MAIL_USERNAME`) |
| `NOTIFICATION_SERVICE_API_KEY` | Shared secret for service-to-service calls |

**Never commit real credentials.** Set them in your OS environment or IDE run configuration.

### Example (PowerShell)

```powershell
$env:MAIL_HOST="smtp.mailtrap.io"
$env:MAIL_PORT="587"
$env:MAIL_USERNAME="your-user"
$env:MAIL_PASSWORD="your-password"
$env:MAIL_FROM="noreply@interntrack.local"
$env:NOTIFICATION_SERVICE_API_KEY="change-me-to-a-long-random-secret"
```

## Run the service

```bash
cd notification-service
mvn spring-boot:run
```

Health check: `GET http://localhost:8082/actuator/health`

## API

### `POST /api/notifications/email`

**Headers**

- `Content-Type: application/json`
- `X-InternTrack-Service-Key: <NOTIFICATION_SERVICE_API_KEY>`

**Body**

```json
{
  "recipient": "intern@example.com",
  "subject": "New task assigned",
  "message": "You have been assigned: Prepare weekly report."
}
```

**Success:** `201 Created`

```json
{
  "success": true,
  "message": "Email sent successfully",
  "recipient": "intern@example.com",
  "sentAt": "2026-10-21T12:00:00Z"
}
```

**Errors:** `400` validation, `401` bad/missing API key, `502` SMTP failure, `503` if API key env is not set on the service.

### cURL example

```bash
curl -X POST http://localhost:8082/api/notifications/email \
  -H "Content-Type: application/json" \
  -H "X-InternTrack-Service-Key: change-me-to-a-long-random-secret" \
  -d "{\"recipient\":\"you@example.com\",\"subject\":\"Test\",\"message\":\"Hello from InternTrack notifications.\"}"
```

## Tests (no real SMTP)

```bash
mvn test
```

Uses a mocked `JavaMailSender` for controller and auth tests.

## Connect InternTrack backend (8081)

In the main app's `application.properties` (or environment):

```properties
interntrack.notification.enabled=true
interntrack.notification.base-url=http://localhost:8082
interntrack.notification.api-key=${NOTIFICATION_SERVICE_API_KEY}
```

Use the **same** `NOTIFICATION_SERVICE_API_KEY` value on both services.

InternTrack sends emails when:

- A line manager **assigns** a task (intern notified)
- An intern **submits** a task as completed (line manager notified)
- A line manager **confirms** a task (intern notified)

Failures are logged; task operations still succeed if email delivery fails.

## Project layout

```
notification-service/
  pom.xml
  src/main/java/com/interntrack/notifications/
    NotificationServiceApplication.java
    controller/   REST + error handling
    service/      JavaMailSender
    security/     API key filter
    config/       properties
```

This service has **no database** and is independent from InternTrack's MySQL schema.
