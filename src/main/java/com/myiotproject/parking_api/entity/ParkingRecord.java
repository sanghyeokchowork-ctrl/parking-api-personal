package com.myiotproject.parking_api.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 주차 기록 (ParkingRecord) 엔티티
 * 주차 시작/종료 시간 및 정산 기록의 핵심입니다.
 */
@Entity
@Table(name = "ParkingRecord")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParkingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // 기록이 많을 수 있으므로 기본 키는 Long 타입으로 설정

    // 주차 구역과의 관계 설정 (Foreign Key)
    @ManyToOne(fetch = FetchType.LAZY) // 지연 로딩 (필요할 때만 조회)
    @JoinColumn(name = "zone_id", nullable = false) // DB의 zone_id 컬럼과 매핑
    private ParkingZone zone;

    // 센서 통신을 위해 센서 ID를 직접 저장 (선택 사항)
    @Column(name = "sensor_id")
    private String sensorId;

    // 차량 번호 (ESP32가 전송하는 데이터를 받을 때 임시로 사용)
    @Column(name = "vehicle_number", nullable = false)
    private String vehicleNumber = "UNKNOWN";

    // 주차 시작 시각
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    // 주차 종료 시각 (종료 시 업데이트됨)
    @Column(name = "end_time")
    private LocalDateTime endTime;

    // 결제 완료 여부 (2단계 역할이 담당)
    @Column(name = "is_paid", nullable = false)
    private Boolean isPaid = false;

    // 계산된 요금 (2단계 역할이 담당)
    @Column(name = "calculated_fee")
    private Integer calculatedFee = 0;
}