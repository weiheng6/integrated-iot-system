package com.caipos.mapper.tdengine;

import com.caipos.entity.tdengine.WarningRecord;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface WarningRecordMapper {

    @Insert("INSERT INTO ${tableName} USING warning_record TAGS(#{record.deviceId}, #{record.sensorId}) " +
            "VALUES(#{record.ts}, #{record.warningType}, #{record.content}, #{record.level}, #{record.status})")
    void insert(@Param("tableName") String tableName, @Param("record") WarningRecord record);

    @Update("UPDATE ${tableName} SET status = #{status} " +
            "WHERE device_id = #{deviceId} AND ts = #{ts}")
    void updateStatus(@Param("tableName") String tableName,
                     @Param("deviceId") String deviceId,
                     @Param("ts") String ts,
                     @Param("status") int status);
}
