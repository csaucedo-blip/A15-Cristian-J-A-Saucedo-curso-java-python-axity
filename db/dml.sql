-- =========================================================
-- Sistema de Renta de Vehiculos - DML (datos iniciales)
-- ON CONFLICT DO NOTHING evita duplicados si se corre otra vez
-- =========================================================

-- Empleados
-- Password de los dos empleados: empleado123 (guardado con BCrypt)
INSERT INTO employee (employee_number, full_name, birth_date, phone, password, role)
VALUES
 ('EMP001', 'Juan Perez Lopez',     '1995-04-12', '5512345678',
  '$2a$10$sMk7zX1UNgHymAXwtuUBQ.FGVJ0gfEFTD80dAsnk2Lu6ZgH4/g6Om', 'EMPLOYEE'),
 ('EMP002', 'Maria Gonzalez Ruiz',  '1992-09-30', '5587654321',
  '$2a$10$sMk7zX1UNgHymAXwtuUBQ.FGVJ0gfEFTD80dAsnk2Lu6ZgH4/g6Om', 'EMPLOYEE')
ON CONFLICT (employee_number) DO NOTHING;

-- Categorias
INSERT INTO category (name, description, base_rate)
VALUES
 ('Economico', 'Autos compactos de bajo consumo', 450.00),
 ('Sedan',     'Autos medianos para 5 personas',  650.00),
 ('SUV',       'Camionetas amplias',              950.00)
ON CONFLICT (name) DO NOTHING;

-- Vehiculos
INSERT INTO vehicle (plate, brand, model, year, color, daily_rate, status, category_id)
VALUES
 ('ABC-123-A', 'Nissan',     'March',   2022, 'Blanco', 450.00, 'DISPONIBLE',       (SELECT id FROM category WHERE name = 'Economico')),
 ('ABC-124-A', 'Chevrolet',  'Aveo',    2023, 'Gris',   480.00, 'DISPONIBLE',       (SELECT id FROM category WHERE name = 'Economico')),
 ('DEF-456-B', 'Toyota',     'Corolla', 2023, 'Negro',  650.00, 'DISPONIBLE',       (SELECT id FROM category WHERE name = 'Sedan')),
 ('DEF-457-B', 'Volkswagen', 'Jetta',   2021, 'Rojo',   620.00, 'EN_MANTENIMIENTO', (SELECT id FROM category WHERE name = 'Sedan')),
 ('GHI-789-C', 'Mazda',      'CX-5',    2024, 'Azul',   950.00, 'DISPONIBLE',       (SELECT id FROM category WHERE name = 'SUV')),
 ('GHI-790-C', 'Kia',        'Sportage',2022, 'Blanco', 900.00, 'DISPONIBLE',       (SELECT id FROM category WHERE name = 'SUV'))
ON CONFLICT (plate) DO NOTHING;

-- Clientes (solo se insertan si la tabla esta vacia)
INSERT INTO customer (full_name, address, birth_date, phone)
SELECT * FROM (VALUES
 ('Carlos Hernandez Diaz', 'Av. Insurgentes Sur 1234, CDMX',    DATE '1988-02-15', '5511122233'),
 ('Ana Martinez Soto',     'Calle Reforma 45, Toluca, Edo. Mex', DATE '1999-07-08', '7223344556'),
 ('Luis Ramirez Torres',   'Blvd. Puerto Aereo 300, CDMX',       DATE '1975-11-21', '5599887766')
) AS c(full_name, address, birth_date, phone)
WHERE NOT EXISTS (SELECT 1 FROM customer);
