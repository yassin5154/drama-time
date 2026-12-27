-- =========================================
-- 1. User notifications
-- =========================================

CREATE TABLE notifications (
                               id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                               user_id UUID NOT NULL
                                   REFERENCES app_users(id) ON DELETE CASCADE,

                               type VARCHAR(50) NOT NULL,

                               title VARCHAR(255) NOT NULL,

                               message TEXT,

                               is_read BOOLEAN NOT NULL DEFAULT FALSE,

                               created_at TIMESTAMP WITH TIME ZONE
                                   NOT NULL DEFAULT CURRENT_TIMESTAMP,

                               read_at TIMESTAMP WITH TIME ZONE,

                               CONSTRAINT chk_notification_read_date
                                   CHECK (
                                       (is_read = FALSE AND read_at IS NULL)
                                           OR
                                       (is_read = TRUE AND read_at IS NOT NULL)
                                       )
);

-- =========================================
-- 2. Indexes
-- =========================================

CREATE INDEX idx_notifications_user
    ON notifications(user_id);

CREATE INDEX idx_notifications_user_read
    ON notifications(user_id, is_read);

CREATE INDEX idx_notifications_created_at
    ON notifications(created_at);