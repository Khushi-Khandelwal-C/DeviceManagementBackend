package com.example.DeviceManagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ShelfResponse {
    private String shelfId;
    private String shelfName;
    private String partNumber;
//    private String deviceName;
//    private String shelfPositionId; //store which id is used for that shelf



}
