-- V2__seed_environments.sql
-- Seed the three standard deployment environments.
-- Using fixed UUIDs avoids dialect differences between H2 and PostgreSQL.

INSERT INTO environments (id, name) VALUES
    ('a0000000-0000-0000-0000-000000000001', 'DEV'),
    ('a0000000-0000-0000-0000-000000000002', 'TEST'),
    ('a0000000-0000-0000-0000-000000000003', 'PROD');
