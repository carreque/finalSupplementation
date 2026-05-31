package com.finalSupplementation.controller;

import com.finalSupplementation.services.TShirtService;
import com.finalSupplementation.utils.dto.TShirtTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/tshirt")
public class TShirtController {

    private final TShirtService tshirtService;

    public TShirtController(TShirtService tshirtService) {
        this.tshirtService = tshirtService;
    }

    @GetMapping
    public ResponseEntity<List<TShirtTO>> getAll() {
        return ResponseEntity.ok(tshirtService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TShirtTO> getTShirtById(@PathVariable UUID id) {
        return ResponseEntity.ok(tshirtService.get(id));
    }

    @PostMapping
    public ResponseEntity<Void> createTShirt(@RequestBody TShirtTO tshirt) {
        try{
            tshirtService.create(tshirt);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        }catch(Exception ex){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTShirt(@PathVariable UUID id) {
        try {
            tshirtService.deleteById(id);
            return ResponseEntity.accepted().build();
        }catch(Exception ex){
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
    }
}