package com.example.DeviceManagement.controller;


import com.example.DeviceManagement.dto.ShelfAdd;
import com.example.DeviceManagement.dto.ShelfCreate;
import com.example.DeviceManagement.dto.ShelfResponse;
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
    public ResponseEntity<String> createShelf(@RequestBody ShelfCreate shelf){
        return ResponseEntity.ok(service.createShelf(shelf));
    }

    @PostMapping("/addShelftoSP")
    public ResponseEntity<String> addShelfToShelfPosition(@RequestBody ShelfAdd shelf){
        service.addShelfToShelfPosition(shelf);
        return ResponseEntity.ok("Shelf Allocated");
    }

    @DeleteMapping("/{shelfId}")
    public ResponseEntity<String> deleteShelf(@PathVariable String shelfId){
        service.deleteShelf(shelfId);
        return ResponseEntity.ok("Shelf Deleted");
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateShelf(@PathVariable String id,@RequestBody ShelfCreate shelf){
        service.updateShelf(id,shelf);
        return ResponseEntity.ok("Shelf Updated successfully");
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShelfResponse> getShelf(@PathVariable String id){
        return ResponseEntity.ok(service.getShelf(id));
    }



}
