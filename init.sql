-- ====================================================================================
-- SMART SUSTAINABILITY - INIT SQL
-- ====================================================================================
-- Script per inizializzare il DB quando avvio Docker.
-- Fa due cose:
-- 1. Crea le tabelle (DDL)
-- 2. Inserisce un po' di dati finti ma realistici per testare l'app (DML)
-- ====================================================================================

-- ------------------------------------------------------------------------------------
-- 1. PULIZIA E CREAZIONE SCHEMA
-- ------------------------------------------------------------------------------------

DROP TABLE IF EXISTS ai_analysis_logs CASCADE;
DROP TABLE IF EXISTS solar_energy_readings CASCADE;
DROP TABLE IF EXISTS home_consumption_readings CASCADE;
DROP TABLE IF EXISTS devices CASCADE;
DROP TABLE IF EXISTS home_settings CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- Tabella per gli utenti registrati
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    account_status VARCHAR(50),
    contract_type VARCHAR(50),
    household_size INT,
    created_at TIMESTAMP DEFAULT NOW()
);

-- Impostazioni della casa (indirizzo, fotovoltaico, batteria)
CREATE TABLE home_settings (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT UNIQUE NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    max_power_kw DOUBLE PRECISION DEFAULT 3.0,
    solar_enabled BOOLEAN DEFAULT FALSE,
    solar_peak_kw DOUBLE PRECISION DEFAULT 0.0,
    -- Indirizzo
    address_city VARCHAR(255),
    address_country VARCHAR(255),
    address_region VARCHAR(255),
    address_province VARCHAR(255),
    address_postal_code VARCHAR(20),
    -- Configurazione GPS e Solare
    solar_latitude DOUBLE PRECISION,
    solar_longitude DOUBLE PRECISION,
    solar_tilt_degrees DOUBLE PRECISION,
    solar_azimuth_degrees DOUBLE PRECISION,
    -- Batteria (opzionale)
    battery_enabled BOOLEAN DEFAULT FALSE,
    battery_capacity_kwh DOUBLE PRECISION DEFAULT 0.0,
    battery_charge_level_kwh DOUBLE PRECISION DEFAULT 0.0
);

-- Tabella Dispositivi (Elettrodomestici)
CREATE TABLE devices (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    code VARCHAR(100) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    appliance_type VARCHAR(50), -- Enum Java
    active BOOLEAN DEFAULT FALSE,
    nominal_powerw INT,
    standby_powerw INT DEFAULT 0,
    current_powerw INT DEFAULT 0,
    avg_daily_usage_minutes INT,
    concurrent_allowed BOOLEAN DEFAULT TRUE,
    priority INT DEFAULT 1,
    last_switched_on TIMESTAMP,
    unit VARCHAR(10) DEFAULT 'W'
);

-- Storico Consumi Casa (Serie temporale)
CREATE TABLE home_consumption_readings (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    timestamp TIMESTAMP NOT NULL,
    power_kw DOUBLE PRECISION,
    energy_kwh DOUBLE PRECISION
);
CREATE INDEX idx_cons_user_ts ON home_consumption_readings(user_id, timestamp);

-- Storico Produzione Solare
CREATE TABLE solar_energy_readings (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    timestamp TIMESTAMP NOT NULL,
    power_kw DOUBLE PRECISION,
    energy_kwh DOUBLE PRECISION,
    simulated BOOLEAN DEFAULT TRUE
);
CREATE INDEX idx_sol_user_ts ON solar_energy_readings(user_id, timestamp);

-- Log dell'IA (Smart Home AI)
CREATE TABLE ai_analysis_logs (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    timestamp TIMESTAMP DEFAULT NOW(),
    period_type VARCHAR(50),
    input_context_summary TEXT,
    ai_response TEXT
);

-- ------------------------------------------------------------------------------------
-- 2. DATI MOCK (PER TESTARE SENZA SBATTERSI)
-- ------------------------------------------------------------------------------------

