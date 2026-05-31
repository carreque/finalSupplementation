package com.finalSupplementation.controller;

import com.finalSupplementation.services.ProteinService;
import com.finalSupplementation.utils.dto.ProteinTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/protein")
public class ProteinController {

    private final ProteinService proteinService;

    public ProteinController(ProteinService proteinService) {
        this.proteinService = proteinService;
    }

    @GetMapping
    public ResponseEntity<List<ProteinTO>> getAll() {
        return ResponseEntity.ok(proteinService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProteinTO> getProteinById(@PathVariable UUID id) {
        return ResponseEntity.ok(proteinService.get(id));
    }

    @PostMapping
    public ResponseEntity<Void> createProtein(@RequestBody ProteinTO protein) {
        try {
            proteinService.create(protein);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        }catch(Exception ex){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProtein(@PathVariable UUID id) {
        try {
            proteinService.deleteById(id);
            return ResponseEntity.accepted().build();
        }catch(Exception ex){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}