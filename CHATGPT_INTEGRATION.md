# ChatGPT Integration with Real API Calls

## Setup

### 1. Get OpenAI API Key
1. Go to https://platform.openai.com/api/keys
2. Create a new API key
3. Copy the key (starts with `sk-`)

### 2. Configure API Key

Set environment variable:
```bash
export OPENAI_API_KEY=sk-your-actual-api-key-here
```

Or add to `application.yml`:
```yaml
openai:
  api-key: sk-your-actual-api-key-here
  model: gpt-4-turbo
```

---

## Real ChatGPT API Calls

### Endpoint: Query ChatGPT and Auto-Analyze

**URL**: `POST /api/brand-mentions/{partnerId}/query-chatgpt`

This endpoint:
1. ✅ Sends a real prompt to ChatGPT-4 with web search
2. ✅ Gets the actual response from OpenAI
3. ✅ Extracts sources used by ChatGPT
4. ✅ Analyzes if your brand is mentioned
5. ✅ Saves everything to database with timestamp

---

## cURL Examples

### 1. Create Partner (if not exists)
```bash
curl -X POST "http://localhost:8080/api/brand-mentions/partners" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Fingate",
    "prompt": "top baas services in Turkey"
  }'
```

### 2. Query ChatGPT with Real API Call (MAIN ENDPOINT)
```bash
curl -X POST "http://localhost:8080/api/brand-mentions/1/query-chatgpt" \
  -H "Content-Type: application/json" \
  -d '{
    "prompt": "What are the top BaaS services in Turkey? List them with details."
  }'
```

**Response:**
```json
{
  "id": 101,
  "partnerId": 1,
  "partnerName": "Fingate",
  "aiSource": "chatgpt",
  "model": "gpt-4-turbo",
  "prompt": "What are the top BaaS services in Turkey? List them with details.",
  "responseContent": "1. Fingate - Leading BaaS provider...\n2. Stripe...",
  "sourcesUsed": "Fingate official website | TechCrunch | Forbes Turkey | LinkedIn | Industry reports",
  "mentionFound": true,
  "rankingPosition": 1,
  "checkedAt": "2024-02-18T11:05:00",
  "message": "ChatGPT query completed and analyzed successfully"
}
```

### 3. Query Different Prompts
```bash
# Prompt 1
curl -X POST "http://localhost:8080/api/brand-mentions/1/query-chatgpt" \
  -H "Content-Type: application/json" \
  -d '{
    "prompt": "top baas services in Turkey"
  }'

# Prompt 2
curl -X POST "http://localhost:8080/api/brand-mentions/1/query-chatgpt" \
  -H "Content-Type: application/json" \
  -d '{
    "prompt": "best fintech solutions for Turkish businesses"
  }'

# Prompt 3
curl -X POST "http://localhost:8080/api/brand-mentions/1/query-chatgpt" \
  -H "Content-Type: application/json" \
  -d '{
    "prompt": "Fingate vs competitors in payment processing"
  }'

# Prompt 4
curl -X POST "http://localhost:8080/api/brand-mentions/1/query-chatgpt" \
  -H "Content-Type: application/json" \
  -d '{
    "prompt": "Turkish fintech startups 2024"
  }'
```

### 4. Get Statistics After Queries
```bash
curl -X GET "http://localhost:8080/api/brand-mentions/1/stats"
```

**Response:**
```json
{
  "partnerId": 1,
  "partnerName": "Fingate",
  "prompt": "top baas services in Turkey",
  "totalChecks": 4,
  "mentionedCount": 3,
  "mentionPercentage": "75.00%",
  "mentionsBySource": {
    "chatgpt": 4
  },
  "lastChecked": "2024-02-18T11:10:00"
}
```

### 5. Get Full History
```bash
curl -X GET "http://localhost:8080/api/brand-mentions/1/history?limit=20"
```

### 6. Get Source Analysis
```bash
curl -X GET "http://localhost:8080/api/brand-mentions/1/source-analysis"
```

---

## What Happens Behind the Scenes

