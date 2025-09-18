CREATE SCHEMA IF NOT EXISTS another_schema AUTHORIZATION postgres;

-- Criar tabela de Outbox
CREATE TABLE IF NOT EXISTS another_schema.outbox_events (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(), -- gera UUID automaticamente
    aggregate_type VARCHAR(255) NOT NULL,           -- ex: Order, Payment
    aggregate_id VARCHAR(255) NOT NULL,             -- id do agregado (ex: orderId)
    type VARCHAR(255) NOT NULL,                     -- tipo do evento (ex: ORDER_CREATED)
    payload JSONB NOT NULL,                         -- corpo do evento
    created_at TIMESTAMP DEFAULT NOW()              -- data de criação
);

