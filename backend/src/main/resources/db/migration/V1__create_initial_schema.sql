-- =========================================
-- 1. User accounts
-- =========================================

CREATE TABLE app_users (
                           id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                           username VARCHAR(50) NOT NULL UNIQUE,
                           email VARCHAR(255) NOT NULL UNIQUE,
                           password_hash VARCHAR(255) NOT NULL,
                           is_active BOOLEAN NOT NULL DEFAULT TRUE,
                           created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- =========================================
-- 2. User roles
-- =========================================

CREATE TABLE roles (
                       id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       name VARCHAR(30) NOT NULL UNIQUE
);

-- =========================================
-- 3. User-role relationships
-- =========================================

CREATE TABLE user_roles (
                            user_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
                            role_id BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,

                            PRIMARY KEY (user_id, role_id)
);

-- =========================================
-- 4. Default application roles
-- =========================================

INSERT INTO roles (name)
VALUES
    ('USER'),
    ('EDITOR'),
    ('ADMIN');