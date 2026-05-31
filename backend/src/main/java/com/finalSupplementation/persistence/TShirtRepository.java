package com.finalSupplementation.persistence;

import com.finalSupplementation.model.TShirt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TShirtRepository extends JpaRepository<TShirt, UUID> {
}
