package com.example.DeviceManagement.controller;


import com.example.DeviceManagement.dto.ShelfSummary;
import com.example.DeviceManagement.dto.ShelfCreate;
import com.example.DeviceManagement.dto.ShelfResponse;
import com.example.DeviceManagement.service.ShelfService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shelf")
@RequiredArgsConstructor
public class ShelfController {
    private final ShelfService service;

    @PostMapping("/add")
    public ResponseEntity<String> createShelf(@RequestBody ShelfCreate shelf){
        return ResponseEntity.ok(service.createShelf(shelf));
    }




    @DeleteMapping("/{shelfId}")
    public ResponseEntity<String> deleteShelf(@PathVariable String shelfId){
        service.deleteShelf(shelfId);
        return ResponseEntity.ok("Shelf Deleted");
    }

    @PutMapping("/{id}")
    public ResponseEntity<ShelfResponse> updateShelf(@PathVariable String id,@RequestBody ShelfCreate shelf){

        return ResponseEntity.ok(service.updateShelf(id,shelf));
    }

    @GetMapping("/available")
    public ResponseEntity<List<ShelfResponse>> getAvailableShelves(){
        return ResponseEntity.ok(service.getAvailableShelves());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShelfSummary> getShelf(@PathVariable String id){
        return ResponseEntity.ok(service.getShelf(id));
    }


    @GetMapping("/")
    public ResponseEntity<List<ShelfResponse>> getAllShelves(){
        return ResponseEntity.ok(service.getAllShelves());
    }





}
