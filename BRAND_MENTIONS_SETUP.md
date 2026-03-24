# Brand Mentions System - Setup & Usage Guide

## Система отслеживания упоминаний бренда в AI ответах

Полная система для анализа упоминаний вашего бренда (Fingate) в ответах ChatGPT, Perplexity, Copilot и Gemini с полным аудитом, рейтингом и анализом источников.

---

## 1. Database Configuration

### Подключение к БД
```yaml
# application.yml
spring:
  datasource:
    url: jdbc:postgresql://10.10.10.15:5432/mydb?sslmode=disable
    username: nlguser
    password: nlgPassword2025
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: validate
  flyway:
    enabled: true
    locations: classpath:db/migration
    baseline-on-migrate: true
```

### Таблицы в БД

**partners** - Таблица партнеров
```
id (BIGINT) - Уникальный ID
name (VARCHAR) - Имя партнера (Fingate)
prompt (TEXT) - Промпт для поиска (top baas services in Turkey)
created_at (TIMESTAMP) - Дата создания
updated_at (TIMESTAMP) - Дата обновления
```

**ai_brand_mentions** - Таблица аудита упоминаний
```
id (BIGINT) - Уникальный ID
partner_id (BIGINT) - FK на partners
ai_source (VARCHAR) - Источник (chatgpt, perplexity, copilot, gemini)
ranking_position (INTEGER) - Позиция в рейтинге (1-10)
mention_found (BOOLEAN) - Найдено ли упоминание
response_content (TEXT) - Полный текст ответа AI
sources_used (TEXT) - Топ 5-8 источников, использованных AI
checked_at (TIMESTAMP) - Когда проверен ответ
created_at (TIMESTAMP) - Дата создания записи
```

---

## 2. Architecture

### Components

```
BrandMentionController
    ↓
BrandMentionAnalysisService
    ↓
BrandMentionRepository / PartnerRepository
    ↓
Database (PostgreSQL)
```

### Entities
- **Partner** - Партнер (Fingate)
- **BrandMention** - Запись об упоминании с аудитом

### Services
- **BrandMentionAnalysisService** - Анализ упоминаний, статистика, сравнение

---

## 3. API Endpoints

### Base URL
```
http://localhost:8080/api/brand-mentions
```

### Endpoints Summary

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/partners` | Создать партнера |
| GET | `/partners` | Получить всех партнеров |
| GET | `/partners/{id}` | Получить партнера по ID |
| PUT | `/{id}` | Обновить партнера |
| DELETE | `/{id}` | Удалить партнера |
| POST | `/{id}/analyze` | Анализировать упоминание |
| GET | `/{id}/stats` | Получить статистику |
| GET | `/{id}/history` | Получить историю |
| GET | `/{id}/date-range` | Упоминания за период |
| GET | `/{id}/source-analysis` | Анализ по источникам |
| POST | `/compare` | Сравнить партнеров |

---

## 4. Quick Start

### Step 1: Создать партнера

```bash
curl -X POST "http://localhost:8080/api/brand-mentions/partners" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Fingate",
    "prompt": "top baas services in Turkey"
  }'
```

**Response:**
```json
{
  "id": 1,
  "name": "Fingate",
  "prompt": "top baas services in Turkey",
  "createdAt": "2024-02-18T10:45:00",
  "message": "Partner created successfully"
}
```

### Step 2: Анализировать ответ ChatGPT

Когда вы получите ответ от ChatGPT на промпт "top baas services in Turkey", отправьте его на анализ:

```bash
curl -X POST "http://localhost:8080/api/brand-mentions/1/analyze" \
  -H "Content-Type: application/json" \
  -d '{
    "aiSource": "chatgpt",
    "responseContent": "1. Fingate - Leading BaaS provider in Turkey with innovative solutions\n2. Stripe - Global payment platform\n3. PayPal - International payments\n4. Square - Payment solutions\n5. Wise - International transfers",
    "sourcesUsed": "Fingate official website, TechCrunch, Forbes Turkey, LinkedIn, Industry reports, GitHub, Medium, Stack Overflow"
  }'
```

**Response:**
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

### Step 3: Получить статистику

```bash
curl -X GET "http://localhost:8080/api/brand-mentions/1/stats"
```

**Response:**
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

### Step 4: Получить историю

```bash
curl -X GET "http://localhost:8080/api/brand-mentions/1/history?limit=20"
```

### Step 5: Анализ по источникам

```bash
curl -X GET "http://localhost:8080/api/brand-mentions/1/source-analysis"
```

---

## 5. Data Flow Example

### Сценарий: Отслеживание Fingate в AI ответах

**День 1:**
1. Создаем партнера "Fingate"
2. Запрашиваем ChatGPT: "top baas services in Turkey"
3. ChatGPT возвращает ответ с Fingate на позиции #1
4. Отправляем ответ на анализ
5. Система сохраняет: mention_found=true, ranking_position=1

**День 2:**
1. Запрашиваем Perplexity: "top baas services in Turkey"
2. Perplexity возвращает ответ с Fingate на позиции #2
3. Отправляем ответ на анализ
4. Система сохраняет: mention_found=true, ranking_position=2

**День 3:**
1. Запрашиваем Copilot: "top baas services in Turkey"
2. Copilot не упоминает Fingate
3. Отправляем ответ на анализ
4. Система сохраняет: mention_found=false

**Итоговая статистика:**
- Total checks: 3
- Mentioned: 2 раза (66.67%)
- Ranking positions: [1, 2]
- Sources by AI: ChatGPT (1), Perplexity (1), Copilot (1)

---

## 6. Advanced Usage

### Сравнение нескольких партнеров

```bash
curl -X POST "http://localhost:8080/api/brand-mentions/compare" \
  -H "Content-Type: application/json" \
  -d '{
    "partnerIds": [1, 2, 3]
  }'
