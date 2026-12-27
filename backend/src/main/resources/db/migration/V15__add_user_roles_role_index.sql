-- Improve queries that find users by their assigned role.

CREATE INDEX idx_user_roles_role
    ON user_roles(role_id);