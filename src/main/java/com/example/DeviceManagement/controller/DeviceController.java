package com.example.DeviceManagement.controller;

import com.example.DeviceManagement.dto.DeviceRequest;
import com.example.DeviceManagement.dto.DeviceResponse;
import com.example.DeviceManagement.service.DeviceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/device")
@RequiredArgsConstructor
public class DeviceController {
    public final DeviceService service;

    @PostMapping("/add")
    public ResponseEntity<DeviceResponse> createDevice(@RequestBody DeviceRequest device){

        return ResponseEntity.ok(service.createDevice(device));
    }

    @PutMapping("/update/{deviceId}")
    public ResponseEntity<Void> updateDevice(@PathVariable String deviceId , @RequestBody DeviceRequest device){

        service.updateDevice(deviceId,device);
        return ResponseEntity.ok().build();
    }
    //requestBody reads from http req body and convert it into java object

}
