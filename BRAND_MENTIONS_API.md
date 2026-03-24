# Brand Mentions in AI Answers - API Documentation

## Overview
Система для отслеживания упоминаний бренда в ответах AI (ChatGPT, Perplexity, Copilot, Gemini) с полным аудитом и анализом рейтинга.

## Database Schema

### Table: partners
```sql
CREATE TABLE partners (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    prompt TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

### Table: ai_brand_mentions
```sql
CREATE TABLE ai_brand_mentions (
    id BIGSERIAL PRIMARY KEY,
    partner_id BIGINT NOT NULL REFERENCES partners(id) ON DELETE CASCADE,
    ai_source VARCHAR(100) NOT NULL,
    ranking_position INTEGER,
    mention_found BOOLEAN,
    response_content TEXT,
    sources_used TEXT,
    checked_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_partner_id ON ai_brand_mentions(partner_id);
CREATE INDEX idx_checked_at ON ai_brand_mentions(checked_at);
CREATE INDEX idx_ai_source ON ai_brand_mentions(ai_source);
```

## API Endpoints

### Base URL
```
http://localhost:8080/api/brand-mentions
```

---

## 1. Create Partner
**Endpoint**: `POST /partners`

**Request**:
```json
{
  "name": "Fingate",
  "prompt": "top baas services in Turkey"
}
```

**cURL**:
```bash
curl -X POST "http://localhost:8080/api/brand-mentions/partners" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Fingate",
    "prompt": "top baas services in Turkey"
  }'
```

**Response**:
```json
{
  "id": 1,
  "name": "Fingate",
  "prompt": "top baas services in Turkey",
  "createdAt": "2024-02-18T10:45:00",
  "message": "Partner created successfully"
}
```

---

## 2. Get All Partners
**Endpoint**: `GET /partners`

**cURL**:
```bash
curl -X GET "http://localhost:8080/api/brand-mentions/partners"
```

**Response**:
```json
[
  {
    "id": 1,
    "name": "Fingate",
    "prompt": "top baas services in Turkey",
    "createdAt": "2024-02-18T10:45:00",
    "updatedAt": "2024-02-18T10:45:00"
  }
]
```

---

## 3. Get Partner by ID
**Endpoint**: `GET /partners/{partnerId}`

**cURL**:
```bash
curl -X GET "http://localhost:8080/api/brand-mentions/partners/1"
```

---

## 4. Update Partner
**Endpoint**: `PUT /{partnerId}`

**Request**:
```json
{
  "name": "Fingate Updated",
  "prompt": "best fintech solutions in Turkey"
}
```

**cURL**:
```bash
curl -X PUT "http://localhost:8080/api/brand-mentions/1" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Fingate Updated",
    "prompt": "best fintech solutions in Turkey"
  }'
```

---

## 5. Analyze Brand Mention
**Endpoint**: `POST /{partnerId}/analyze`

**Description**: Анализирует ответ AI и сохраняет информацию об упоминании бренда

**Request**:
```json
{
  "aiSource": "chatgpt",
  "responseContent": "1. Fingate - Leading BaaS provider in Turkey with innovative solutions\n2. Stripe - Global payment platform\n3. PayPal - International payments",
  "sourcesUsed": "Fingate official website, TechCrunch, Forbes Turkey, LinkedIn, Industry reports"
}
```

**cURL**:
```bash
curl -X POST "http://localhost:8080/api/brand-mentions/1/analyze" \
  -H "Content-Type: application/json" \
  -d '{
    "aiSource": "chatgpt",
    "responseContent": "1. Fingate - Leading BaaS provider in Turkey with innovative solutions\n2. Stripe - Global payment platform\n3. PayPal - International payments",
    "sourcesUsed": "Fingate official website, TechCrunch, Forbes Turkey, LinkedIn, Industry reports"
  }'
