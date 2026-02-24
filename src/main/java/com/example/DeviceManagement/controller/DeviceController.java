package com.example.DeviceManagement.controller;

import com.example.DeviceManagement.dto.Device;
import com.example.DeviceManagement.service.DeviceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/devices")
@RequiredArgsConstructor
public class DeviceController {
    public final DeviceService service;

    @PostMapping("/add")
    public ResponseEntity<Device> createDevice(@RequestBody  Device device){

        return ResponseEntity.ok(service.createDevice(device));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Void> updateDevice(@PathVariable String id , @RequestBody Device device){
        device.setId(id);
        service.updateDevice(device);
        return ResponseEntity.ok().build();
    }
    //requestBody reads from http req body and convert it into java object

}
