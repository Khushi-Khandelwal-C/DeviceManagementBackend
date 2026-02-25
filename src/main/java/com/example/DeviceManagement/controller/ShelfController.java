package com.example.DeviceManagement.controller;


import com.example.DeviceManagement.dto.Shelf;
import com.example.DeviceManagement.service.ShelfService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/shelf")
@RequiredArgsConstructor
public class ShelfController {
    public final ShelfService service;

    @PostMapping("/add")
    public ResponseEntity<String> createShelf(@RequestBody Shelf shelf){
        return ResponseEntity.ok(service.createShelf(shelf));
    }


}
