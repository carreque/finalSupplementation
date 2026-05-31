package com.finalSupplementation.persistence;

import com.finalSupplementation.model.Protein;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ProteinRepository extends JpaRepository<Protein, UUID> {
}
