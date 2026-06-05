-- Run this once manually: CREATE EXTENSION IF NOT EXISTS vector;

INSERT INTO product (sku, name, description, category, price, unit, stock_quantity, in_stock) VALUES
('P001', 'Paneer', 'Fresh cottage cheese block', 'dairy', 120.00, '200g', 10, true),
('P002', 'Tofu', 'Organic firm tofu', 'protein', 95.00, '200g', 8, true),
('P003', 'Heavy Cream', '35% milk fat', 'dairy', 85.00, '200ml', 0, false),
('P004', 'Coconut Milk', 'First press, thick', 'dairy_alternative', 60.00, '400ml', 5, true),
('P005', 'Butter', 'Salted butter', 'dairy', 55.00, '100g', 3, false),
('P006', 'Ghee', 'Clarified butter', 'dairy', 250.00, '500ml', 12, true),
('P007', 'Tomato', 'Ripe red tomatoes', 'vegetable', 40.00, 'kg', 20, true),
('P008', 'Onion', 'Red onions', 'vegetable', 30.00, 'kg', 15, true),
('P009', 'Ginger Garlic Paste', 'Fresh paste', 'spice', 45.00, '100g', 7, true),
('P010', 'Cumin Powder', 'Ground cumin', 'spice', 35.00, '50g', 10, true);