package com.caipos.mapper.tdengine;

import com.caipos.entity.tdengine.ControlRecord;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ControlRecordMapper {

    @Insert("INSERT INTO ${tableName} USING control_record TAGS(#{record.deviceId}, #{record.operator}) " +
            "VALUES(#{record.ts}, #{record.command}, #{record.param}, #{record.status}, #{record.result})")
    void insert(@Param("tableName") String tableName, @Param("record") ControlRecord record);

    @Update("UPDATE ${tableName} SET status = #{status}, result = #{result} " +
            "WHERE command_id = #{commandId} AND device_id = #{deviceId}")
    void updateStatusAndResult(@Param("tableName") String tableName,
                              @Param("deviceId") String deviceId,
                              @Param("commandId") String commandId,
                              @Param("status") int status,
                              @Param("result") String result);
}
