package com.example.remote.dao;

import com.example.remote.entity.BaseDevice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BaseDeviceRepository extends JpaRepository<BaseDevice, Long> {

    List<BaseDevice> findDeviceButtonBaseDeviceByIsDelete(int isDelete);
}
