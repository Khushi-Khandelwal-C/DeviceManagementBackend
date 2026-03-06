package com.example.DeviceManagement.dto;

import lombok.Data;

@Data
public class ShelfSummary {
    private String shelfId;
    private String shelfName;
    private String partNumber;

    private String deviceName;
    private String shelfPositionId;
}
