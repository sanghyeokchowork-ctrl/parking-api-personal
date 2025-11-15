package com.myiotproject.parking_api.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

/**
 * ESP32 센서로부터 수신할 JSON 데이터 모델
 * (ESP32 코드를 START/END 액션을 보내도록 수정해야 합니다.)
 */
@Data // Lombok: Getter, Setter 등을 자동 생성
public class SensorDataRequest {
    
    private String sensorId;    // 예: "ultrasonic1"
    private String action;      // "START" 또는 "END"
    private String vehicleNumber = "UNKNOWN"; // 주차 기록에 남길 차량 번호 (추후 보완)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp; // 센서에서 보낸 시각 정보
}