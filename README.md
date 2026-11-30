# Spring Boot Elasticsearch Integration with Elastic Cloud

This project demonstrates how to integrate a Spring Boot application with Elastic Cloud for centralized log management and monitoring.

## Features

- **Dual log shipping methods:**
  - **Elasticsearch HTTP Appender** (default) - Direct log shipping to Elasticsearch via HTTPS
  - **Logstash TCP Appender** (optional) - For deployments with Logstash enabled
- Structured JSON logging
- Asynchronous log shipping to Elastic Cloud
- MDC (Mapped Diagnostic Context) support for trace IDs and user tracking
- REST API endpoints for testing different log levels
- Console and remote dual appenders
- SSL/TLS support for secure log transmission

## Prerequisites

- Java 25 or higher
- Maven 3.6+
- Elastic Cloud account
- Elasticsearch credentials from your deployment

## Elastic Cloud Setup

### 1. Get Your Elasticsearch Credentials

1. Log in to your [Elastic Cloud Console](https://cloud.elastic.co/)
2. Navigate to your deployment
3. Click on "Endpoints" and note:
   - **Elasticsearch endpoint**: `https://your-deployment-id.region.cloud-provider.elastic-cloud.com:443`
   - **Username**: Usually `elastic`
   - **Password**: Your deployment password (saved during deployment creation)

### 2. Reset Your Password (if needed)

If you don't have your password:
1. Go to your deployment in Elastic Cloud Console
2. Click "Security" → "Reset password"
3. Save the new password securely

## Project Configuration

### Option 1: Elasticsearch HTTP Appender (Default - Recommended)

This is the default configuration that works with all Elastic Cloud deployments.

#### 1. Update Application Properties

Edit `src/main/resources/application.properties`:

```properties
# Replace with your actual Elastic Cloud credentials
elasticsearch.url=https://your-deployment-id.region.provider.elastic-cloud.com:443
elasticsearch.username=elastic
elasticsearch.password=your-password-here
elasticsearch.index=spring-boot-logs
```

**Using Environment Variables (Recommended for production):**
```bash
export ELASTICSEARCH_URL=https://your-deployment.elastic-cloud.com:443
export ELASTICSEARCH_USERNAME=elastic
export ELASTICSEARCH_PASSWORD=your-secure-password
export ELASTICSEARCH_INDEX=spring-boot-logs
```

Then run:
```bash
mvn spring-boot:run
```

### Option 2: Logstash TCP Appender (Optional)

If your Elastic Cloud deployment has Logstash enabled with TCP input:

#### 1. Update logback-spring.xml

Comment out the Elasticsearch appender and uncomment the Logstash appender section in `src/main/resources/logback-spring.xml`.

#### 2. Update Application Properties

```properties
logstash.host=your-deployment.logstash.elastic-cloud.com
logstash.port=5044
```

**Note:** Most Elastic Cloud deployments don't expose Logstash TCP endpoints by default. If you see connection errors, use the Elasticsearch HTTP appender instead (Option 1).

## Building and Running

### 1. Build the project

```bash
mvn clean install
```

### 2. Run the application

```bash
mvn spring-boot:run
```

Or with environment variables:

```bash
ELASTICSEARCH_URL=https://your-deployment.elastic-cloud.com:443 \
ELASTICSEARCH_USERNAME=elastic \
ELASTICSEARCH_PASSWORD=your-password \
mvn spring-boot:run
```

### 3. Run as JAR

```bash
java -jar target/logstash-0.0.1-SNAPSHOT.jar
```

With command-line arguments:

```bash
java -jar target/logstash-0.0.1-SNAPSHOT.jar \
  --elasticsearch.url=https://your-deployment.elastic-cloud.com:443 \
  --elasticsearch.username=elastic \
  --elasticsearch.password=your-password \
  --elasticsearch.index=spring-boot-logs
```

## Testing the Integration

### Available Endpoints

The application provides several endpoints to test log generation:

1. **INFO level logs**
   ```bash
   curl http://localhost:8080/api/logs/info?message=Testing+INFO+logs
   ```

2. **DEBUG level logs**
   ```bash
   curl http://localhost:8080/api/logs/debug?message=Testing+DEBUG+logs
   ```

3. **WARN level logs**
   ```bash
   curl http://localhost:8080/api/logs/warn?message=Testing+WARNING+logs
   ```

4. **ERROR level logs**
   ```bash
   curl http://localhost:8080/api/logs/error?message=Testing+ERROR+logs
   ```

5. **Exception with stack trace**
   ```bash
   curl http://localhost:8080/api/logs/exception
   ```

6. **Logs with user context**
   ```bash
   curl http://localhost:8080/api/logs/user/user123?action=login
   ```

7. **Health check**
   ```bash
   curl http://localhost:8080/api/logs/health
   ```

## Verifying Logs in Elastic Cloud

### 1. Access Kibana

1. Go to your Elastic Cloud Console
2. Click "Kibana" to open Kibana dashboard
3. Navigate to "Discover"

### 2. Create Index Pattern

1. Go to "Management" → "Stack Management" → "Index Patterns"
2. Create a new index pattern: `spring-boot-logs-*`
3. Select `@timestamp` as the time field

### 3. View Logs

1. Go to "Discover"
2. Select your index pattern
3. You should see logs with fields like:
   - `message`: Your log message
   - `level`: Log level (INFO, DEBUG, WARN, ERROR)
   - `app_name`: spring-boot-logstash
   - `traceId`: Request trace ID
   - `userId`: User ID (if available)
   - `logger_name`: Java logger name
   - `thread_name`: Thread name
   - `@timestamp`: Log timestamp

### 4. Create Visualizations

Create dashboards to visualize:
- Log levels over time
- Error rates
- User activity
- Application performance

## Log Format

Logs are sent to Elastic Cloud in JSON format with the following structure:

```json
{
  "@timestamp": "2025-10-10T10:30:45.123Z",
  "message": "INFO log test: Testing INFO logs",
  "level": "INFO",
  "level_value": 20000,
  "logger_name": "id.my.hendisantika.logstash.controller.LogTestController",
  "thread_name": "http-nio-8080-exec-1",
  "app_name": "spring-boot-logstash",
  "traceId": "550e8400-e29b-41d4-a716-446655440000",
  "userId": "user123",
  "stack_trace": "..."
}
```

## Troubleshooting

### Logs not appearing in Elastic Cloud

1. **Check Elasticsearch connectivity**
   ```bash
   curl -u elastic:your-password https://your-deployment.elastic-cloud.com:443
   ```

2. **Verify credentials**
   - Ensure `elasticsearch.username` and `elasticsearch.password` are correct
   - Try resetting the password in Elastic Cloud Console

3. **Check application logs**
   - Look for connection errors or authentication failures in console output
   - Verify `elasticsearch.url` format: `https://host:443`

4. **Network/Firewall issues**
   - Ensure outbound HTTPS connections (port 443) are allowed
   - Check if corporate firewall is blocking Elastic Cloud

5. **Check index creation**
   In Kibana Dev Tools:
   ```
   GET /spring-boot-logs-*/_search
   {
     "size": 10,
     "sort": [{ "@timestamp": "desc" }]
   }
   ```

### Authentication Errors

If you see `401 Unauthorized` errors:
- Verify username/password are correct
- Check if the user has permissions to write to indices
- Try using the `elastic` superuser account

### Connection Timeout

If connections timeout:
- Verify the Elasticsearch URL includes `https://`
- Check the port is 443 (or your deployment's custom port)
- Ensure no proxy is interfering with the connection

### High Memory Usage

Adjust the async appender queue size in `logback-spring.xml`:

```xml
<appender name="ASYNC_ELASTICSEARCH" class="ch.qos.logback.classic.AsyncAppender">
    <queueSize>256</queueSize>  <!-- Reduce from 512 -->
    <discardingThreshold>0</discardingThreshold>
</appender>
```

### Logstash TCP Connection Issues (If using Option 2)

If you're using the Logstash TCP appender and see connection errors:
- Most Elastic Cloud deployments **don't** expose Logstash TCP endpoints
- Switch to Elasticsearch HTTP appender (Option 1)
- Or check if your deployment has Logstash enabled

## Production Considerations

1. **Security**
   - Use SSL/TLS with proper certificate validation
   - Store credentials securely (environment variables, secrets management)
   - Don't commit sensitive data to version control

2. **Performance**
   - Use async appender (already configured)
   - Adjust queue size based on log volume
   - Monitor application memory usage

3. **Reliability**
   - Configure appropriate reconnection delays
   - Set up alerts for log shipping failures
   - Monitor Logstash health

4. **Log Retention**
   - Configure index lifecycle policies in Elasticsearch
   - Set up appropriate retention periods
   - Consider log volume and storage costs

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── id/my/hendisantika/logstash/
│   │       ├── SpringBootLogstashApplication.java
│   │       └── controller/
│   │           └── LogTestController.java
│   └── resources/
│       ├── application.properties
│       └── logback-spring.xml
└── test/
    └── java/
        └── id/my/hendisantika/logstash/
            └── SpringBootLogstashApplicationTests.java
```

## Dependencies

- **Spring Boot 3.5.6**: Framework
- **Logstash Logback Encoder 8.0**: JSON encoding
- **Elasticsearch Appender 1.6**: HTTP-based log shipping to Elasticsearch
- **Spring Boot Starter Web**: REST API support
- **Lombok**: Boilerplate code reduction

## License

This project is provided as-is for demonstration purposes.

## Support

For issues with:
- **Elastic Cloud**: Check [Elastic Cloud documentation](https://www.elastic.co/guide/en/cloud/current/index.html)
- **Logstash Encoder**: Check [logstash-logback-encoder](https://github.com/logfellow/logstash-logback-encoder)
- **Spring Boot**: Check [Spring Boot documentation](https://spring.io/projects/spring-boot)

## Author

Hendi Santika
