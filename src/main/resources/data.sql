INSERT INTO users (username, email, gender, password)
VALUES
    ('johndoe', 'john.doe@example.com', 'MALE', 'password123'),
    ('janedoe', 'jane.doe@example.com', 'FEMALE', 'password456');



INSERT INTO sensors (mac_address, name, status, user_id)
VALUES
    ('00:1A:22:33:44:55', 'Living Room Sensor', 'ACTIVE', 1),
    ('00:1A:22:33:44:56', 'Kitchen Sensor', 'INACTIVE', 2);

INSERT INTO sensor_data (co_level, lpg_level, smoke_level, timestamp, mac_address)
VALUES
    -- Sensor 1: MAC Address 00:1A:22:33:44:55
    (0.02, 0.01, 0.05, '2024-12-01 08:00:00', '00:1A:22:33:44:55'),
    (0.03, 0.00, 0.02, '2024-12-01 09:00:00', '00:1A:22:33:44:55'),
    (0.04, 0.01, 0.06, '2024-12-01 10:00:00', '00:1A:22:33:44:55'),
    (0.05, 0.02, 0.07, '2024-12-01 11:00:00', '00:1A:22:33:44:55'),
    (0.06, 0.03, 0.08, '2024-12-01 12:00:00', '00:1A:22:33:44:55');