```

**Response**:
```json
{
  "id": 101,
  "partnerId": 1,
  "aiSource": "chatgpt",
  "mentionFound": true,
  "rankingPosition": 1,
  "checkedAt": "2024-02-18T10:50:00",
  "message": "Brand mention analyzed successfully"
}
```

---

## 6. Get Partner Statistics
**Endpoint**: `GET /{partnerId}/stats`

**Description**: Получить статистику упоминаний партнера

**cURL**:
```bash
curl -X GET "http://localhost:8080/api/brand-mentions/1/stats"
```

**Response**:
```json
{
  "partnerId": 1,
  "partnerName": "Fingate",
  "prompt": "top baas services in Turkey",
  "totalChecks": 25,
  "mentionedCount": 20,
  "mentionPercentage": "80.00%",
  "mentionsBySource": {
    "chatgpt": 8,
    "perplexity": 7,
    "copilot": 5,
    "gemini": 5
  },
  "lastChecked": "2024-02-18T10:50:00"
}
```

---

## 7. Get Partner History
**Endpoint**: `GET /{partnerId}/history`

**Parameters**:
- `limit` (optional): Количество записей (default: 50)

**cURL**:
```bash
curl -X GET "http://localhost:8080/api/brand-mentions/1/history?limit=10"
```

**Response**:
```json
{
  "partnerId": 1,
  "totalRecords": 10,
  "history": [
    {
      "id": 101,
      "aiSource": "chatgpt",
      "mentionFound": true,
      "rankingPosition": 1,
      "sourcesUsed": "Fingate official website, TechCrunch, Forbes Turkey, LinkedIn, Industry reports",
      "checkedAt": "2024-02-18T10:50:00",
      "createdAt": "2024-02-18T10:50:00"
    },
    {
      "id": 100,
      "aiSource": "perplexity",
      "mentionFound": true,
      "rankingPosition": 2,
      "sourcesUsed": "Fingate blog, Medium articles, GitHub, Stack Overflow",
      "checkedAt": "2024-02-18T10:45:00",
      "createdAt": "2024-02-18T10:45:00"
    }
  ]
}
```

---

## 8. Get Mentions by Date Range
**Endpoint**: `GET /{partnerId}/date-range`

**Parameters**:
- `startDate` (required): ISO 8601 format (e.g., 2024-02-18T00:00:00)

**cURL**:
```bash
curl -X GET "http://localhost:8080/api/brand-mentions/1/date-range?startDate=2024-02-18T00:00:00"
```

**Response**:
```json
{
  "partnerId": 1,
  "startDate": "2024-02-18T00:00:00",
  "totalRecords": 15,
  "mentions": [
    {
      "id": 101,
      "aiSource": "chatgpt",
      "mentionFound": true,
      "rankingPosition": 1,
      "sourcesUsed": "...",
      "checkedAt": "2024-02-18T10:50:00",
      "createdAt": "2024-02-18T10:50:00"
    }
  ]
}
```

---

## 9. Get Source Analysis
**Endpoint**: `GET /{partnerId}/source-analysis`

**Description**: Анализ упоминаний по каждому AI источнику

**cURL**:
```bash
curl -X GET "http://localhost:8080/api/brand-mentions/1/source-analysis"
```

**Response**:
```json
{
  "partnerId": 1,
  "partnerName": "Fingate",
  "totalChecks": 25,
  "sourceStats": {
    "chatgpt": 8,
    "perplexity": 7,
    "copilot": 5,
    "gemini": 5
  },
  "sourceMentions": {
    "chatgpt": 8,
    "perplexity": 6,
    "copilot": 4,
    "gemini": 2
  }
}
```

---

## 10. Compare Multiple Partners
**Endpoint**: `POST /compare`

**Request**:
```json
{
  "partnerIds": [1, 2, 3]
}
```

**cURL**:
```bash
curl -X POST "http://localhost:8080/api/brand-mentions/compare" \
  -H "Content-Type: application/json" \
  -d '{
    "partnerIds": [1, 2, 3]
  }'
