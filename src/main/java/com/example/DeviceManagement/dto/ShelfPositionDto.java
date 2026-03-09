package com.example.DeviceManagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class ShelfPositionDto {
    private String shelfPositionId;
    private Boolean occupied;
    private String shelfId;
    private String shelfName;


}