-- Creiamo l'utente "Francesco Sanfelice" (ID 6)
-- Password hash per 'demo123'
INSERT INTO users (id, name, email, password, account_status, contract_type, household_size, created_at)
VALUES (6, 'Francesco Sanfelice', 'frasanf004@gmail.com', '$2a$10$9.Y9rKpAdiA1dYhFvcGRreUcOdwW4Tl5CaSP0m/BP/9Ku4hvFrhhe', 'ACTIVE', 'Residenziale', 2, NOW());

-- Impostazioni casa (Bari, contatore 3kW)
INSERT INTO home_settings (user_id, max_power_kw, solar_enabled, solar_peak_kw, 
                          address_city, address_country, address_region, address_province, address_postal_code,
                          solar_latitude, solar_longitude, solar_tilt_degrees, solar_azimuth_degrees, 
                          battery_enabled, battery_capacity_kwh, battery_charge_level_kwh)
VALUES (6, 3.0, true, 3.0, 
        'Bari', 'Italia', 'Puglia', 'BA', '70121',
        41.1171, 16.8719, 30.0, 180.0, 
        false, 0.0, 0.0);

-- Dispositivi con consumi realistici (anche lo standby!)
INSERT INTO devices (user_id, name, code, unit, active, appliance_type, 
                     nominal_powerw, standby_powerw, current_powerw, 
                     avg_daily_usage_minutes, concurrent_allowed, priority, last_switched_on)
VALUES 
    (6, 'Frigorifero', 'dev_fridge_fra_001', 'W', true, 'FRIDGE', 150, 10, 80, 1440, true, 1, NOW() - INTERVAL '40 days'),
    (6, 'Router WiFi', 'dev_router_fra_001', 'W', true, 'ROUTER', 12, 12, 12, 1440, true, 1, NOW() - INTERVAL '40 days'),
    (6, 'TV Salotto', 'dev_tv_fra_001', 'W', true, 'TV_LARGE', 120, 5, 120, 240, true, 3, NOW() - INTERVAL '10 minutes'), -- Accesa ora
    (6, 'Microonde', 'dev_micro_fra_001', 'W', false, 'MICROWAVE', 1200, 3, 3, 15, true, 3, NOW() - INTERVAL '1 day'), -- Standby 3W
    (6, 'Lavatrice', 'dev_wash_fra_001', 'W', false, 'WASHING_MACHINE', 2000, 5, 5, 60, false, 4, NOW() - INTERVAL '2 days'), -- Standby 5W
    (6, 'Forno Elettrico', 'dev_oven_fra_001', 'W', false, 'OVEN', 2500, 5, 5, 45, false, 4, NOW() - INTERVAL '5 hours'), -- Standby 5W
    (6, 'Condizionatore', 'dev_ac_fra_001', 'W', false, 'AIR_CONDITIONER_MEDIUM', 1200, 0, 0, 180, true, 3, NOW() - INTERVAL '8 months'),
    (6, 'Asciugacapelli', 'dev_dryer_fra_001', 'W', false, 'HAIR_DRYER', 1800, 0, 0, 15, false, 4, NOW() - INTERVAL '12 hours');

-- Generatore dati simulati (funzione PL/pgSQL)
-- Crea 7 giorni di storico consumi e solare
DO $$
DECLARE
    u_id BIGINT := 6;
    day INT;
    hour INT;
    ts TIMESTAMP;
    
    -- Variabili consumi
    consumo_kw DOUBLE PRECISION;
    base_load DOUBLE PRECISION := 0.16; -- Frigo + router
    
    -- Variabili solare
    solar_kw DOUBLE PRECISION;
    cloud_factor DOUBLE PRECISION;
    is_sunny BOOLEAN;
    
