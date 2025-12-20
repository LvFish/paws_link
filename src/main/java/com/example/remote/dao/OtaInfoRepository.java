package com.example.remote.dao;

import com.example.remote.entity.OtaInfo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OtaInfoRepository extends JpaRepository<OtaInfo, Long> {
    OtaInfo findFirstByIsDeleteOrderByIdAsc(long isDelete);
}