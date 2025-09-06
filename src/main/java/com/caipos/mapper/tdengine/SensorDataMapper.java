package com.caipos.mapper.tdengine;

import com.caipos.entity.tdengine.SensorData;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface SensorDataMapper {

    @Insert("INSERT INTO ${tableName} USING sensor_data TAGS(#{data.deviceId}, #{data.sensorId}, #{data.sensorType}, #{data.unit}) " +
            "VALUES(#{data.ts}, #{data.value}, #{data.status}, #{data.quality})")
    void insert(@Param("tableName") String tableName, @Param("data") SensorData data);

    @Select("SELECT * FROM ${tableName} WHERE device_id = #{deviceId} AND sensor_id = #{sensorId} " +
            "AND ts BETWEEN #{startTime} AND #{endTime} ORDER BY ts DESC LIMIT #{limit}")
    List<SensorData> queryByTimeRange(@Param("tableName") String tableName,
                                      @Param("deviceId") String deviceId,
                                      @Param("sensorId") String sensorId,
                                      @Param("startTime") LocalDateTime startTime,
                                      @Param("endTime") LocalDateTime endTime,
                                      @Param("limit") int limit);

    @Select("SELECT LAST(*) FROM ${tableName} WHERE device_id = #{deviceId} AND sensor_id = #{sensorId}")
    SensorData getLastData(@Param("tableName") String tableName,
                          @Param("deviceId") String deviceId,
                          @Param("sensorId") String sensorId);
}
