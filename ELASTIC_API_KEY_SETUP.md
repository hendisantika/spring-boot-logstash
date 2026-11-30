# How to Create Elasticsearch API Key for Log Shipping

This guide shows how to create an API Key in Elastic Cloud for secure log shipping from your Spring Boot application.

## Why Use API Keys?

API Keys are more secure than username/password because:
- They can be scoped with specific permissions
- They can be revoked without changing passwords
- They don't expose user credentials
- They're easier to rotate

## Step 1: Access Kibana

1. Log in to your [Elastic Cloud Console](https://cloud.elastic.co/)
2. Navigate to your deployment
3. Click **"Kibana"** to open Kibana

## Step 2: Create API Key in Kibana

### Method 1: Via Kibana UI (Recommended)

1. In Kibana, open the menu (☰) and go to:
   - **Stack Management** → **Security** → **API Keys**

2. Click **"Create API key"** button

3. Fill in the API Key details:
   - **Name**: `spring-boot-logs-shipper` (or any descriptive name)
   - **Expiration**: Choose expiration (e.g., 90 days, 1 year, or no expiration)

4. Set **Role Descriptors** (JSON) to grant write permissions:

```json
{
  "logs_writer": {
    "cluster": ["monitor"],
    "indices": [
      {
        "names": ["spring-boot-logs*"],
        "privileges": ["create_index", "write", "auto_configure"]
      }
    ]
  }
}
```

5. Click **"Create API key"**

6. **IMPORTANT**: Copy the API Key immediately! It will look like this:
   ```
   VnVhQ2ZHY0JDZGJrUW0tZTVhT3g6dWkybHAyYXhUTm1zeWFrdzl0dk5udw==
   ```
   This is already base64-encoded and ready to use!

### Method 2: Via Dev Tools Console

1. In Kibana, go to **Dev Tools** (or **Management** → **Dev Tools**)

2. Run this command:

```json
POST /_security/api_key
{
  "name": "spring-boot-logs-shipper",
  "expiration": "90d",
  "role_descriptors": {
    "logs_writer": {
      "cluster": ["monitor"],
      "indices": [
        {
          "names": ["spring-boot-logs*"],
          "privileges": ["create_index", "write", "auto_configure"]
        }
      ]
    }
  }
}
```

3. The response will contain:
```json
{
  "id": "VuaCfGcBCdbkQm-e5aOx",
  "name": "spring-boot-logs-shipper",
  "api_key": "ui2lp2axTNmsyakw9tvNnw",
  "encoded": "VnVhQ2ZHY0JDZGJrUW0tZTVhT3g6dWkybHAyYXhUTm1zeWFrdzl0dk5udw=="
}
```

4. Use the **`encoded`** value in your application!

## Step 3: Configure Your Application

### Update application.properties

Replace the API key value:

```properties
elasticsearch.url=https://your-deployment.es.region.cloud-provider.elastic-cloud.com:443
elasticsearch.api-key=VnVhQ2ZHY0JDZGJrUW0tZTVhT3g6dWkybHAyYXhUTm1zeWFrdzl0dk5udw==
elasticsearch.index=spring-boot-logs
```

### Or Use Environment Variables (Recommended for Production)

```bash
export ELASTICSEARCH_URL=https://your-deployment.es.region.cloud-provider.elastic-cloud.com:443
export ELASTICSEARCH_API_KEY=VnVhQ2ZHY0JDZGJrUW0tZTVhT3g6dWkybHAyYXhUTm1zeWFrdzl0dk5udw==
export ELASTICSEARCH_INDEX=spring-boot-logs
```

Then run:
```bash
mvn spring-boot:run
```

## Step 4: Test the Connection

1. Start your application:
   ```bash
   mvn spring-boot:run
   ```

2. Generate test logs:
   ```bash
   curl "http://localhost:8080/api/logs/info?message=Testing+API+Key+Auth"
   ```

3. Verify in Kibana:
   - Go to **Discover**
   - Create index pattern: `spring-boot-logs*`
   - You should see your logs!

## Managing API Keys

### List All API Keys

In Kibana Dev Tools:
```json
GET /_security/api_key
```

### Get Specific API Key Info

```json
GET /_security/api_key?id=VuaCfGcBCdbkQm-e5aOx
```

### Delete/Revoke API Key

In Kibana:
- Go to **Stack Management** → **Security** → **API Keys**
- Find your key and click **Delete**

Or via Dev Tools:
```json
DELETE /_security/api_key
{
  "ids": ["VuaCfGcBCdbkQm-e5aOx"]
}
```

## Troubleshooting

### Error: "security_exception" or "authentication failed"

- Verify the API key is correctly copied (no extra spaces)
- Check if the API key has expired
- Ensure the role descriptors grant write permissions to your index

### Error: "index_not_found_exception"

- This is normal on first run
- The API key needs `create_index` permission (included in the setup above)
- The index will be created automatically on the first log entry

### Check API Key Permissions

```json
GET /_security/user/_has_privileges
{
  "index": [
    {
      "names": ["spring-boot-logs*"],
      "privileges": ["create_index", "write"]
    }
  ]
}
```

## Security Best Practices

1. **Use Environment Variables**: Never commit API keys to version control
2. **Set Expiration**: Use reasonable expiration times (30-90 days)
3. **Least Privilege**: Only grant necessary permissions
4. **Rotate Regularly**: Create new API keys periodically
5. **Monitor Usage**: Check API key usage in Kibana
6. **Revoke Unused Keys**: Delete API keys that are no longer needed

## Alternative: Using Username/Password

If you prefer username/password authentication, uncomment these lines in `application.properties`:

```properties
#elasticsearch.url=https://your-deployment.es.region.cloud-provider.elastic-cloud.com:443
#elasticsearch.username=your-username
#elasticsearch.password=your-password
#elasticsearch.index=spring-boot-logs
```

And comment out the API key configuration.

## Need Help?

- [Elasticsearch API Keys Documentation](https://www.elastic.co/guide/en/elasticsearch/reference/current/security-api-create-api-key.html)
- [Elastic Cloud Security](https://www.elastic.co/guide/en/cloud/current/ec-security.html)
