package com.finalSupplementation.persistence;

import com.finalSupplementation.model.Hoodie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface HoodieRepository extends JpaRepository<Hoodie, UUID> {
}
