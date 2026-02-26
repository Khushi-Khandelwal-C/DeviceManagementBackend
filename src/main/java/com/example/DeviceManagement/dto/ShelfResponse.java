package com.example.DeviceManagement.dto;

import lombok.Data;

@Data
public class ShelfResponse {
    private String shelfId;
    private String shelfName;
    private String partNumber;

    private String shelfPosition;
    private String deviceId;

}
