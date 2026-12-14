-- Sample seed data for local / Supabase testing.
-- Safe to re-run: uses ON CONFLICT DO NOTHING based on unique name constraints.
-- Run manually in Supabase SQL Editor or via psql (not managed by Flyway).

INSERT INTO franchise (name)
VALUES
    ('Burger King'),
    ('Coffee House')
ON CONFLICT (name) DO NOTHING;

INSERT INTO branch (franchise_id, name)
SELECT f.id, b.name
FROM franchise f
JOIN (VALUES
    ('Burger King', 'Sucursal Centro'),
    ('Burger King', 'Sucursal Norte'),
    ('Burger King', 'Sucursal Sur'),
    ('Coffee House', 'Sede Chapinero'),
    ('Coffee House', 'Sede Poblado')
) AS b(franchise_name, name)
  ON f.name = b.franchise_name
ON CONFLICT (franchise_id, name) DO NOTHING;

INSERT INTO product (branch_id, name, stock)
SELECT b.id, p.name, p.stock
FROM branch b
JOIN franchise f ON f.id = b.franchise_id
JOIN (VALUES
    ('Burger King', 'Sucursal Centro', 'Whopper', 45),
    ('Burger King', 'Sucursal Centro', 'Papas Grandes', 80),
    ('Burger King', 'Sucursal Centro', 'Malteada', 20),
    ('Burger King', 'Sucursal Norte', 'Whopper', 60),
    ('Burger King', 'Sucursal Norte', 'Nuggets x10', 60),
    ('Burger King', 'Sucursal Norte', 'Refresco', 30),
    ('Coffee House', 'Sede Chapinero', 'Espresso', 100),
    ('Coffee House', 'Sede Chapinero', 'Croissant', 35),
    ('Coffee House', 'Sede Poblado', 'Latte', 50),
    ('Coffee House', 'Sede Poblado', 'Muffin', 75)
) AS p(franchise_name, branch_name, name, stock)
  ON f.name = p.franchise_name AND b.name = p.branch_name
ON CONFLICT (branch_id, name) DO NOTHING;
