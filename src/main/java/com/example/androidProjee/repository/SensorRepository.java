package com.example.androidProjee.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class SensorRepository {

    private final JdbcTemplate projectJdbcTemplate;
    private final JdbcTemplate sensorVeriJdbcTemplate;

    @Autowired
    public SensorRepository(@Qualifier("projectJdbcTemplate") JdbcTemplate projectJdbcTemplate, @Qualifier("sensorVeriJdbcTemplate") JdbcTemplate sensorVeriJdbcTemplate) {
        this.projectJdbcTemplate = projectJdbcTemplate;
        this.sensorVeriJdbcTemplate = sensorVeriJdbcTemplate;
    }

    public List<Map<String, Object>> findAllSensors() {

        String query = "SELECT id, kod, lokasyon, sensor_tipi, enlem, boylam, kurum_id,camera_device_id FROM sensor_verileri";
        return projectJdbcTemplate.queryForList(query);
    }
    public List<Map<String, Object>> findSensorData(String sensorCode, int hours) {
        if (!sensorTableExists(sensorCode)) {
            throw new RuntimeException("Tablo bulunamadı: sensorVeri." + sensorCode);
        }
        String query = "SELECT * FROM sensorVeri." + sensorCode + " WHERE time >= NOW() - INTERVAL ? HOUR";
        return sensorVeriJdbcTemplate.queryForList(query, hours);
    }

    public List<String> findAvailableDates(String sensorCode) {
        if (!sensorTableExists(sensorCode)) {
            throw new RuntimeException("Tablo bulunamadı: sensorVeri." + sensorCode);
        }
        String query = "SELECT DISTINCT DATE(time) AS tarih FROM sensorVeri." + sensorCode + " ORDER BY tarih DESC";
        return sensorVeriJdbcTemplate.queryForList(query, String.class);
    }

    public List<String> findAvailableTimes(String sensorCode, String selectedDate) {
        if (!sensorTableExists(sensorCode)) {
            throw new RuntimeException("Tablo bulunamadı: sensorVeri." + sensorCode);
        }
        String query = "SELECT DISTINCT TIME(time) AS saat FROM sensorVeri." + sensorCode + " WHERE DATE(time) = ? ORDER BY saat ASC";
        return sensorVeriJdbcTemplate.queryForList(query, new Object[]{selectedDate}, String.class);
    }

    public List<Map<String, Object>> findFilteredSensorData(String sensorCode, String date, int hours) {
        if (!sensorTableExists(sensorCode)) {
            throw new RuntimeException("Tablo bulunamadı: sensorVeri." + sensorCode);
        }
        String query = "SELECT * FROM sensorVeri." + sensorCode +
                " WHERE time BETWEEN DATE_SUB(?, INTERVAL ? HOUR) AND ? ORDER BY time ASC";
        return sensorVeriJdbcTemplate.queryForList(query, date, hours, date);
    }

    private boolean sensorTableExists(String sensorCode) {
        String query = "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'sensorVeri' AND table_name = ?";
        Integer count = sensorVeriJdbcTemplate.queryForObject(query, new Object[]{sensorCode}, Integer.class);
        return count != null && count > 0;
    }
    public List<Map<String, Object>> findSensorsByOrganizationId(int organizationId) {
        String query = "SELECT id, kod, lokasyon, sensor_tipi, enlem, boylam, kurum_id, camera_device_id FROM sensor_verileri WHERE kurum_id = ?";
        return projectJdbcTemplate.queryForList(query, organizationId);
    }
    public List<Map<String, Object>> findSensorTypesSummary() {
        String query = "SELECT sensor_tipi, COUNT(*) AS sensor_sayisi FROM sensor_verileri GROUP BY sensor_tipi";
        return projectJdbcTemplate.queryForList(query);
    }

    public int getTotalSensorCount() {
        String query = "SELECT COUNT(*) FROM sensor_verileri";
        return projectJdbcTemplate.queryForObject(query, Integer.class);
    }

    public List<Map<String, Object>> findSensorsByOrganization(long organizationId) {
        String query = "SELECT id, kod, lokasyon, sensor_tipi, enlem, boylam FROM sensor_verileri WHERE organization_id = ?";
        return projectJdbcTemplate.queryForList(query, organizationId);
    }

    private List<String> findAllSensorTables() {
        String query = "SELECT table_name FROM information_schema.tables WHERE table_schema = 'sensorVeri'";
        return sensorVeriJdbcTemplate.queryForList(query, String.class);
    }

    public Map<String, LocalDateTime> findLastReadingTimeForAllSensors() {

        List<String> sensorTables = findAllSensorTables();

        if (sensorTables.isEmpty()) {
            return Map.of();
        }

        StringBuilder queryBuilder = new StringBuilder();
        for (int i = 0; i < sensorTables.size(); i++) {
            String tableName = sensorTables.get(i);

            queryBuilder.append("SELECT '").append(tableName).append("' AS sensor_code, MAX(time) AS last_time FROM sensorVeri.`").append(tableName).append("`");

            if (i < sensorTables.size() - 1) {
                queryBuilder.append(" UNION ALL ");
            }
        }

        String finalQuery = queryBuilder.toString();
        List<Map<String, Object>> results = sensorVeriJdbcTemplate.queryForList(finalQuery);

        return results.stream().collect(Collectors.toMap(row -> (String) row.get("sensor_code"), row -> (row.get("last_time") != null) ? (java.time.LocalDateTime) row.get("last_time") : null));
    }

}
