# AI Analytics Integration Setup

## Overview
This document describes the Google Analytics 4 (GA4) integration for tracking AI traffic referrals from ChatGPT, Perplexity, Copilot, and Gemini.

## Configuration

### 1. Service Account Credentials
The credentials file `ga4-service-account.json` is already configured in the project root with the following properties:
- **Project ID**: perfect-operand-424111-t7
- **Property ID**: 518776783
- **Service Account Email**: a4-api-reader@perfect-operand-424111-t7.iam.gserviceaccount.com

### 2. Environment Variables
Configure these in your `application.yml` or as environment variables:

```yaml
google:
  analytics:
    property-id: ${GA4_PROPERTY_ID:518776783}
    credentials-path: ${GA4_CREDENTIALS_PATH:./ga4-service-account.json}
```

## API Endpoints

### Base URL
```
http://localhost:8080/api/analytics
```

### 1. Users Per Week
**Endpoint**: `GET /users-per-week`

**Parameters**:
- `startDate` (optional): Default `7daysAgo`
- `endDate` (optional): Default `today`

**Response**:
```json
{
  "data": [
    {
      "date": "20240218",
      "sessions": 150,
      "totalUsers": 120
    }
  ],
  "dateRange": "7daysAgo to today",
  "totalSessions": 1050,
  "metricType": "USERS_PER_WEEK"
}
```

### 2. AI Referrals
**Endpoint**: `GET /ai-referrals`

**Parameters**:
- `startDate` (optional): Default `30daysAgo`
- `endDate` (optional): Default `today`

**Description**: Get total sessions from AI sources (ChatGPT, Perplexity, Copilot, Gemini)

**Response**:
```json
{
  "data": [
    {
      "source": "chatgpt.com",
      "sessions": 450
    },
    {
      "source": "perplexity.ai",
      "sessions": 120
    },
    {
      "source": "copilot.microsoft.com",
      "sessions": 85
    },
    {
      "source": "gemini.com",
      "sessions": 45
    }
  ],
  "dateRange": "30daysAgo to today",
  "totalSessions": 700,
  "metricType": "AI_REFERRALS"
}
```

### 3. AI Traffic by Source and Page
**Endpoint**: `GET /ai-traffic-by-source-and-page`

**Parameters**:
- `startDate` (optional): Default `30daysAgo`
- `endDate` (optional): Default `today`

**Description**: Get traffic breakdown by AI source and landing page

**Response**:
```json
{
  "data": [
    {
      "source": "chatgpt.com",
      "pagePath": "/products",
      "sessions": 250
    },
    {
      "source": "chatgpt.com",
      "pagePath": "/pricing",
      "sessions": 200
    }
  ],
  "dateRange": "30daysAgo to today",
  "totalSessions": 700,
  "metricType": "AI_TRAFFIC_BY_SOURCE_AND_PAGE"
}
```

### 4. AI Total Sessions
**Endpoint**: `GET /ai-total-sessions`

**Parameters**:
- `startDate` (optional): Default `30daysAgo`
- `endDate` (optional): Default `today`

**Description**: Get total count of sessions from all AI sources

**Response**:
```json
{
  "totalAISessions": 700,
  "dateRange": "30daysAgo to today",
  "aiSources": ["chatgpt.com", "perplexity.ai", "copilot.microsoft.com", "gemini.com"]
}
```

### 5. AI Landing Pages
**Endpoint**: `GET /ai-landing-pages`

**Parameters**:
- `startDate` (optional): Default `30daysAgo`
- `endDate` (optional): Default `today`
- `source` (optional): Default `chatgpt.com`

**Description**: Get pages where users land after clicking from AI sources

**Response**:
```json
{
  "data": [
    {
      "pagePath": "/",
      "sessions": 200
    },
    {
      "pagePath": "/products",
      "sessions": 180
    },
    {
      "pagePath": "/blog/ai-integration",
      "sessions": 120
    }
  ],
  "dateRange": "30daysAgo to today",
  "totalSessions": 500,
  "metricType": "AI_LANDING_PAGES_FROM_CHATGPT.COM"
}
```

### 6. ChatGPT Traffic (Legacy)
**Endpoint**: `GET /chatgpt-traffic`

**Parameters**:
- `startDate` (optional): Default `30daysAgo`
- `endDate` (optional): Default `today`

**Description**: Get traffic specifically from ChatGPT

### 7. Traffic by Source (Generic)
**Endpoint**: `GET /traffic`

**Parameters**:
- `startDate` (optional): Default `30daysAgo`
- `endDate` (optional): Default `today`
- `source` (optional): Traffic source filter

## Token Management

### Automated Token Refresh
The `TokenRefreshService` automatically manages Google OAuth tokens:

- **Refresh Interval**: 45 minutes
- **Automatic Refresh**: Scheduled task runs every 45 minutes
- **On-Demand Refresh**: Credentials are refreshed when accessed if interval has passed

### Features
- Caches credentials to avoid unnecessary API calls
- Automatically refreshes tokens before expiration
- Handles credential loading from service account JSON
- Thread-safe credential management using `AtomicReference`

## Example Usage

### cURL Examples

#### Get AI Referrals (Last 30 Days)
```bash
curl -X GET "http://localhost:8080/api/analytics/ai-referrals?startDate=30daysAgo&endDate=today"
```

#### Get Users Per Week
```bash
curl -X GET "http://localhost:8080/api/analytics/users-per-week?startDate=7daysAgo&endDate=today"
```

#### Get AI Landing Pages from ChatGPT
```bash
curl -X GET "http://localhost:8080/api/analytics/ai-landing-pages?startDate=30daysAgo&endDate=today&source=chatgpt.com"
```

#### Get Total AI Sessions
```bash
curl -X GET "http://localhost:8080/api/analytics/ai-total-sessions?startDate=30daysAgo&endDate=today"
```

## Supported AI Sources
- `chatgpt.com` - OpenAI ChatGPT
- `perplexity.ai` - Perplexity AI
- `copilot.microsoft.com` - Microsoft Copilot
- `gemini.com` - Google Gemini

## Error Handling
All endpoints return HTTP 500 if an error occurs during API communication with Google Analytics. Check server logs for detailed error messages.

## Architecture

### Components
1. **GoogleAnalyticsController**: REST endpoints for analytics data
2. **GoogleAnalyticsService**: Core business logic for GA4 API calls
3. **TokenRefreshService**: Automated OAuth token management
4. **AITrafficMetricsResponse**: DTO for analytics responses

### Data Flow
```
HTTP Request 
  → GoogleAnalyticsController 
  → GoogleAnalyticsService 
  → TokenRefreshService (auto-refresh tokens)
  → BetaAnalyticsDataClient (GA4 API)
  → Parse Response 
  → Return JSON
```

## Troubleshooting

### Credentials Not Found
- Ensure `ga4-service-account.json` exists in the project root
- Check `GA4_CREDENTIALS_PATH` environment variable

### Authentication Errors
- Verify service account has `Analytics Viewer` role in GA4 property
- Check that property ID matches your GA4 property

### No Data Returned
- Verify date range has data in GA4
- Check that traffic sources are correctly configured in GA4
- Ensure filters match actual traffic source values

## Next Steps
1. Deploy the application
2. Test endpoints with sample date ranges
3. Integrate with frontend dashboard
4. Set up monitoring and alerting for API health
