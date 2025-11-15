package com.myiotproject.parking_api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.myiotproject.parking_api.entity.ParkingZone;


@Repository
public interface ParkingZoneRepository extends JpaRepository<ParkingZone, Integer> {
    
    Optional<ParkingZone> findByName(String name);
    
    Optional<ParkingZone> findBySensorId(String sensorId);
}