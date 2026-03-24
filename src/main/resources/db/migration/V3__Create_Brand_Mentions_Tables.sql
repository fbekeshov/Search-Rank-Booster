-- Create partners table
CREATE TABLE IF NOT EXISTS partners (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    prompt TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create ai_brand_mentions table
CREATE TABLE IF NOT EXISTS ai_brand_mentions (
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

-- Create indexes for better query performance
CREATE INDEX IF NOT EXISTS idx_brand_mentions_partner_id ON ai_brand_mentions(partner_id);
CREATE INDEX IF NOT EXISTS idx_brand_mentions_checked_at ON ai_brand_mentions(checked_at);
CREATE INDEX IF NOT EXISTS idx_brand_mentions_ai_source ON ai_brand_mentions(ai_source);
CREATE INDEX IF NOT EXISTS idx_brand_mentions_mention_found ON ai_brand_mentions(mention_found);
CREATE INDEX IF NOT EXISTS idx_partners_name ON partners(name);
