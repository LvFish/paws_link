package com.example.remote.dao;

import com.example.remote.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface DeviceRepository extends JpaRepository<Device, Long> {
    List<Device> findDeviceByOpenIdAndIsDelete(String open_id, int isDelete);

    Device findDeviceByDeviceIdAndOpenId(long deviceId, String open_id);

    Device findDeviceByMacAndOpenIdAndIsDelete(String mac, String open_id, int isDelete);

    Device findDeviceByDeviceId(long deviceId);

    Device findFirstByMacAndIsDeleteOrderByDeviceIdAsc(String mac, int isDelete);

    List<Device> findByUpdateTimeAfterAndIsDelete(long updateTime, int isDelete);

    @Modifying
    @Query("UPDATE Device d SET d.updateTime = :updateTime, d.version = :version " +
            "WHERE d.mac = :mac AND d.isDelete = :isDelete")
    @Transactional
    int updateUpdateTimeAndVersionByMacAndIsDelete(
            String mac,
            String version,
            int isDelete,
            long updateTime
    );
}
