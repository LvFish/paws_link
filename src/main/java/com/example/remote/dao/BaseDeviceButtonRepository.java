package com.example.remote.dao;

import com.example.remote.entity.BaseDevice;
import com.example.remote.entity.BaseDeviceButton;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BaseDeviceButtonRepository extends JpaRepository<BaseDeviceButton, Long> {

    List<BaseDeviceButton> findBaseDeviceButtonByBaseDeviceIdAndIsDelete(long baseDeviceId, int isDelete);

    List<BaseDeviceButton> findBaseDeviceButtonByBaseDeviceIdInAndIsDelete(List<Long> baseDeviceIds, int isDelete);

    BaseDeviceButton findBaseDeviceButtonById(long id);
}
