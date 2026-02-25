package com.example.DeviceManagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DeviceRequest {

    private String deviceName;
    private String partNumber;
    private String buildingName;
    private String deviceType;
    private int numOfSP;


}
