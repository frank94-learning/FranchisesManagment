CREATE TABLE franchise (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(150) NOT NULL,
    CONSTRAINT uq_franchise_name UNIQUE (name)
);

CREATE TABLE branch (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    franchise_id UUID NOT NULL REFERENCES franchise(id) ON DELETE CASCADE,
    name VARCHAR(150) NOT NULL,
    CONSTRAINT uq_branch_franchise_name UNIQUE (franchise_id, name)
);

CREATE TABLE product (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    branch_id UUID NOT NULL REFERENCES branch(id) ON DELETE CASCADE,
    name VARCHAR(150) NOT NULL,
    stock INTEGER NOT NULL,
    CONSTRAINT chk_product_stock_non_negative CHECK (stock >= 0),
    CONSTRAINT uq_product_branch_name UNIQUE (branch_id, name)
);

-- Supports querying the top-stock product per branch efficiently
CREATE INDEX idx_product_branch_stock ON product (branch_id, stock DESC);
