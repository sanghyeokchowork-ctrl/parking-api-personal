package com.myiotproject.parking_api.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity 
@Table(name = "ParkingZone") 
@Data 
@NoArgsConstructor 
@AllArgsConstructor 
public class ParkingZone {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    private Integer id;

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @Column(name = "total_spots", nullable = false)
    private Integer totalSpots;
    
    @Column(name = "occupied_spots", nullable = false)
    private Integer occupiedSpots = 0; 
    
    @Column(name = "sensor_id", unique = true)
    private String sensorId;
}