USE campus_maintenance;

INSERT INTO categories (name, description) VALUES
('Electrical', 'Lights, sockets and electrical faults'),
('Air Conditioning', 'Cooling and ventilation problems'),
('Furniture', 'Desks, chairs and other furniture'),
('IT Equipment', 'Computers and classroom equipment'),
('Other', 'Other campus facility problems')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO users (full_name, email, password, role)
VALUES ('Maintenance Administrator', 'admin@gmail.com', '$2y$10$.brSAXjXtkCj93sjeRx.N.6LzmeG1ntWQk6M9QQ7ISuyomF8xg9kW', 'ADMIN')
ON DUPLICATE KEY UPDATE email = VALUES(email);
