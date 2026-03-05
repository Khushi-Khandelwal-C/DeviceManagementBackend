package com.example.DeviceManagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class DeviceCreation {
    private String deviceId;
    private String deviceName;
    private String buildingName;
    private String partNumber;
    private String deviceType;
    private int numOfSP;
    private List<String> spIds;
}
