CREATE EXTENSION IF NOT EXISTS postgis;

CREATE TABLE users (
                       id SERIAL PRIMARY KEY,
                       username VARCHAR(255) NOT NULL UNIQUE,
                       email VARCHAR(255) NOT NULL UNIQUE,
                       password_hash VARCHAR(255) NOT NULL,
                       phone_number VARCHAR(20),
                       first_name VARCHAR(100) NOT NULL,
                       last_name VARCHAR(100) NOT NULL,
                       profile_picture VARCHAR(255),
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       is_active BOOLEAN NOT NULL,
                       role VARCHAR(50) NOT NULL
);

CREATE TABLE providers (
                           user_id BIGINT PRIMARY KEY REFERENCES users(id),
                           bio TEXT,
                           avg_rating FLOAT DEFAULT 0.0,
                           location GEOMETRY(Point,4326),
                           is_verified BOOLEAN DEFAULT FALSE,
                           verification_date TIMESTAMP,
                           service_type VARCHAR(50) NOT NULL
);

CREATE TABLE clients (
                         user_id BIGINT PRIMARY KEY REFERENCES users(id),
                         address VARCHAR(255),
                         notification_email BOOLEAN DEFAULT TRUE,
                         notification_sms BOOLEAN DEFAULT TRUE,
                         auto_accept_offers BOOLEAN DEFAULT FALSE
);

CREATE TABLE service_requests (
                                  id SERIAL PRIMARY KEY,
                                  title VARCHAR(255) NOT NULL,
                                  description TEXT NOT NULL,
                                  service_type VARCHAR(50) NOT NULL,
                                  location VARCHAR(255) NOT NULL,
                                  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                  general_availability TEXT,
                                  status VARCHAR(50) NOT NULL,
                                  client_id BIGINT REFERENCES clients(user_id),
                                  selected_provider_id BIGINT REFERENCES providers(user_id),
                                  additional_details JSONB,
                                  scheduled_date TIMESTAMP,
                                  completed_at TIMESTAMP
);



