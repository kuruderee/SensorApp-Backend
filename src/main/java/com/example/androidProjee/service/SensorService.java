package com.example.androidProjee.service;

import com.example.androidProjee.dto.FullDashboardDTO;
import com.example.androidProjee.dto.SensorStatusDTO;
import com.example.androidProjee.repository.OrganizationRepository;
import com.example.androidProjee.repository.SensorDataRepository;
import com.example.androidProjee.repository.SensorRepository;
import com.example.androidProjee.repository.UserRepository;
import com.example.androidProjee.entity.Organization;
import com.example.androidProjee.entity.Role;
import com.example.androidProjee.entity.SensorData;
import com.example.androidProjee.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SensorService {

    private final SensorRepository sensorRepository;
    private final SensorDataRepository sensorDataRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private OrganizationRepository organizationRepository; // Kurumları çekmek için


    @Autowired
    public SensorService(SensorRepository sensorRepository, SensorDataRepository sensorDataRepository) {
        this.sensorRepository = sensorRepository;
        this.sensorDataRepository = sensorDataRepository;
    }

    public ResponseEntity<List<Map<String, Object>>> getAllSensors() {
        return ResponseEntity.ok(sensorRepository.findAllSensors());
    }

    public ResponseEntity<List<Map<String, Object>>> getSensorData(String sensorCode, int hours) {
        return ResponseEntity.ok(sensorRepository.findSensorData(sensorCode, hours));
    }

    public ResponseEntity<List<String>> getAvailableDates(String sensorCode) {
        return ResponseEntity.ok(sensorRepository.findAvailableDates(sensorCode));
    }

    public ResponseEntity<List<String>> getAvailableTimes(String sensorCode, String selectedDate) {
        return ResponseEntity.ok(sensorRepository.findAvailableTimes(sensorCode, selectedDate));
    }

    public ResponseEntity<List<Map<String, Object>>> getFilteredSensorData(String sensorCode, String date, int hours) {
        return ResponseEntity.ok(sensorRepository.findFilteredSensorData(sensorCode, date, hours));
    }
    public ResponseEntity<List<Map<String, Object>>> getSensorsByOrganization(int organizationId) {
        return ResponseEntity.ok(sensorRepository.findSensorsByOrganizationId(organizationId));
    }


    public Map<String, Object> getSensorSummary() {
        List<Map<String, Object>> sensorTypes = sensorRepository.findSensorTypesSummary();
        int totalSensors = sensorRepository.getTotalSensorCount();

        Map<String, Object> response = new HashMap<>();
        response.put("sensorTypes", sensorTypes);
        response.put("totalSensors", totalSensors);
        return response;
    }

    public List<SensorData> getSensorsByOrganizationid(int organizationId) {

        return sensorDataRepository.findByKurumid(organizationId);
    }

    public ResponseEntity<List<SensorStatusDTO>> getAllSensorStatuses() {

        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByUsername(currentUsername);

        List<Map<String, Object>> sensorsRawData;

        if (currentUser.getRole() == Role.ADMIN) {
            sensorsRawData = sensorRepository.findAllSensors();
        } else {
            sensorsRawData = sensorRepository.findSensorsByOrganizationId(currentUser.getKurumId());
        }

        Map<String, LocalDateTime> lastReadingTimes = sensorRepository.findLastReadingTimeForAllSensors();
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);

        List<SensorStatusDTO> dtoList = sensorsRawData.stream().map(sensor -> {
            String sensorCode = (String) sensor.get("kod");
            int id = (int) sensor.get("id");
            String location = (String) sensor.get("lokasyon");
            String sensorType = (String) sensor.get("sensor_tipi");

            Object latObj = sensor.get("enlem");
            double latitude = (latObj != null) ? (double) latObj : 0.0;

            Object lonObj = sensor.get("boylam");
            double longitude = (lonObj != null) ? (double) lonObj : 0.0;

            Object kurumObj = sensor.get("kurum_id");
            int kurumId = (kurumObj != null) ? (int) kurumObj : 0;

            Object camIdObj = sensor.get("camera_device_id");
            String cameraDeviceId = (camIdObj != null) ? (String) camIdObj : null;

            SensorStatusDTO dto = new SensorStatusDTO(
                    id, sensorCode, location, latitude, longitude, kurumId, sensorType, cameraDeviceId
            );

            // Aktiflik kontrolü
            if (lastReadingTimes.containsKey(sensorCode)) {
                LocalDateTime lastTime = lastReadingTimes.get(sensorCode);
                if (lastTime != null) {
                    dto.setLastDataTime(lastTime);
                    dto.setActive(lastTime.isAfter(oneHourAgo));
                } else {
                    dto.setActive(false);
                }
            } else {
                dto.setActive(false);
            }

            return dto;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(dtoList);
    }

public FullDashboardDTO getFullDashboardAnalysis() {
    String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
    User currentUser = userRepository.findByUsername(currentUsername);

    List<SensorStatusDTO> fetchedSensors = this.getAllSensorStatuses().getBody();
    if (fetchedSensors == null) {
        fetchedSensors = new ArrayList<>();
    }

    FullDashboardDTO.UserStats userStats;
    FullDashboardDTO.GlobalSensorStats globalStats;
    List<FullDashboardDTO.OrganizationAnalysis> orgBreakdown = new ArrayList<>();

    long totalSensors = fetchedSensors.size();
    long activeSensors = fetchedSensors.stream().filter(SensorStatusDTO::isActive).count();
    long passiveSensors = totalSensors - activeSensors;
    int healthScore = (totalSensors > 0) ? (int) ((activeSensors * 100) / totalSensors) : 0;

    globalStats = new FullDashboardDTO.GlobalSensorStats(totalSensors, activeSensors, passiveSensors, healthScore);


    if (currentUser.getRole() == Role.ADMIN) {

        long totalUsers = userRepository.count();
        long adminCount = userRepository.countByRole(Role.ADMIN);
        long managerCount = userRepository.countByRole(Role.MANAGER);
        long personnelCount = userRepository.countByRole(Role.PERSONEL);
        userStats = new FullDashboardDTO.UserStats(totalUsers, adminCount, managerCount, personnelCount);

        List<Organization> organizations = organizationRepository.findAll();
        for (Organization org : organizations) {
            orgBreakdown.add(calculateOrgStats(org, fetchedSensors));
        }

    } else {

        int managerKurumId = currentUser.getKurumId();

        long myPersonnelCount = userRepository.countByKurumIdAndRole(managerKurumId, Role.PERSONEL);
        long myManagerCount = userRepository.countByKurumIdAndRole(managerKurumId, Role.MANAGER);
        userStats = new FullDashboardDTO.UserStats(myPersonnelCount + myManagerCount, 0, myManagerCount, myPersonnelCount);

        Organization managerOrg = organizationRepository.findById(managerKurumId)
                .orElseThrow(() -> new RuntimeException("Kurum Bulunamadı! ID: " + managerKurumId));

        orgBreakdown.add(calculateOrgStats(managerOrg, fetchedSensors));
    }

    return new FullDashboardDTO(userStats, globalStats, orgBreakdown);
}
    private FullDashboardDTO.OrganizationAnalysis calculateOrgStats(Organization org, List<SensorStatusDTO> allSensors) {
        long orgTotal = allSensors.stream().filter(s -> s.getKurumid() == org.getId()).count();
        long orgActive = allSensors.stream().filter(s -> s.getKurumid() == org.getId() && s.isActive()).count();

        return new FullDashboardDTO.OrganizationAnalysis(
                org.getId(),
                org.getOrganization_name(),
                orgTotal,
                orgActive
        );
    }


}

