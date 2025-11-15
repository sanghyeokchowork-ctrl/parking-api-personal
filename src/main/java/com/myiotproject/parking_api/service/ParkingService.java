package com.myiotproject.parking_api.service;

import com.myiotproject.parking_api.dto.SensorDataRequest;
import com.myiotproject.parking_api.entity.ParkingRecord;
import com.myiotproject.parking_api.entity.ParkingZone;
import com.myiotproject.parking_api.repository.ParkingRecordRepository;
import com.myiotproject.parking_api.repository.ParkingZoneRepository;
import com.myiotproject.parking_api.repository.UserRepository;
import jakarta.transaction.Transactional; // 데이터베이스 변경 작업에 사용
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service // 이 클래스가 서비스(비즈니스 로직) 계층임을 지정
@RequiredArgsConstructor // Lombok: final 필드에 대한 생성자 자동 생성 (Repository 주입용)
public class ParkingService {

    // Repository 의존성 주입 (DB와 소통하는 통로)
    private final ParkingZoneRepository zoneRepository;
    private final ParkingRecordRepository recordRepository;
    // private final UserRepository userRepository; // 사용자 인증은 추후 구현

    // ===============================================
    // 1. 주차 구역 (Zone) 관리 로직 (CRUD)
    // ===============================================
    
    // 주차 구역 생성
    @Transactional
    public ParkingZone createZone(ParkingZone zone) {
        // 실제 구현 시, 이름 중복 검사 등의 유효성 검사가 필요합니다.
        return zoneRepository.save(zone);
    }
    
    // 모든 주차 구역 조회
    public List<ParkingZone> getAllZones() {
        return zoneRepository.findAll();
    }
    
    // ===============================================
    // 2. 센서 데이터 처리 로직 (가장 핵심)
    // ===============================================

    /**
     * 센서로부터 받은 주차 상태 변경 데이터를 처리합니다.
     * @param request 센서가 보낸 데이터 (sensorId, action, timestamp)
     */
    @Transactional
    public void processSensorUpdate(SensorDataRequest request) {
        
        // 1. 해당 센서가 연결된 주차 구역(Zone)을 찾습니다.
        ParkingZone zone = zoneRepository.findBySensorId(request.getSensorId())
                .orElseThrow(() -> new NoSuchElementException("존재하지 않는 센서 ID입니다: " + request.getSensorId()));

        String action = request.getAction().toUpperCase();
        
        if ("START".equals(action)) {
            handleParkingStart(zone, request);
        } else if ("END".equals(action)) {
            handleParkingEnd(zone, request);
        } else {
            throw new IllegalArgumentException("유효하지 않은 Action 값입니다: " + request.getAction());
        }
    }

    // 주차 시작 처리 로직
    private void handleParkingStart(ParkingZone zone, SensorDataRequest request) {
        // 1. 혹시 이 센서에 이미 기록이 남아있다면(이중 시작 방지) 처리 로직 필요
        if (recordRepository.findFirstBySensorIdAndEndTimeIsNullOrderByStartTimeDesc(request.getSensorId()).isPresent()) {
             System.out.println("경고: 이미 주차 중인 상태에서 START 요청이 들어왔습니다.");
             return;
        }

        // 2. 새로운 주차 기록 생성
        ParkingRecord newRecord = new ParkingRecord();
        newRecord.setZone(zone); // FK 연결
        newRecord.setSensorId(request.getSensorId());
        newRecord.setVehicleNumber(request.getVehicleNumber());
        newRecord.setStartTime(request.getTimestamp());
        
        // 3. 기록 저장
        recordRepository.save(newRecord);
        
        // 4. 구역 정보 업데이트: 현재 주차 대수 증가
        zone.setOccupiedSpots(zone.getOccupiedSpots() + 1);
        zoneRepository.save(zone);
        
        System.out.println("주차 시작 기록이 저장되었습니다. Zone: " + zone.getName());
    }

    // 주차 종료 처리 로직
    private void handleParkingEnd(ParkingZone zone, SensorDataRequest request) {
        // 1. 이 센서의 미완료된 주차 기록(EndTime이 null인 기록)을 찾습니다.
        ParkingRecord record = recordRepository.findFirstBySensorIdAndEndTimeIsNullOrderByStartTimeDesc(request.getSensorId())
                .orElseThrow(() -> new NoSuchElementException("종료할 미완료 주차 기록이 없습니다."));

        // 2. 종료 시간 기록
        record.setEndTime(request.getTimestamp());
        
        // 3. 주차 시간 계산 (2단계 역할인 '요금 계산' 로직을 여기에 임시로 추가합니다.)
        Duration duration = Duration.between(record.getStartTime(), record.getEndTime());
        long totalMinutes = duration.toMinutes();

        // 요금 계산 로직 (시간당 6,000원, 분 단위 반올림)
        double ratePerHour = 6000.0;
        double cost = (totalMinutes / 60.0) * ratePerHour;
        
        // 반올림 및 정수로 변환
        int calculatedFee = (int) Math.round(cost); 

        record.setCalculatedFee(calculatedFee);
        record.setIsPaid(false); // 결제는 나중에 처리

        // 4. 기록 업데이트 저장
        recordRepository.save(record);
        
        // 5. 구역 정보 업데이트: 현재 주차 대수 감소
        zone.setOccupiedSpots(zone.getOccupiedSpots() - 1);
        zoneRepository.save(zone);

        System.out.println("주차 종료 기록이 업데이트되었습니다. 총 요금: " + calculatedFee + "원");
    }
}