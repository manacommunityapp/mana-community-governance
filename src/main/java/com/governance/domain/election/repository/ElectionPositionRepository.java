package com.governance.domain.election.repository;

import com.governance.domain.election.model.ElectionPosition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ElectionPositionRepository extends JpaRepository<ElectionPosition, UUID> {
}
