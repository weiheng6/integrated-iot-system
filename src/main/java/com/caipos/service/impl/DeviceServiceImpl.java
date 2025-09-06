package com.caipos.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.caipos.constant.CommonConstants;
import com.caipos.constant.RedisConstants;
import com.caipos.entity.mysql.Device;
import com.caipos.mapper.mysql.DeviceMapper;
import com.caipos.service.DeviceService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DeviceServiceImpl extends ServiceImpl<DeviceMapper, Device> implements DeviceService {

    private final RedisTemplate<String, Object> redisTemplate;

    public DeviceServiceImpl(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public boolean isDeviceOnline(String deviceId) {
        // 先从Redis中检查
        Boolean hasKey = redisTemplate.hasKey(RedisConstants.DEVICE_STATUS_PREFIX + deviceId);
        if (hasKey != null && hasKey) {
            return true;
        }
        
        // Redis中没有则从数据库中检查
        Device device = getById(deviceId);
        if (device == null) {
            return false;
        }
        
        return device.getStatus() == CommonConstants.DEVICE_STATUS_ONLINE;
    }

    @Override
    public void updateDeviceStatus(String deviceId, int status) {
        // 更新Redis缓存
        String redisKey = RedisConstants.DEVICE_STATUS_PREFIX + deviceId;
        if (status == CommonConstants.DEVICE_STATUS_ONLINE) {
            redisTemplate.opsForValue().set(redisKey, status, 
                    RedisConstants.DEVICE_HEARTBEAT_EXPIRE, java.util.concurrent.TimeUnit.SECONDS);
            redisTemplate.opsForSet().add(RedisConstants.DEVICE_ONLINE_SET, deviceId);
        } else {
            redisTemplate.delete(redisKey);
            redisTemplate.opsForSet().remove(RedisConstants.DEVICE_ONLINE_SET, deviceId);
        }
        
        // 更新数据库
        Device device = new Device();
        device.setDeviceId(deviceId);
        device.setStatus(status);
        if (status == CommonConstants.DEVICE_STATUS_ONLINE) {
            device.setLastOnlineTime(LocalDateTime.now());
        }
        baseMapper.update(device, new QueryWrapper<Device>().eq("device_id", deviceId));
    }

    @Override
    public List<Device> getOnlineDevices() {
        // 从Redis获取在线设备ID
        Set<Object> onlineDeviceIds = redisTemplate.opsForSet().members(RedisConstants.DEVICE_ONLINE_SET);
        if (onlineDeviceIds == null || onlineDeviceIds.isEmpty()) {
            return List.of();
        }
        
        // 查询在线设备信息
        List<String> deviceIds = onlineDeviceIds.stream()
                .map(String::valueOf)
                .collect(Collectors.toList());
        
        return baseMapper.selectList(new QueryWrapper<Device>()
                .in("device_id", deviceIds));
    }

    @Override
    public Long getLastOnlineTime(String deviceId) {
        Device device = baseMapper.selectOne(new QueryWrapper<Device>()
                .eq("device_id", deviceId)
                .select("last_online_time"));
        
        if (device == null || device.getLastOnlineTime() == null) {
            return 0L;
        }
        
        return device.getLastOnlineTime().toEpochSecond(ZoneOffset.of("+8"));
    }

    @Override
    public void updateLastOnlineTime(String deviceId) {
        Device device = new Device();
        device.setDeviceId(deviceId);
        device.setLastOnlineTime(LocalDateTime.now());
        baseMapper.update(device, new QueryWrapper<Device>().eq("device_id", deviceId));
    }
}
