package com.example.DeviceManagement.dto;

import lombok.Data;

@Data
public class Device {
    private String id;
    private String deviceName;
    private String partNumber;
    private String buildingName;
    private String deviceType;
    private int numOfSP;


}
