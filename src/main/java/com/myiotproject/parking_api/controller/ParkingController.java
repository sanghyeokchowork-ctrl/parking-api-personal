package com.myiotproject.parking_api.controller;

import com.myiotproject.parking_api.dto.SensorDataRequest;
import com.myiotproject.parking_api.entity.ParkingZone;
import com.myiotproject.parking_api.service.ParkingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // 이 클래스가 REST API를 처리하는 컨트롤러임을 지정
@RequestMapping("/api/v1") // 기본 URL 경로 설정 (예: /api/v1/zones)
@RequiredArgsConstructor // Lombok: final 필드를 사용하는 생성자를 자동 생성 (의존성 주입용)
public class ParkingController {

    private final ParkingService parkingService; // 서비스 계층 의존성 주입

    // ===============================================
    // 1. 주차 구역 (Zone) 관리 API (CRUD)
    // ===============================================

    /**
     * [POST] 새로운 주차 구역을 생성합니다.
     * 관리자 대시보드에서 사용됩니다.
     */
    @PostMapping("/zones")
    public ResponseEntity<ParkingZone> createZone(@RequestBody ParkingZone zone) {
        // 실제 구현 시, DTO를 사용하여 요청을 받는 것이 더 좋습니다.
        ParkingZone createdZone = parkingService.createZone(zone);
        return ResponseEntity.ok(createdZone);
    }

    /**
     * [GET] 모든 주차 구역 목록을 조회합니다.
     */
    @GetMapping("/zones")
    public ResponseEntity<List<ParkingZone>> getAllZones() {
        List<ParkingZone> zones = parkingService.getAllZones();
        return ResponseEntity.ok(zones);
    }
    
    // 추가로 GET /zones/{id}, PUT /zones/{id}, DELETE /zones/{id} 등이 필요합니다.

    // ===============================================
    // 2. 센서 연동 API (핵심!)
    // ===============================================

    /**
     * [POST] ESP32 센서로부터 주차 상태 업데이트를 받습니다.
     * 이 API는 센서가 주차 시작 시(START)와 종료 시(END)에 모두 호출합니다.
     */
    @PostMapping("/sensor/parking")
    public ResponseEntity<String> handleSensorUpdate(@RequestBody SensorDataRequest request) {
        // 실제 센서 데이터 처리 로직은 Service 계층에서 수행
        parkingService.processSensorUpdate(request);
        
        // 현재는 단순히 성공 메시지만 반환합니다.
        return ResponseEntity.ok("Sensor data processed successfully.");
    }
}