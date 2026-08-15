package com.example.transactions.alert;

import com.example.transactions.persistence.entity.FraudAlertEntity;
import com.example.transactions.persistence.repository.FraudAlertRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlertService {
    private final FraudAlertRepository fraudAlertRepository;

    public AlertService(FraudAlertRepository fraudAlertRepository) {
        this.fraudAlertRepository = fraudAlertRepository;
    }

    public List<FraudAlertEntity> getAlerts(AlertStatus status) {
        if (status == null) {
            return fraudAlertRepository.findTop100ByOrderByCreatedAtDesc();
        }
        return fraudAlertRepository.findTop100ByStatusOrderByCreatedAtDesc(status);
    }
}
