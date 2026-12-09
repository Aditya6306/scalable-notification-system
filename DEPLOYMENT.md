# Local and deployment setup

Java 21, Maven, MySQL, Kafka and Redis-compatible server required. Copy .env.example values into your existing .env; never commit credentials. Generate a random API key of at least 32 characters. Configure tenant:key pairs separated by commas. Use X-API-Key for every API request. Use tenant local to access legacy rows. Redis is fail-closed. Start infrastructure before running mvn clean package or mvn spring-boot:run.

POST /api/v1/notifications accepts requestKey and scheduledAt (server local ISO date-time). POST /api/v1/notifications/bulk accepts 1–100 requests; partial acceptance is possible. GET /api/v1/notifications/{id} returns tenant-scoped status. POST /api/v1/notifications/{id}/retry retries eligible failed notifications. Only email is enabled.

Prometheus: use monitoring/prometheus.yml with native Prometheus; management endpoints bind to loopback port 8081. Grafana can use Prometheus at localhost:9090 (choose another port because local Kafka uses 9092). Run load-test/smoke.ps1 with -ApiKey to check request throttling without sending email.

Deploy the packaged jar with external MySQL, Kafka, Redis and SMTP credentials. Use TLS, private infrastructure, database backups, schema migrations and stable dependency versions before public deployment. No production deployment or throughput benchmark has been performed. Scheduled delivery uses database workers; stale deliveries are marked uncertain and sent to DLQ for manual review, not blindly resent. At-least-once delivery and duplicate external sends remain possible. Bulk quotas count HTTP requests, not individual notifications.
