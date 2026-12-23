-- Pre-order confirmations intentionally have no FoodOrder yet.
-- This migration only changes nullability for the existing confirmation foreign key.
ALTER TABLE order_confirmations
    MODIFY COLUMN food_order_id bigint NULL;
