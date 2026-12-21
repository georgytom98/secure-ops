CREATE INDEX idx_products_category_id
ON products(category_id);

CREATE INDEX idx_order_items_order_id
ON order_items(order_id);

CREATE INDEX idx_order_items_product_id
ON order_items(product_id);

CREATE INDEX idx_memberships_organization_id
ON organization_memberships(organization_id);

CREATE INDEX idx_memberships_user_id
ON organization_memberships(user_id);
