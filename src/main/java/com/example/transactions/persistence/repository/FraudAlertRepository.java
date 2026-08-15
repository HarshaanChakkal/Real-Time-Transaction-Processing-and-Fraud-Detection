package com.example.transactions.persistence.repository;

import com.example.transactions.alert.AlertStatus;
import com.example.transactions.persistence.entity.FraudAlertEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface FraudAlertRepository extends JpaRepository<FraudAlertEntity, UUID> {
    List<FraudAlertEntity> findTop100ByStatusOrderByCreatedAtDesc(AlertStatus status);

    List<FraudAlertEntity> findTop100ByOrderByCreatedAtDesc();
}