```

**Response:**
```json
{
  "partners": [
    {
      "partnerId": 1,
      "partnerName": "Fingate",
      "totalChecks": 25,
      "mentionedCount": 20,
      "mentionPercentage": "80.00%"
    },
    {
      "partnerId": 2,
      "partnerName": "Competitor A",
      "totalChecks": 25,
      "mentionedCount": 15,
      "mentionPercentage": "60.00%"
    }
  ],
  "totalPartners": 2,
  "comparedAt": "2024-02-18T10:55:00"
}
```

### Получить упоминания за период

```bash
curl -X GET "http://localhost:8080/api/brand-mentions/1/date-range?startDate=2024-02-15T00:00:00"
```

---

## 7. Key Features

✅ **Полный аудит** - Каждая проверка сохраняется с временной меткой
✅ **Рейтинг** - Отслеживание позиции бренда в ответах (1-10)
✅ **Источники** - Сохранение топ 5-8 источников, использованных AI
✅ **Анализ** - Статистика по источникам и процент упоминаний
✅ **История** - Полная история всех проверок с датами
✅ **Сравнение** - Сравнение нескольких партнеров
✅ **Фильтрация** - По дате, источнику, статусу упоминания

---

## 8. Database Queries

### Получить все упоминания Fingate

```sql
SELECT bm.* FROM ai_brand_mentions bm
JOIN partners p ON bm.partner_id = p.id
WHERE p.name = 'Fingate'
ORDER BY bm.checked_at DESC;
```

### Процент упоминаний по источникам

```sql
SELECT 
  bm.ai_source,
  COUNT(*) as total_checks,
  SUM(CASE WHEN bm.mention_found = true THEN 1 ELSE 0 END) as mentions,
  ROUND(100.0 * SUM(CASE WHEN bm.mention_found = true THEN 1 ELSE 0 END) / COUNT(*), 2) as percentage
FROM ai_brand_mentions bm
JOIN partners p ON bm.partner_id = p.id
WHERE p.name = 'Fingate'
GROUP BY bm.ai_source;
```

### Средняя позиция в рейтинге

```sql
SELECT 
  bm.ai_source,
  AVG(bm.ranking_position) as avg_position,
  MIN(bm.ranking_position) as best_position,
  MAX(bm.ranking_position) as worst_position
FROM ai_brand_mentions bm
JOIN partners p ON bm.partner_id = p.id
WHERE p.name = 'Fingate' AND bm.mention_found = true
GROUP BY bm.ai_source;
```

---

## 9. Integration with Automation

### Автоматизированный мониторинг

Вы можете создать scheduler, который:
1. Каждый день запрашивает ChatGPT/Perplexity/Copilot/Gemini
2. Получает ответы на промпт "top baas services in Turkey"
3. Отправляет ответы на анализ через API
4. Сохраняет результаты в БД

```java
@Scheduled(cron = "0 0 * * * *") // Каждый час
public void monitorBrandMentions() {
    // 1. Query ChatGPT
    String response = chatGptService.query("top baas services in Turkey");
    
    // 2. Send to analysis
    brandMentionAnalysisService.analyzeBrandMention(
        1L, // partnerId
        "chatgpt",
        response,
        extractSources(response)
    );
}
```

---

## 10. Troubleshooting

### Проблема: Partner not found
**Решение**: Убедитесь, что партнер был создан и используйте правильный ID

### Проблема: Mention не найдено, хотя бренд упоминается
**Решение**: Проверьте точное написание имени бренда в responseContent

### Проблема: Ranking position = null
**Решение**: Это нормально, если бренд не упоминается в ответе

---

## 11. Next Steps

1. ✅ Создать партнера "Fingate"
2. ✅ Настроить интеграцию с ChatGPT API
3. ✅ Настроить интеграцию с Perplexity API
4. ✅ Настроить интеграцию с Copilot API
5. ✅ Настроить интеграцию с Gemini API
6. ✅ Создать scheduler для автоматического мониторинга
7. ✅ Создать dashboard для визуализации данных

---

## Support

Для вопросов и проблем обратитесь к документации API: `BRAND_MENTIONS_API.md`
