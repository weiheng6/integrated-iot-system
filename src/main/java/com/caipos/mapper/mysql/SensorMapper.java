package com.caipos.mapper.mysql;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.caipos.entity.mysql.Sensor;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SensorMapper extends BaseMapper<Sensor> {
}
