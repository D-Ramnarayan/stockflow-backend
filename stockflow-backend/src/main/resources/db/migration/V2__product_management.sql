ALTER TABLE products
    ALTER COLUMN sku TYPE VARCHAR(50),
    ALTER COLUMN sku SET NOT NULL,
    ALTER COLUMN description TYPE VARCHAR(1000),
    ALTER COLUMN category_id SET NOT NULL,
    ALTER COLUMN unit_price SET NOT NULL,
    ADD CONSTRAINT chk_product_price_positive CHECK (unit_price >= 0.01);

ALTER TABLE products RENAME COLUMN unit_price TO price;
ALTER TABLE products ALTER COLUMN price DROP DEFAULT;

ALTER TABLE products DROP COLUMN unit_of_measure;

CREATE INDEX IF NOT EXISTS idx_products_name ON products(name);
CREATE INDEX IF NOT EXISTS idx_products_sku ON products(sku);
