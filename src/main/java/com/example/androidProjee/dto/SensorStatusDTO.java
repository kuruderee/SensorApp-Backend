package com.example.androidProjee.dto;

import java.time.LocalDateTime;

public class SensorStatusDTO {


    private int id;
    private String code;
    private String location;
    private double latitude;
    private double longitude;
    private int kurumid;
    private String sensor_type;
    private LocalDateTime lastDataTime;
    private boolean isActive;
    private String cameraDeviceId;

    public SensorStatusDTO () {}

    public SensorStatusDTO (int id, String code, String location, double latitude, double longitude, int kurumid, String sensor_type,String cameraDeviceId) {
        this.id = id;
        this.code = code;
        this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
        this.kurumid = kurumid;
        this.sensor_type = sensor_type;
        this.cameraDeviceId = cameraDeviceId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public int getKurumid() {
        return kurumid;
    }

    public void setKurumid(int kurumid) {
        this.kurumid = kurumid;
    }

    public String getSensor_type() {
        return sensor_type;
    }

    public void setSensor_type(String sensor_type) {
        this.sensor_type = sensor_type;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public LocalDateTime getLastDataTime() {
        return lastDataTime;
    }

    public void setLastDataTime(LocalDateTime lastDataTime) {
        this.lastDataTime = lastDataTime;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
    public String getCameraDeviceId() {
        return cameraDeviceId;
    }

    public void setCameraDeviceId(String cameraDeviceId) {
        this.cameraDeviceId = cameraDeviceId;
    }
}
