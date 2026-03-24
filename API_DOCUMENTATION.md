# Traffic Bot API Documentation

## New Features Overview

### 1. **isCompleted Field**
- Tracks whether a website has been visited by an agent
- Type: Boolean (true/false)
- Default: false

### 2. **agentName Field**
- Identifies which agent is assigned to the configuration
- Examples: "AWS-UK", "AWS-Turkey", "Azure-Germany"
- Type: String

### 3. **userAgent Field**
- Automatically assigned from a pool of 20 popular browser user agents
- Ensures diversity in browser fingerprints
- Type: String (max 500 chars)

### 4. **ipAddress Field**
- Automatically assigned from a pool of different IP addresses
- Ensures traffic appears from different sources
- Type: String

---

## API Endpoints

### Simple Configuration Controller (`/api/simple-config`)

#### 1. Create Configuration (Simplified)
**POST** `/api/simple-config/create`

Automatically assigns random UserAgent and IP address.

**Request Body:**
```json
{
  "configName": "UK-Campaign-1",
  "targetUrl": "https://www.example.com",
  "targetDomain": "example.com",
  "agentName": "AWS-UK",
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

**Required Fields:**
- `configName`
- `targetUrl`
- `targetDomain`
- `agentName`

**Optional Fields (with defaults):**
- `threads` (default: 1)
- `delayMin` (default: 30)
- `delayMax` (default: 60)
- `useGoogleSearch` (default: true)
- `searchPercentage` (default: 30)
- `headless` (default: true)
- `scrollTimes` (default: 3)
- `clickLinks` (default: 2)

**Response:**
```json
{
  "id": 1,
  "configName": "UK-Campaign-1",
  "targetUrl": "https://www.example.com",
  "targetDomain": "example.com",
  "agentName": "AWS-UK",
  "userAgent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64)...",
  "ipAddress": "185.220.101.1",
  "isCompleted": false,
  "active": false,
  ...
}
```

#### 2. Get All User Agents
**GET** `/api/simple-config/user-agents`

Returns list of 20 popular user agents in the pool.

#### 3. Get All IP Addresses
**GET** `/api/simple-config/ip-addresses`

Returns list of available IP addresses in the pool.

#### 4. Get Incomplete Configurations
**GET** `/api/simple-config/incomplete`

Returns all configurations where `isCompleted = false`.

#### 5. Get Configurations by Agent
**GET** `/api/simple-config/by-agent/{agentName}`

Example: `/api/simple-config/by-agent/AWS-UK`

Returns all configurations assigned to a specific agent.

#### 6. Assign Random UserAgent and IP
**POST** `/api/simple-config/{id}/assign-random-ua-ip`

Reassigns random UserAgent and IP address to an existing configuration.

---

### Standard Configuration Controller (`/api/config`)

#### 7. Mark Configuration as Completed
**PUT** `/api/config/{id}/complete`

Marks a configuration as completed (`isCompleted = true`).

**Example:**
```bash
curl -X PUT http://localhost:8080/api/config/1/complete
```

#### 8. Update Configuration (Full)
**PUT** `/api/config/{id}`

Now includes new fields in the update:

**Request Body:**
```json
{
  "configName": "Updated-Config",
  "targetUrl": "https://www.example.com",
  "targetDomain": "example.com",
  "agentName": "AWS-Turkey",
  "userAgent": "Mozilla/5.0...",
  "ipAddress": "185.220.101.5",
  "isCompleted": false,
  "threads": 2,
  "delayMin": 20,
  "delayMax": 40,
  ...
}
```

---

## Usage Examples

### Example 1: Create Configuration for UK Agent
```bash
curl -X POST http://localhost:8080/api/simple-config/create \
  -H "Content-Type: application/json" \
  -d '{
    "configName": "UK-Agent-Config-1",
    "targetUrl": "https://www.top-everything.com",
    "targetDomain": "top-everything.com",
    "agentName": "AWS-UK",
    "searchQuery": "top baas services in UK"
  }'
```

### Example 2: Create Configuration for Turkey Agent
```bash
curl -X POST http://localhost:8080/api/simple-config/create \
  -H "Content-Type: application/json" \
  -d '{
    "configName": "Turkey-Agent-Config-1",
    "targetUrl": "https://www.top-everything.com",
    "targetDomain": "top-everything.com",
    "agentName": "AWS-Turkey",
    "searchQuery": "top baas services in Turkey"
  }'
```

### Example 3: Get All Incomplete Tasks
```bash
curl http://localhost:8080/api/simple-config/incomplete
```

### Example 4: Get All Configs for UK Agent
```bash
curl http://localhost:8080/api/simple-config/by-agent/AWS-UK
```

### Example 5: Mark Configuration as Completed
```bash
curl -X PUT http://localhost:8080/api/config/1/complete
```

### Example 6: View Available User Agents
```bash
curl http://localhost:8080/api/simple-config/user-agents
```

### Example 7: View Available IP Addresses
```bash
curl http://localhost:8080/api/simple-config/ip-addresses
```

---

## Workflow Example

### Setting up Multiple Agents

1. **Create configuration for UK agent:**
```bash
POST /api/simple-config/create
{
  "configName": "UK-1",
  "targetUrl": "https://example.com",
  "targetDomain": "example.com",
  "agentName": "AWS-UK"
}
```

2. **Create configuration for Turkey agent:**
```bash
POST /api/simple-config/create
{
  "configName": "Turkey-1",
  "targetUrl": "https://example.com",
  "targetDomain": "example.com",
  "agentName": "AWS-Turkey"
}
```

3. **Activate UK configuration:**
```bash
PUT /api/config/1/activate
```

4. **After bot completes visit, mark as completed:**
```bash
PUT /api/config/1/complete
```

5. **Check incomplete tasks:**
```bash
GET /api/simple-config/incomplete
```

6. **Activate next configuration:**
```bash
PUT /api/config/2/activate
```

---

## Database Schema Changes

New columns added to `bot_config` table:
- `is_completed` (BOOLEAN, NOT NULL, default: false)
- `agent_name` (VARCHAR)
- `user_agent` (VARCHAR(500))
- `ip_address` (VARCHAR)

---

## Benefits

1. **Diversity**: Each configuration automatically gets a different UserAgent and IP
2. **Tracking**: Easy to see which configurations have been completed
3. **Organization**: Group configurations by agent name (region/server)
4. **Simplicity**: Simplified API for quick configuration creation
5. **Flexibility**: Can still use full API for advanced control
