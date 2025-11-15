package com.myiotproject.parking_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.myiotproject.parking_api.entity.ParkingRecord;


@Repository
public interface ParkingRecordRepository extends JpaRepository<ParkingRecord, Long> {
    
    // 특정 구역(zone)에서 아직 주차가 종료되지 않은 기록을 찾는 메서드
    List<ParkingRecord> findByZoneIdAndEndTimeIsNull(Integer zoneId);
    
    // 특정 센서 ID로 아직 주차가 종료되지 않은 기록을 찾는 메서드 (센서 통신 시 유용)
    Optional<ParkingRecord> findFirstBySensorIdAndEndTimeIsNullOrderByStartTimeDesc(String sensorId);
}