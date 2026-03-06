package com.example.DeviceManagement.controller;

import com.example.DeviceManagement.dto.DeviceCreation;
import com.example.DeviceManagement.dto.DeviceRequest;
import com.example.DeviceManagement.dto.DeviceResponse;
import com.example.DeviceManagement.dto.ShelfSummary;
import com.example.DeviceManagement.service.DeviceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/device")
@RequiredArgsConstructor
public class DeviceController {
    private final DeviceService service;


    @GetMapping("/{deviceId}")
    public ResponseEntity<DeviceCreation> getDevice(@PathVariable String deviceId){
        return ResponseEntity.ok(service.getDevice(deviceId));
    }

    @GetMapping("/")
    public ResponseEntity<List<DeviceResponse>> getAllDevices(){
        return ResponseEntity.ok(service.getAllDevices());
    }

    @PostMapping("/add")
    public ResponseEntity<DeviceResponse> createDevice(@RequestBody DeviceRequest device){

        return ResponseEntity.ok(service.createDevice(device));
    }

    @PostMapping("{deviceId}/shelf-positions/{shelfPositionId}/shelf/{shelfId}")
    public ResponseEntity<ShelfSummary> attachShelf(@PathVariable String deviceId, @PathVariable String shelfPositionId, @PathVariable String shelfId){

        return ResponseEntity.ok( service.attachShelf(deviceId,shelfPositionId,shelfId));
    }

    @GetMapping("{deviceId}/shelf-positions")
    public ResponseEntity<List<Map<String,Object>>> getShelfPositions(@PathVariable String deviceId){
        return ResponseEntity.ok(service.getShelfPositions(deviceId));
    }


    @PutMapping("/update/{deviceId}")
    public ResponseEntity<DeviceResponse> updateDevice(@PathVariable String deviceId , @RequestBody DeviceRequest device){
        return ResponseEntity.ok(service.updateDevice(deviceId,device));
    }
    //requestBody reads from http req body and convert it into java object

    @DeleteMapping("/{deviceId}")
    public ResponseEntity<String> deleteDevice(@PathVariable String deviceId){
        service.deleteDevice(deviceId);
        return ResponseEntity.ok("Device deleted Succesfully");
    }

    @DeleteMapping("/{deviceId}/shelf-positions/{shelfPositionId}/shelf")
    public ResponseEntity<String> detachShelf(@PathVariable String deviceId, @PathVariable String shelfPositionId){
        service.detachShelf(deviceId,shelfPositionId);
        return ResponseEntity.ok("Shelf detached successfully");
    }


}
