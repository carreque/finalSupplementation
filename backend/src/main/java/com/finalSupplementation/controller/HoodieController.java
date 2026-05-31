package com.finalSupplementation.controller;

import com.finalSupplementation.services.HoodieService;
import com.finalSupplementation.utils.dto.HoodieTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/hoodie")
public class HoodieController {

    private final HoodieService hoodieService;

    public HoodieController(HoodieService hoodieService) {
        this.hoodieService = hoodieService;
    }

    @GetMapping
    public ResponseEntity<List<HoodieTO>> getAll() {
        return ResponseEntity.ok(hoodieService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<HoodieTO> getHoodieById(@PathVariable UUID id) {
        return ResponseEntity.ok(hoodieService.get(id));
    }

    @PostMapping
    public ResponseEntity<Void> createHoodie(@RequestBody HoodieTO hoodie) {
        try{
            hoodieService.create(hoodie);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        }catch(Exception ex){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHoodie(@PathVariable UUID id) {
        try{
            hoodieService.deleteById(id);
            return ResponseEntity.accepted().build();
        }catch(Exception ex){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}