# MySQL Database Integration

## Database Setup

The bot now uses MySQL to store and manage configurations dynamically.

### Connection Details
- **Host**: 10.10.10.60:12206
- **Database**: nlg
- **Username**: nlg
- **Password**: nlg

You can override these with environment variables:
- `MYSQLDB_URI`
- `MYSQLDB_USERNAME`
- `MYSQLDB_PASSWORD`

### Configuration Table: `bot_config`

All bot settings are stored in the `bot_config` table:

| Column | Type | Description |
|--------|------|-------------|
| id | BIGSERIAL | Primary key |
| config_name | VARCHAR(255) | Unique configuration name |
| target_url | VARCHAR(500) | Target website URL |
| target_domain | VARCHAR(255) | Domain to search for |
| threads | INTEGER | Number of concurrent threads |
| delay_min | INTEGER | Minimum delay between visits (seconds) |
| delay_max | INTEGER | Maximum delay between visits (seconds) |
| use_google_search | BOOLEAN | Enable Google search simulation |
| search_percentage | INTEGER | Percentage of visits via Google (0-100) |
| headless | BOOLEAN | Run browser in headless mode |
| search_query | VARCHAR(500) | Google search query |
| scroll_times | INTEGER | Number of scroll actions per visit |
| click_links | INTEGER | Number of links to click per visit |
| active | BOOLEAN | Active configuration (only one can be active) |

## REST API Endpoints

### Get All Configurations
```bash
GET http://localhost:8080/api/config
```

### Get Active Configuration
```bash
GET http://localhost:8080/api/config/active
```

### Get Configuration by ID
```bash
GET http://localhost:8080/api/config/{id}
```

### Create New Configuration
```bash
POST http://localhost:8080/api/config
Content-Type: application/json

{
  "configName": "my-config",
  "targetUrl": "https://www.example.com",
  "targetDomain": "example.com",
  "threads": 1,
  "delayMin": 30,
  "delayMax": 60,
  "useGoogleSearch": true,
  "searchPercentage": 30,
  "headless": true,
  "searchQuery": "example search query",
  "scrollTimes": 3,
  "clickLinks": 2
}
```

### Update Configuration
```bash
PUT http://localhost:8080/api/config/{id}
Content-Type: application/json

{
  "configName": "updated-config",
  "targetUrl": "https://www.new-site.com",
  ...
}
```

### Activate Configuration
```bash
PUT http://localhost:8080/api/config/{id}/activate
```
This will:
1. Deactivate all other configurations
2. Activate the specified configuration
3. Reload the bot with new settings (within 10 seconds)

### Delete Configuration
```bash
DELETE http://localhost:8080/api/config/{id}
```
Note: Cannot delete active configuration

## How It Works

1. **On Startup**: Bot loads the active configuration from database
2. **Auto-Reload**: Configuration is reloaded every 10 seconds
3. **Live Updates**: Change settings via API, bot picks them up automatically
4. **No Restart Needed**: Update config in database, bot adapts within 10 seconds

## Example Usage

### Change target website:
```bash
# Update the active config
curl -X PUT http://localhost:8080/api/config/1 \
  -H "Content-Type: application/json" \
  -d '{
    "configName": "default",
    "targetUrl": "https://www.new-website.com",
    "targetDomain": "new-website.com",
    "threads": 2,
    "delayMin": 20,
    "delayMax": 40,
    "useGoogleSearch": true,
    "searchPercentage": 50,
    "headless": true,
    "searchQuery": "new search query",
    "scrollTimes": 5,
    "clickLinks": 3
  }'
```

### Direct Database Update:
```sql
-- Update configuration directly in PostgreSQL
UPDATE bot_config 
SET threads = 3, 
    delay_min = 60, 
    delay_max = 120,
    search_percentage = 20
WHERE active = true;

-- Bot will pick up changes within 10 seconds
```

## Migration

The initial migration creates the table and inserts default configuration:
- File: `src/main/resources/db/migration/V1__create_bot_config_table.sql`
- Default config matches your original `application.yml` settings
- Flyway automatically runs migrations on startup

## Benefits

✅ **No Code Changes**: Update bot behavior without redeploying  
✅ **Multiple Configs**: Store different configurations, switch between them  
✅ **Live Reload**: Changes apply within 10 seconds  
✅ **API Control**: Manage via REST API or direct SQL  
✅ **Version Control**: Track configuration changes in database
