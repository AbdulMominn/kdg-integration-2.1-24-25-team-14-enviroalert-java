INSERT INTO users (username, email, gender, password)
VALUES
    ('johndoe', 'john.doe@example.com', 'MALE', 'password123'),
    ('janedoe', 'jane.doe@example.com', 'FEMALE', 'password456');



INSERT INTO sensors (mac_address, name, status, user_id)
VALUES
    ('00:1A:22:33:44:55', 'Living Room Sensor', 'ACTIVE', 1),
    ('00:1A:22:33:44:56', 'Kitchen Sensor', 'INACTIVE', 2);

-- Insert sensor data linked to sensors
INSERT INTO sensor_data (co_level, lpg_level, smoke_level, timestamp, mac_address)
VALUES
    (0.02, 0.01, 0.05, '2024-12-01 08:00:00', '00:1A:22:33:44:55'),
    (0.03, 0.00, 0.02, '2024-12-01 09:00:00', '00:1A:22:33:44:55');
