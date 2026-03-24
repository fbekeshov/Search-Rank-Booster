# Simple Bot API Guide

## Overview
This API has **2 simple endpoints**: one to create a config, one to launch the bot.

---

## Endpoint 1: Create Configuration

**POST** `/api/job/create`

Creates a new bot configuration and stores it in the database. Automatically assigns a random UserAgent and IP address from the database pool.

### Request Body (JSON)
```json
{
  "configName": "UK-Agent-1",
  "targetUrl": "https://www.top-everything.com",
  "targetDomain": "top-everything.com",
  "agentName": "AWS-UK"
}
```

**Required Fields:**
- `configName` - Unique name for this configuration
- `targetUrl` - The website URL to visit
- `targetDomain` - The domain name
- `agentName` - Agent identifier (e.g., "AWS-UK", "AWS-Turkey")

**Optional Fields (with defaults):**
- `threads` (default: 1)
- `delayMin` (default: 30 seconds)
- `delayMax` (default: 60 seconds)
- `useGoogleSearch` (default: true)
- `searchPercentage` (default: 30)
- `headless` (default: true)
- `searchQuery` (default: null)
- `scrollTimes` (default: 3)
- `clickLinks` (default: 2)

### Response
```json
{
  "id": 1,
  "configName": "UK-Agent-1",
  "targetUrl": "https://www.top-everything.com",
  "targetDomain": "top-everything.com",
  "agentName": "AWS-UK",
  "userAgent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64)...",
  "ipAddress": "185.220.101.1",
  "isCompleted": false,
  "active": false,
  ...
}
```

### Example (curl)
```bash
curl -X POST http://localhost:8080/api/job/create \
  -H "Content-Type: application/json" \
  -d '{
    "configName": "UK-Agent-1",
    "targetUrl": "https://www.top-everything.com",
    "targetDomain": "top-everything.com",
    "agentName": "AWS-UK"
  }'
```

---

## Endpoint 2: Launch Bot

**POST** `/api/job/launch/{configId}`

Launches the bot with the specified configuration. The bot will:
1. Fetch the configuration from database
2. Visit the website using the configured settings
3. Automatically mark the config as completed (`isCompleted = true`)

### URL Parameter
- `configId` - The ID of the configuration to use (from the create response)

### Response
```json
{
  "message": "Bot job completed successfully",
  "configId": 1,
  "configName": "UK-Agent-1",
  "agentName": "AWS-UK",
  "isCompleted": true
}
```

### Example (curl)
```bash
curl -X POST http://localhost:8080/api/job/launch/1
```

---

## Complete Workflow Example

### Step 1: Create a config for UK agent
```bash
curl -X POST http://localhost:8080/api/job/create \
  -H "Content-Type: application/json" \
  -d '{
    "configName": "UK-Campaign-1",
    "targetUrl": "https://www.top-everything.com",
    "targetDomain": "top-everything.com",
    "agentName": "AWS-UK",
    "searchQuery": "top baas services in UK"
  }'
```

**Response:**
```json
{
  "id": 1,
  "configName": "UK-Campaign-1",
  "agentName": "AWS-UK",
  "isCompleted": false,
  ...
}
```

### Step 2: Launch the bot with that config
```bash
curl -X POST http://localhost:8080/api/job/launch/1
```

**Response:**
```json
{
  "message": "Bot job completed successfully",
  "configId": 1,
  "configName": "UK-Campaign-1",
  "agentName": "AWS-UK",
  "isCompleted": true
}
```

Done! The bot visited the website and marked the config as completed.

---

## Multiple Agents Example

### Create configs for different agents:

**UK Agent:**
```bash
curl -X POST http://localhost:8080/api/job/create \
  -H "Content-Type: application/json" \
  -d '{
    "configName": "UK-1",
    "targetUrl": "https://www.top-everything.com",
    "targetDomain": "top-everything.com",
    "agentName": "AWS-UK"
  }'
```

**Turkey Agent:**
```bash
curl -X POST http://localhost:8080/api/job/create \
  -H "Content-Type: application/json" \
  -d '{
    "configName": "Turkey-1",
    "targetUrl": "https://www.top-everything.com",
    "targetDomain": "top-everything.com",
    "agentName": "AWS-Turkey"
  }'
```

**Germany Agent:**
```bash
curl -X POST http://localhost:8080/api/job/create \
  -H "Content-Type: application/json" \
  -d '{
    "configName": "Germany-1",
    "targetUrl": "https://www.top-everything.com",
    "targetDomain": "top-everything.com",
    "agentName": "Azure-Germany"
  }'
```

### Launch each one:
```bash
curl -X POST http://localhost:8080/api/job/launch/1
curl -X POST http://localhost:8080/api/job/launch/2
curl -X POST http://localhost:8080/api/job/launch/3
```

---

## Where are IPs and UserAgents stored?

**Database Tables:**
- `user_agents` - Contains 20 popular browser user agents
- `ip_addresses` - Contains 20 different IP addresses

These are automatically populated when the application starts for the first time.

**Each time you create a config**, the system:
1. Randomly selects a UserAgent from the `user_agents` table
2. Randomly selects an IP from the `ip_addresses` table
3. Assigns them to your config
4. Stores everything in the `bot_config` table

**You can manage these pools** by directly inserting/updating records in the database:
```sql
-- Add a new user agent
INSERT INTO user_agents (user_agent, browser_name, active) 
VALUES ('Mozilla/5.0...', 'Chrome 121', true);

-- Add a new IP address
INSERT INTO ip_addresses (ip_address, location, active) 
VALUES ('192.168.1.1', 'US-East', true);

-- Deactivate an IP
UPDATE ip_addresses SET active = false WHERE ip_address = '185.220.101.1';
```

---

## Database Schema

### bot_config
- `id` - Primary key
- `config_name` - Unique config name
- `target_url` - Website to visit
- `target_domain` - Domain name
- `agent_name` - Agent identifier
- `user_agent` - Assigned user agent string
- `ip_address` - Assigned IP address
- `is_completed` - Boolean (false → true after visit)
- `active` - Boolean
- ... other config fields

### user_agents
- `id` - Primary key
- `user_agent` - User agent string
- `browser_name` - Browser description
- `active` - Boolean

### ip_addresses
- `id` - Primary key
- `ip_address` - IP address string
- `location` - Location description
- `active` - Boolean

---

## That's it!

Two endpoints:
1. **Create** - Make a config
2. **Launch** - Run the bot

Simple and clean.
