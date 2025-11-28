package com.example.remote.dao;

import com.example.remote.entity.Device;
import com.example.remote.entity.UpdateRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface UpdateRecordRepository extends JpaRepository<UpdateRecord, Long> {
    @Query("SELECT d FROM UpdateRecord d WHERE d.mac = :mac AND d.createTime >= :createTime")
    List<UpdateRecord> findByMacAndCreateTimeAfter(@Param("mac") String mac, @Param("createTime") Long createTime);
}
