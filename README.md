# Ulak

Ulak is a lightweight, Kafka-powered mail dispatching service designed for scalable and asynchronous email delivery. Built with Java and Gradle, it leverages Kafka topics to decouple mail production from consumption, enabling robust integration into distributed systems.

## Features

- Kafka-based asynchronous mail dispatching
- Environment-configurable SMTP settings
- Modular design for future extension (e.g., templating, retries)
- Gradle-based build and dependency management
- Structured project layout for maintainability

## Project Structure

```
ulak/
├── .env                  # Environment variables for SMTP and Kafka
├── build.gradle          # Gradle build configuration
├── settings.gradle       # Gradle project settings
├── src/
│   └── main/
│       └── java/
│           └── ...       # Core Kafka consumer and mail service logic
├── gradle/
│   └── wrapper/          # Gradle wrapper scripts
```

## Prerequisites

- Java 17+
- Kafka broker running locally or remotely
- SMTP server credentials (host, port, username, password)

## Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/tahakara/ulak.git
   cd ulak
   ```

2. Configure environment variables in `.env`:
   ```
   SMTP_HOST=smtp.example.com
   SMTP_PORT=587
   SMTP_USER=your_username
   SMTP_PASS=your_password
   KAFKA_BOOTSTRAP_SERVERS=localhost:9092
   KAFKA_TOPIC=mail-topic
   ```

3. Build the project:
   ```bash
   ./gradlew build
   ```

## Usage

Start the Kafka consumer to listen for mail dispatch events:

```bash
java -jar build/libs/ulak.jar
```

Publish a message to the configured Kafka topic with the following structure:

```json
{
    "from": "offers@store.com",
    "to": ["shopper@example.com"],
    "cc": [],
    "bcc": [],
    "subject": "Special Discount",
    "text": "Enjoy your discount coupon.",
    "html": null,
    "attachments": [
      {
        "fileName": "coupon.png",
        "content": "BASE64_ENCODED_STRING",
        "contentType": "image/png"
      }
    ],
    "headers": {
      "X-Campaign": "Spring2025"
    },
    "replyTo": null,
    "messageId": "<msg9@store.com>",
    "inReplyTo": null,
    "references": []
  }
```

## Workflow

The service follows a simple producer-consumer workflow:

1. **Producer** publishes a JSON-formatted mail payload to the Kafka topic.
2. **Consumer** (Ulak) listens to the topic and parses incoming messages.
3. **Mail Service** constructs and sends the email using SMTP credentials.
4. **Logging** captures success or failure for each dispatch attempt.

This design ensures loose coupling between mail generation and delivery, making it ideal for microservices and event-driven architectures.

## Extending Ulak

Future enhancements may include:

- Retry logic with exponential backoff
- HTML templating support
- Dead-letter queue integration
- Metrics and health endpoints

## Contributing

Contributions are welcome. Please fork the repository and submit a pull request with clear commit messages and test coverage.

## License

This project is currently unlicensed. Please contact the repository owner for usage terms.
