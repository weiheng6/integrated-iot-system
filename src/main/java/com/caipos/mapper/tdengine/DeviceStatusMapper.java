package com.caipos.mapper.tdengine;

import com.caipos.entity.tdengine.DeviceStatus;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface DeviceStatusMapper {

    @Insert("INSERT INTO ${tableName} USING device_status TAGS(#{status.deviceId}, #{status.deviceType}) " +
            "VALUES(#{status.ts}, #{status.status}, #{status.signalStrength}, #{status.batteryLevel}, #{status.firmwareVersion})")
    void insert(@Param("tableName") String tableName, @Param("status") DeviceStatus status);

    @Select("SELECT LAST(*) FROM ${tableName} WHERE device_id = #{deviceId}")
    DeviceStatus getLastStatus(@Param("tableName") String tableName,
                              @Param("deviceId") String deviceId);
}
