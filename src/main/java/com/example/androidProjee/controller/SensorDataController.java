package com.example.androidProjee.controller;

import com.example.androidProjee.service.SensorDataService;
import com.example.androidProjee.entity.SensorData;
import com.example.androidProjee.entity.User;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/sensorData")
public class SensorDataController {

    private final SensorDataService sensorDataService;

    public SensorDataController(SensorDataService sensorDataService) {
        this.sensorDataService = sensorDataService;
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, String>> addSensor(@RequestBody SensorData sensorData) {
        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        Map<String, Object> serviceResult = sensorDataService.addSensorLogic(user, sensorData);

        int status = (int) serviceResult.get("status");
        Map<String, String> response = new HashMap<>();

        if (status == 200) {
            response.put("message", (String) serviceResult.get("message"));
            return ResponseEntity.ok(response);
        } else {
            response.put("error", (String) serviceResult.get("error"));
            return ResponseEntity.status(status).body(response);
        }
    }

    @PostMapping("/allSensorData")
    public ResponseEntity<List<SensorData>> getAllSensorData() {
        return ResponseEntity.ok(sensorDataService.getAllSensors());
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateSensorData(@PathVariable Integer id, @RequestBody SensorData newData) {
        SensorData updatedSensor = sensorDataService.updateSensor(id, newData);

        if (updatedSensor == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Sensor not found");
        }

        return ResponseEntity.ok(updatedSensor);
    }
}


