package com.sentinelledger.repository;

import com.sentinelledger.entity.SecurityEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SecurityEventRepository extends JpaRepository<SecurityEvent, Long> {

    Optional<SecurityEvent> findTopByOrderBySequenceNumberDesc();

    List<SecurityEvent> findAllByOrderBySequenceNumberAsc();

    Optional<SecurityEvent> findBySequenceNumber(Long sequenceNumber);

}
