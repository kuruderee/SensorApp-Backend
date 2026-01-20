package com.example.androidProjee.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "sensor_verileri")
public class SensorData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(name = "kod")
    private String code;
    @Column(name = "lokasyon")
    private String location;
    @Column(name = "enlem")
    private double latitude;
    @Column(name = "boylam")
    private double longitude;
    @Column(name = "kurum_id")
    private int kurumid;
    @Column(name = "sensor_tipi")
    private String sensor_type;
    @Column(name = "camera_device_id")
    private String cameraDeviceId;

    public String getCameraDeviceId() {
        return cameraDeviceId;
    }

    public void setCameraDeviceId(String cameraDeviceId) {
        this.cameraDeviceId = cameraDeviceId;
    }
    public String getSensor_type() {
        return sensor_type;
    }

    public void setSensor_type(String sensor_type) {
        this.sensor_type = sensor_type;
    }


    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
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




    public int getKurumid() {
        return kurumid;
    }

    public void setKurumid(int kurumid) {
        this.kurumid = kurumid;
    }




}

