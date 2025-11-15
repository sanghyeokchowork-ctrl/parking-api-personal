package com.myiotproject.parking_api.config; // ⬅️ 언더바 _api 추가

import com.myiotproject.parking_api.entity.ParkingZone; // ⬅️ 언더바 _api 추가
import com.myiotproject.parking_api.entity.User; // ⬅️ 언더바 _api 추가
import com.myiotproject.parking_api.repository.ParkingZoneRepository; // ⬅️ 언더바 _api 추가
import com.myiotproject.parking_api.repository.UserRepository; // ⬅️ 언더바 _api 추가
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {
// ... (나머지 코드는 이전과 동일)

    private final UserRepository userRepository;
    private final ParkingZoneRepository zoneRepository;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // 이 코드가 실행되려면 User와 ParkingZone 엔티티 및 Repository가 미리 작성되어 있어야 합니다.
        loadInitialUsers();
        loadInitialParkingZones();
    }

    private void loadInitialUsers() {
        Optional<User> adminUser = userRepository.findByUsername("admin");
        
        if (adminUser.isEmpty()) {
            User user = new User();
            user.setUsername("admin");
            user.setPassword("{noop}adminpass"); 
            user.setRole("ADMIN");
            userRepository.save(user);
            System.out.println("초기 관리자 계정 생성됨: admin/adminpass");
        }
    }

    private void loadInitialParkingZones() {
        Optional<ParkingZone> zone1 = zoneRepository.findByName("A-Zone-1");

        if (zone1.isEmpty()) {
            ParkingZone zone = new ParkingZone();
            zone.setName("A-Zone-1");
            zone.setTotalSpots(1); 
            zone.setOccupiedSpots(0);
            zone.setSensorId("ultrasonic1"); 
            zoneRepository.save(zone);
            System.out.println("초기 주차 구역 생성됨: A-Zone-1 (센서 ID: ultrasonic1)");
        }
    }
}