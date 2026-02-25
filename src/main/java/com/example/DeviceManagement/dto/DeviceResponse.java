package com.example.DeviceManagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class DeviceResponse {
    private String deviceId;
    private String deviceName;
    private int numOfSP;
    private List<String> shelfPositionIds;

}
