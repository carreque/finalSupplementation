package com.finalSupplementation.persistence;

import com.finalSupplementation.model.Trouser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TrouserRepository extends JpaRepository<Trouser, UUID> {
}
