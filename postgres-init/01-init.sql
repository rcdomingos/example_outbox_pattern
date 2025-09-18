-- Habilitar extensão para gerar UUIDs
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
-- ou, se preferir usar pgcrypto:
-- CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Criar tabela de Outbox
CREATE TABLE IF NOT EXISTS public.outbox_events (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(), -- gera UUID automaticamente
    aggregate_type VARCHAR(255) NOT NULL,           -- ex: Order, Payment
    aggregate_id VARCHAR(255) NOT NULL,             -- id do agregado (ex: orderId)
    type VARCHAR(255) NOT NULL,                     -- tipo do evento (ex: ORDER_CREATED)
    payload JSONB NOT NULL,                         -- corpo do evento
    created_at TIMESTAMP DEFAULT NOW()              -- data de criação
);
-- habilitar plugin lógico para Debezium
ALTER SYSTEM SET wal_level = logical;


INSERT INTO public.outbox_events (aggregate_type, aggregate_id, type, payload) VALUES
('ORDER', gen_random_uuid(), 'OrderCreatedEvent', '{"orderId": "uuid-order-289", "status": "APROVADO", "aprovador": "usuario-teste@gmail.com"}');