package com.example.remote.dao;

import com.example.remote.entity.Device;
import com.example.remote.entity.DeviceButton;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeviceButtonRepository extends JpaRepository<DeviceButton, Long> {
    List<DeviceButton> findDeviceButtonByDeviceIdAndIsDelete(Long deviceId, int isDeleted);

    DeviceButton findDeviceButtonByIdAndDeviceId(long id, long deviceId);
}