BEGIN
    FOR day IN 0..6 LOOP
        -- Simulo il meteo: sole o nuvole
        is_sunny := (RANDOM() > 0.2);
        cloud_factor := CASE WHEN is_sunny THEN 1.0 ELSE 0.3 + (RANDOM() * 0.4) END;

        FOR hour IN 0..23 LOOP
            ts := DATE_TRUNC('hour', NOW()) - INTERVAL '1 day' * day + INTERVAL '1 hour' * (hour - 23);
            
            -- === CALCOLO CONSUMI ===
            consumo_kw := base_load + (RANDOM() * 0.05);

            -- Mattina (07-08): Colazione
            IF hour IN (7, 8) THEN
                consumo_kw := consumo_kw + 0.4 + (RANDOM() * 0.5); 
                IF (RANDOM() > 0.7) THEN consumo_kw := consumo_kw + 1.2; END IF;
            END IF;

            -- Pranzo (12-13)
            IF hour IN (12, 13) THEN
                consumo_kw := consumo_kw + 0.8 + (RANDOM() * 1.0);
            END IF;

            -- Pomeriggio (14-17): Magari una lavatrice
            IF hour >= 14 AND hour <= 17 THEN
                IF (RANDOM() > 0.85) THEN consumo_kw := consumo_kw + 1.5; -- Lavatrice ON
                ELSE consumo_kw := consumo_kw + 0.2; END IF;
            END IF;

            -- Sera (19-22): Cena e relax (Picco massimo)
            IF hour >= 19 AND hour <= 22 THEN
                consumo_kw := consumo_kw + 0.6 + (RANDOM() * 0.4); 
                IF (hour = 20 AND RANDOM() > 0.5) THEN consumo_kw := consumo_kw + 1.8; END IF;
            END IF;

            INSERT INTO home_consumption_readings (user_id, timestamp, power_kw, energy_kwh)
            VALUES (u_id, ts, consumo_kw, consumo_kw);

            -- === CALCOLO SOLARE ===
            solar_kw := 0.0;
            -- Il sole c'è solo di giorno!
            IF hour >= 7 AND hour <= 17 THEN
                -- Curva a campana approssimata
                IF hour = 7  THEN solar_kw := 0.1; END IF;
                IF hour = 8  THEN solar_kw := 0.8; END IF;
                IF hour = 9  THEN solar_kw := 1.5; END IF;
                IF hour = 10 THEN solar_kw := 2.2; END IF;
                IF hour = 11 THEN solar_kw := 2.6; END IF;
                IF hour = 12 THEN solar_kw := 2.8; END IF;
                IF hour = 13 THEN solar_kw := 2.7; END IF;
                IF hour = 14 THEN solar_kw := 2.3; END IF;
                IF hour = 15 THEN solar_kw := 1.6; END IF;
                IF hour = 16 THEN solar_kw := 0.8; END IF;
                IF hour = 17 THEN solar_kw := 0.2; END IF;
                
                solar_kw := solar_kw * cloud_factor * (0.9 + RANDOM() * 0.2);
            END IF;

            IF solar_kw > 0 THEN
                INSERT INTO solar_energy_readings (user_id, timestamp, power_kw, energy_kwh, simulated)
                VALUES (u_id, ts, solar_kw, solar_kw, true);
            END IF;

        END LOOP;
    END LOOP;
END $$;

-- Esempio di log dell'IA
INSERT INTO ai_analysis_logs (user_id, period_type, input_context_summary, ai_response, timestamp)
VALUES 
    (6, 'day', 'Analisi giornaliera', 'Ho notato un consumo elevato tra le 20:00 e le 21:00. Usa la lavatrice a pranzo quando il sole produce al massimo!', NOW() - INTERVAL '20 hours');

-- Aggiorno le sequenze per evitare errori se inserisco nuovi record manualmente
SELECT setval('users_id_seq', (SELECT MAX(id) FROM users));
SELECT setval('home_settings_id_seq', (SELECT MAX(id) FROM home_settings));
SELECT setval('devices_id_seq', (SELECT MAX(id) FROM devices));
