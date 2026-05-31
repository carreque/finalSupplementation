package com.finalSupplementation.controller;

import com.finalSupplementation.services.TrouserService;
import com.finalSupplementation.utils.dto.TrouserTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/trouser")
public class TrouserController {

    private final TrouserService trouserService;

    public TrouserController(TrouserService trouserService) {
        this.trouserService = trouserService;
    }

    @GetMapping
    public ResponseEntity<List<TrouserTO>> getAll() {
        return ResponseEntity.ok(trouserService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TrouserTO> getTrouserById(@PathVariable UUID id) {
        return ResponseEntity.ok(trouserService.get(id));
    }

    @PostMapping
    public ResponseEntity<Void> createTrouser(@RequestBody TrouserTO trouser) {
        try{
            trouserService.create(trouser);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        }catch(Exception ex){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTrouser(@PathVariable UUID id) {
        try{
            trouserService.deleteById(id);
            return ResponseEntity.accepted().build();
        }catch(Exception ex){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}