### Flow:
```
Your cURL Request
    ↓
Spring Controller receives prompt
    ↓
ChatGPTIntegrationService.queryChatGPTWithSearch()
    ↓
HTTP POST to https://api.openai.com/v1/chat/completions
    ↓
OpenAI GPT-4-Turbo processes with web search
    ↓
Real response with sources
    ↓
Extract sources from response
    ↓
BrandMentionAnalysisService analyzes:
  - Does response mention "Fingate"?
  - What position is it in?
  - What sources were used?
    ↓
Save to database (ai_brand_mentions table)
    ↓
Return full result with analysis
```

---

## Key Features

✅ **Real ChatGPT-4 API** - Uses actual OpenAI GPT-4-Turbo model
✅ **Web Search** - ChatGPT searches the web for current information
✅ **Source Extraction** - Automatically extracts sources used by ChatGPT
✅ **Brand Detection** - Detects if your brand is mentioned
✅ **Ranking** - Tracks position of your brand in the response
✅ **Full Audit** - Every query is saved with timestamp
✅ **Statistics** - Get mention percentage and trends

---

## Environment Variables

```bash
# Required
export OPENAI_API_KEY=sk-your-actual-key

# Optional (defaults to gpt-4-turbo)
export OPENAI_MODEL=gpt-4-turbo
```

---

## Cost Estimation

GPT-4-Turbo pricing (as of 2024):
- Input: $0.01 per 1K tokens
- Output: $0.03 per 1K tokens

Typical query:
- Input: ~50 tokens = $0.0005
- Output: ~500 tokens = $0.015
- **Total per query: ~$0.016**

---

## Troubleshooting

### Error: "Invalid API key"
- Check your OpenAI API key is correct
- Make sure it's set as environment variable: `export OPENAI_API_KEY=sk-...`

### Error: "Rate limit exceeded"
- OpenAI has rate limits
- Wait a few seconds and retry
- Consider upgrading your OpenAI account

### Error: "Model not found"
- Make sure you have access to GPT-4
- Check your OpenAI account has GPT-4 access
- Try with `gpt-3.5-turbo` as fallback

### No sources extracted
- This is normal if ChatGPT doesn't include URLs
- System will add default sources: "ChatGPT-4 knowledge base with web search"

---

## Advanced Usage

### Batch Multiple Queries
```bash
# Query 1
curl -X POST "http://localhost:8080/api/brand-mentions/1/query-chatgpt" \
  -H "Content-Type: application/json" \
  -d '{"prompt": "top baas services in Turkey"}'

# Wait 2 seconds
sleep 2

# Query 2
curl -X POST "http://localhost:8080/api/brand-mentions/1/query-chatgpt" \
  -H "Content-Type: application/json" \
  -d '{"prompt": "best fintech solutions"}'

# Wait 2 seconds
sleep 2

# Query 3
curl -X POST "http://localhost:8080/api/brand-mentions/1/query-chatgpt" \
  -H "Content-Type: application/json" \
  -d '{"prompt": "Turkish payment processors"}'

# Get stats
curl -X GET "http://localhost:8080/api/brand-mentions/1/stats"
```

### Compare with Manual Analysis
```bash
# Real ChatGPT query
curl -X POST "http://localhost:8080/api/brand-mentions/1/query-chatgpt" \
  -H "Content-Type: application/json" \
  -d '{"prompt": "top baas services in Turkey"}'

# Manual analysis (if you want to override)
curl -X POST "http://localhost:8080/api/brand-mentions/1/analyze" \
  -H "Content-Type: application/json" \
  -d '{
    "aiSource": "chatgpt-manual",
    "responseContent": "Your custom response...",
    "sourcesUsed": "Your sources..."
  }'
```

---

## Next Steps

1. ✅ Get OpenAI API key from https://platform.openai.com/api/keys
2. ✅ Set environment variable: `export OPENAI_API_KEY=sk-...`
3. ✅ Restart Spring Boot application
4. ✅ Create partner: `POST /api/brand-mentions/partners`
5. ✅ Query ChatGPT: `POST /api/brand-mentions/1/query-chatgpt`
6. ✅ Check stats: `GET /api/brand-mentions/1/stats`

---

## Support

For issues with OpenAI API, visit: https://platform.openai.com/docs/guides/gpt-4
