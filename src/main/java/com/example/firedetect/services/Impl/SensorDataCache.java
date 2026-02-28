package com.example.firedetect.services.Impl;

import com.example.firedetect.entity.SensorData1;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class SensorDataCache {
    // 只保存最后一条数据
    private final ConcurrentMap<String, SensorData1> ipToDataMap = new ConcurrentHashMap<>();

    public void update(String ip, SensorData1 data) {
        ipToDataMap.put(ip, data);
    }

    public SensorData1 getData(String ip) {
        return ipToDataMap.get(ip);
    }

    public Set<String> getAllHosts() {
        return ipToDataMap.keySet();
    }
}