```

**Response**:
```json
{
  "partners": [
    {
      "partnerId": 1,
      "partnerName": "Fingate",
      "totalChecks": 25,
      "mentionedCount": 20,
      "mentionPercentage": "80.00%",
      "mentionsBySource": {
        "chatgpt": 8,
        "perplexity": 7,
        "copilot": 5,
        "gemini": 5
      }
    },
    {
      "partnerId": 2,
      "partnerName": "Competitor A",
      "totalChecks": 25,
      "mentionedCount": 15,
      "mentionPercentage": "60.00%",
      "mentionsBySource": {
        "chatgpt": 6,
        "perplexity": 5,
        "copilot": 3,
        "gemini": 1
      }
    }
  ],
  "totalPartners": 2,
  "comparedAt": "2024-02-18T10:55:00"
}
```

---

## 11. Delete Partner
**Endpoint**: `DELETE /{partnerId}`

**cURL**:
```bash
curl -X DELETE "http://localhost:8080/api/brand-mentions/1"
```

---

## Example Workflow

### 1. Создать партнера
```bash
curl -X POST "http://localhost:8080/api/brand-mentions/partners" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Fingate",
    "prompt": "top baas services in Turkey"
  }'
```

### 2. Анализировать ответ ChatGPT
```bash
curl -X POST "http://localhost:8080/api/brand-mentions/1/analyze" \
  -H "Content-Type: application/json" \
  -d '{
    "aiSource": "chatgpt",
    "responseContent": "1. Fingate - Leading BaaS provider\n2. Stripe\n3. PayPal",
    "sourcesUsed": "Fingate website, TechCrunch, Forbes, LinkedIn, Industry reports"
  }'
```

### 3. Анализировать ответ Perplexity
```bash
curl -X POST "http://localhost:8080/api/brand-mentions/1/analyze" \
  -H "Content-Type: application/json" \
  -d '{
    "aiSource": "perplexity",
    "responseContent": "2. Fingate - Innovative fintech solution\n1. Stripe\n3. Square",
    "sourcesUsed": "Fingate blog, Medium, GitHub, Stack Overflow, Reddit"
  }'
```

### 4. Получить статистику
```bash
curl -X GET "http://localhost:8080/api/brand-mentions/1/stats"
```

### 5. Получить историю
```bash
curl -X GET "http://localhost:8080/api/brand-mentions/1/history?limit=20"
```

### 6. Анализ по источникам
```bash
curl -X GET "http://localhost:8080/api/brand-mentions/1/source-analysis"
```

---

## Data Structure

### Partner
- `id`: Long - Уникальный идентификатор
- `name`: String - Имя партнера (Fingate)
- `prompt`: String - Промпт для поиска (top baas services in Turkey)
- `createdAt`: LocalDateTime - Дата создания
- `updatedAt`: LocalDateTime - Дата обновления

### BrandMention (Audit Record)
- `id`: Long - Уникальный идентификатор
- `partnerId`: Long - ID партнера
- `aiSource`: String - Источник AI (chatgpt, perplexity, copilot, gemini)
- `rankingPosition`: Integer - Позиция в рейтинге (1-10)
- `mentionFound`: Boolean - Найдено ли упоминание бренда
- `responseContent`: Text - Полный текст ответа AI
- `sourcesUsed`: Text - Источники, использованные AI (топ 5-8)
- `checkedAt`: LocalDateTime - Когда был проверен ответ
- `createdAt`: LocalDateTime - Дата создания записи

---

## Key Features

✅ **Полный аудит** - Каждая проверка сохраняется с временной меткой
✅ **Рейтинг** - Отслеживание позиции бренда в ответах AI
✅ **Источники** - Сохранение топ 5-8 источников, использованных AI
✅ **Анализ** - Статистика по источникам и процент упоминаний
✅ **Сравнение** - Сравнение нескольких партнеров
✅ **История** - Полная история всех проверок

---

## Notes

- Все временные метки в UTC
- Рейтинг определяется по позиции в тексте ответа
- Источники сохраняются как текст (можно парсить позже)
- Поддерживаются все основные AI источники: ChatGPT, Perplexity, Copilot, Gemini
