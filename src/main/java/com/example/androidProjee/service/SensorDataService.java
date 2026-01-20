package com.example.androidProjee.service;

import com.example.androidProjee.repository.SensorDataRepository;
import com.example.androidProjee.entity.Role;
import com.example.androidProjee.entity.SensorData;
import com.example.androidProjee.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class SensorDataService {

    @Autowired
    private SensorDataRepository sensorDataRepository;

    public Map<String, Object> addSensorLogic(User user, SensorData sensorData) {
        Map<String, Object> result = new HashMap<>();

        if (user.getRole() == Role.ADMIN) {
            sensorDataRepository.save(sensorData);
            result.put("status", 200);
            result.put("message", "Sensör başarıyla eklendi (Admin)");
            return result;
        }

        if (user.getRole() == Role.MANAGER) {
            if (sensorData.getKurumid() == user.getKurumId()) {
                sensorDataRepository.save(sensorData);
                result.put("status", 200);
                result.put("message", "Sensör başarıyla eklendi (Manager)");
                return result;
            } else {
                result.put("status", 403);
                result.put("error", "Sadece bağlı olduğunuz kuruma sensör ekleyebilirsiniz!");
                return result;
            }
        }

        result.put("status", 403);
        result.put("error", "Sensör ekleme yetkiniz bulunmamaktadır!");
        return result;
    }

    public List<SensorData> getAllSensors() {
        return sensorDataRepository.findAll();
    }

    public SensorData updateSensor(Integer id, SensorData newData) {
        Optional<SensorData> optionalSensor = sensorDataRepository.findById(id);

        if (optionalSensor.isEmpty()) {
            return null; //
        }

        SensorData existing = optionalSensor.get();

        existing.setCode(newData.getCode());
        existing.setLocation(newData.getLocation());
        existing.setLatitude(newData.getLatitude());
        existing.setLongitude(newData.getLongitude());
        existing.setKurumid(newData.getKurumid());
        existing.setSensor_type(newData.getSensor_type());

        return sensorDataRepository.save(existing);
    }

    public SensorData save(SensorData sensorData) {
        return sensorDataRepository.save(sensorData);
    }
}

