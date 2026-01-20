package com.example.androidProjee.controller;

import com.example.androidProjee.dto.FullDashboardDTO;
import com.example.androidProjee.dto.SensorStatusDTO;
import com.example.androidProjee.jwt.JwtUtil;
import com.example.androidProjee.repository.SensorRepository;
import com.example.androidProjee.repository.UserRepository;
import com.example.androidProjee.service.SensorService;
import com.example.androidProjee.service.SensorDataService;
import com.example.androidProjee.service.TuyaService;
import com.example.androidProjee.entity.Role;
import com.example.androidProjee.entity.SensorData;
import com.example.androidProjee.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/sensors")
public class SensorController {
    @Autowired
    private TuyaService tuyaService;
    private final SensorService sensorService;
    private final SensorDataService sensorDataService;
    private final UserRepository userRepository;
    private final SensorRepository sensorRepository;
    @Autowired
    public SensorController(SensorService sensorService, SensorDataService sensorDataService, UserRepository userRepository, SensorRepository sensorRepository) {
        this.sensorService = sensorService;
        this.sensorDataService = sensorDataService;
        this.userRepository = userRepository;
        this.sensorRepository = sensorRepository;
    }
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllSensors() {
        User user = getAuthenticatedUser();

        if (user.getRole() == Role.ADMIN) {
            return sensorService.getAllSensors();
        } else {
            return sensorService.getSensorsByOrganization((int)user.getKurumId());
        }
    }
    private User getAuthenticatedUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username);
    }
    @PostMapping("/addSensor")
    public ResponseEntity<?> addSensor(@RequestBody SensorData sensor) {


        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        User requester = userRepository.findByUsername(username);

        if (requester == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Kullanıcı bulunamadı.");
        }

        String userRole = requester.getRole().toString();

        if ("MANAGER".equalsIgnoreCase(userRole)) {

            int managerKurumId = requester.getKurumId();

            int targetKurumId = sensor.getKurumid();

            if (managerKurumId != targetKurumId) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("HATA: Sadece kendi kurumunuza sensör ekleyebilirsiniz!");
            }
        }

        SensorData savedSensor = sensorDataService.save(sensor);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedSensor);
    }

    @GetMapping("/{sensorCode}")
    public ResponseEntity<List<Map<String, Object>>> getSensorData(
            @PathVariable String sensorCode,
            @RequestParam(required = false, defaultValue = "1") int hours) {

        return sensorService.getSensorData(sensorCode, hours);
    }


    @GetMapping("/{sensorCode}/dates")
    public ResponseEntity<List<String>> getAvailableDates(@PathVariable String sensorCode) {
        return sensorService.getAvailableDates(sensorCode);
    }


    @GetMapping("/{sensorCode}/{selectedDate}/times")
    public ResponseEntity<List<String>> getAvailableTimes(
            @PathVariable String sensorCode, @PathVariable String selectedDate) {
        return sensorService.getAvailableTimes(sensorCode, selectedDate);
    }


    @GetMapping("/{sensorCode}/filter")
    public ResponseEntity<List<Map<String, Object>>> getFilteredSensorData(
            @PathVariable String sensorCode,
            @RequestParam String date,
            @RequestParam(required = false, defaultValue = "1") int hours) {
        return sensorService.getFilteredSensorData(sensorCode, date, hours);
    }
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getSensorSummary() {
        Map<String, Object> response = sensorService.getSensorSummary();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/myOrganization")
    public ResponseEntity<List<SensorData>> getSensorsByOrganizationid() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username);

        if (user == null) {
            return ResponseEntity.status(401).build();
        }

        long kurumId =  user.getKurumId();
        List<SensorData> sensors = (List<SensorData>) sensorService.getSensorsByOrganization((int) kurumId);

        return ResponseEntity.ok(sensors);
    }

    @GetMapping("/byOrganization")
    public ResponseEntity<List<Map<String, Object>>> getSensorsByOrganization(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).build();
        }

        String token = authHeader.substring(7);

        String username = JwtUtil.extractUsername(token);
        Role role = JwtUtil.extractRole(token);

        User user = userRepository.findByUsername(username);

        if (user == null) {
            return ResponseEntity.status(404).build();
        }

        if (role == Role.ADMIN) {
            return sensorService.getAllSensors();
        } else {
            List<Map<String, Object>> sensors = sensorRepository.findSensorsByOrganization(user.getKurumId());
            return ResponseEntity.ok(sensors);
        }
    }
    @GetMapping("/status")
    public ResponseEntity<List<SensorStatusDTO>> getSensorStatuses() {
            return sensorService.getAllSensorStatuses();
    }

    @GetMapping("/dashboard/full-analysis")
    public ResponseEntity<FullDashboardDTO> getFullDashboardAnalysis() {
        return ResponseEntity.ok(sensorService.getFullDashboardAnalysis());
    }


    @GetMapping("/camera-url")
    public ResponseEntity<Map<String, String>> getCameraUrl(@RequestParam String deviceId) {

        System.out.println("--------------------------------------------------");
        System.out.println("📡 DEBUG: /camera-url İsteği Geldi!");
        System.out.println("📡 DEBUG: İstenen Device ID: " + deviceId);

        String url = tuyaService.getStreamUrl(deviceId);

        System.out.println("📡 DEBUG: Servisten Dönen URL: " + url);
        System.out.println("--------------------------------------------------");

        if (url != null) {
            return ResponseEntity.ok(Collections.singletonMap("url", url));
        } else {
            return ResponseEntity.status(503).body(Collections.singletonMap("error", "Kamera uyanamadı."));
        }
    }

    @GetMapping("/camera-playback")
    public ResponseEntity<Map<String, String>> getCameraPlayback(
            @RequestParam String deviceId,
            @RequestParam long startTime,
            @RequestParam long endTime) {

        long startSeconds = startTime / 1000;
        long endSeconds = endTime / 1000;

        String url = tuyaService.getPlaybackUrl(deviceId, startSeconds, endSeconds);

        if (url != null) {
            return ResponseEntity.ok(Collections.singletonMap("url", url));
        } else {
            return ResponseEntity.status(404).body(Collections.singletonMap("error", "Kayıt bulunamadı."));
        }
    }

    @PostMapping("/camera/start")
    public ResponseEntity<String> startMove(
            @RequestParam String deviceId,
            @RequestParam String direction) {

        String cleanDeviceId = deviceId.replace("\"", "").replace("{", "").replace("}", "");
        String cleanDirection = direction.replace("\"", "").trim();

        String tuyaCode = "0";
        switch (cleanDirection.toUpperCase()) {
            case "UP":    tuyaCode = "0"; break;
            case "DOWN":  tuyaCode = "4"; break;
            case "LEFT":  tuyaCode = "6"; break;
            case "RIGHT": tuyaCode = "2"; break;
            default: return ResponseEntity.badRequest().body("Hatalı Yön");
        }

        tuyaService.startCameraMove(cleanDeviceId, tuyaCode);
        return ResponseEntity.ok("Hareket Başladı");
    }

    @PostMapping("/camera/stop")
    public ResponseEntity<String> stopMove(@RequestParam String deviceId) {

        String cleanDeviceId = deviceId.replace("\"", "").replace("{", "").replace("}", "");

        tuyaService.stopCameraMove(cleanDeviceId);
        return ResponseEntity.ok("Hareket Durduruldu");
    }
}
