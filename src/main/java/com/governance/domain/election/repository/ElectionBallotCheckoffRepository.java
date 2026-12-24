package com.governance.domain.election.repository;

import com.governance.domain.election.model.ElectionBallotCheckoff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ElectionBallotCheckoffRepository extends JpaRepository<ElectionBallotCheckoff, UUID> {

    @Query("SELECT COUNT(b) > 0 FROM ElectionBallotCheckoff b WHERE b.positionId = :positionId "
            + "AND (b.memberId = :memberId OR b.flatNumber = :flatNumber)")
    boolean hasVoted(@Param("positionId") UUID positionId, @Param("memberId") Long memberId,
                     @Param("flatNumber") String flatNumber);
}
