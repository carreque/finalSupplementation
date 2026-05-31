package com.finalSupplementation.persistence;

import com.finalSupplementation.model.Vitamin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface VitaminRepository extends JpaRepository<Vitamin, UUID> {
}
