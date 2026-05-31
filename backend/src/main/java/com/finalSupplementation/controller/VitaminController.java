package com.finalSupplementation.controller;

import com.finalSupplementation.services.VitaminService;
import com.finalSupplementation.utils.dto.VitaminTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/vitamin")
public class VitaminController {

    private final VitaminService vitaminService;

    public VitaminController(VitaminService vitaminService) {
        this.vitaminService = vitaminService;
    }

    @GetMapping
    public ResponseEntity<List<VitaminTO>> getAll() {
        return ResponseEntity.ok(vitaminService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VitaminTO> getVitaminById(@PathVariable UUID id) {
        return ResponseEntity.ok(vitaminService.get(id));
    }

    @PostMapping
    public ResponseEntity<Void> createVitamin(@RequestBody VitaminTO vitamin) {
        try{
            vitaminService.create(vitamin);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        }catch(Exception ex){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVitamin(@PathVariable UUID id) {
        try{
            vitaminService.deleteById(id);
            return ResponseEntity.accepted().build();
        }catch(Exception ex){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}