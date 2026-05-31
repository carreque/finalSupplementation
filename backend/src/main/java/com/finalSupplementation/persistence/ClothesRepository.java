package com.finalSupplementation.persistence;

import com.finalSupplementation.model.Clothes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ClothesRepository extends JpaRepository<Clothes, UUID> {
}
