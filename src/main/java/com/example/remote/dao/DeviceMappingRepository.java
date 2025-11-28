package com.example.remote.dao;

import com.example.remote.entity.BaseDevice;
import com.example.remote.entity.DeviceMapping;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeviceMappingRepository extends JpaRepository<DeviceMapping, Long> {

    List<DeviceMapping> findDeviceMappingByDeviceIdAndIsDelete(long deviceId, int isDelete);

    DeviceMapping findDeviceMappingById(long id);

    DeviceMapping findDeviceMappingByDeviceIdAndBaseId(long deviceId, long baseId);
}
