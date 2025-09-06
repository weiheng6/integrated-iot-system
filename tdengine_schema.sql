-- 创建TDengine数据库
CREATE DATABASE IF NOT EXISTS iot_tdengine KEEP 365 DAYS 10 BLOCKS 6;
USE iot_tdengine;

-- 传感器数据表
CREATE STABLE IF NOT EXISTS sensor_data (
    ts TIMESTAMP,
    value DOUBLE,
    status TINYINT,
    quality TINYINT
) TAGS (
    device_id NCHAR(32),
    sensor_id NCHAR(32),
    sensor_type NCHAR(16),
    unit NCHAR(8)
);

-- 设备控制记录表
CREATE STABLE IF NOT EXISTS control_record (
    ts TIMESTAMP,
    command NCHAR(64),
    param TEXT,
    status TINYINT,
    result TEXT,
    command_id NCHAR(64)
) TAGS (
    device_id NCHAR(32),
    operator NCHAR(32)
);

-- 预警记录表
CREATE STABLE IF NOT EXISTS warning_record (
    ts TIMESTAMP,
    warning_type TINYINT,
    content TEXT,
    level TINYINT,
    status TINYINT
) TAGS (
    device_id NCHAR(32),
    sensor_id NCHAR(32)
);

-- 设备状态表
CREATE STABLE IF NOT EXISTS device_status (
    ts TIMESTAMP,
    status TINYINT,
    signal_strength INT,
    battery_level INT,
    firmware_version NCHAR(16)
) TAGS (
    device_id NCHAR(32),
    device_type NCHAR(16)
);
