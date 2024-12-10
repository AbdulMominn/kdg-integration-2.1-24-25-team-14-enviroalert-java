DROP TABLE IF EXISTS sensor_data;
DROP TABLE IF EXISTS sensors;
DROP TABLE IF EXISTS users;

CREATE TABLE users
(
    user_id       INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username      VARCHAR(255) NOT NULL,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password      VARCHAR(255) NOT NULL,
    gender        VARCHAR(50) NOT NULL
);

CREATE TABLE sensors
(
    mac_address VARCHAR(255) PRIMARY KEY,
    name        VARCHAR(255),
    status      VARCHAR(255),
    user_id     INT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users (user_id) ON DELETE CASCADE
);

-- Create sensor_data table with a foreign key reference to sensors
CREATE TABLE sensor_data
(
    sensor_data_id  INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ip_address VARCHAR(100) NOT NULL ,
    co_level           REAL,
    lpg_level          REAL,
    smoke_level        REAL,
    timestamp          TIMESTAMP,
    mac_address VARCHAR(255),
    FOREIGN KEY (mac_address) REFERENCES sensors (mac_address) ON DELETE CASCADE
);

