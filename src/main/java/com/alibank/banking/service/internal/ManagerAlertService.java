package com.alibank.banking.service.internal;

import com.alibank.banking.entity.ManagerAlert;
import com.alibank.banking.enums.AlertSeverity;
import com.alibank.banking.enums.AlertType;
import com.alibank.banking.exception.ResourceNotFoundException;
import com.alibank.banking.repository.ManagerAlertRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ManagerAlertService {

    private final ManagerAlertRepository managerAlertRepository;

    public ManagerAlertService(ManagerAlertRepository managerAlertRepository) {
        this.managerAlertRepository = managerAlertRepository;
    }

    @Transactional
    public void raise(AlertType type,
                      AlertSeverity severity,
                      String title,
                      String message,
                      Long customerId,
                      String accountNumber,
                      Long transactionId) {
        ManagerAlert alert = new ManagerAlert();
        alert.setType(type);
        alert.setSeverity(severity);
        alert.setTitle(title);
        alert.setMessage(message);
        alert.setCustomerId(customerId);
        alert.setAccountNumber(accountNumber);
        alert.setTransactionId(transactionId);
        managerAlertRepository.save(alert);
    }

    public List<ManagerAlert> list(boolean unresolvedOnly) {
        return unresolvedOnly
                ? managerAlertRepository.findTop50ByResolvedOrderByCreatedAtDesc(false)
                : managerAlertRepository.findTop50ByOrderByCreatedAtDesc();
    }

    @Transactional
    public Map<String, Object> resolve(Long id, String adminId) {
        ManagerAlert alert = managerAlertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found"));
        alert.setResolved(true);
        alert.setResolvedBy(adminId);
        alert.setResolvedAt(LocalDateTime.now());
        managerAlertRepository.save(alert);

        Map<String, Object> response = new HashMap<>();
        response.put("id", alert.getId());
        response.put("resolved", alert.isResolved());
        response.put("resolvedBy", alert.getResolvedBy());
        return response;
    }

    public long unresolvedCount() {
        return managerAlertRepository.countByResolved(false);
    }
}