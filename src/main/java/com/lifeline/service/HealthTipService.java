package com.lifeline.service;

import com.lifeline.dto.HealthTipRequest;
import com.lifeline.entity.HealthTip;
import com.lifeline.exception.ResourceNotFoundException;
import com.lifeline.repository.HealthTipRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class HealthTipService {

    private final HealthTipRepository healthTipRepository;

    public HealthTipService(HealthTipRepository healthTipRepository) {
        this.healthTipRepository = healthTipRepository;
    }

    public List<HealthTip> getTips(String category) {
        if (category != null && !category.isBlank() && !"ALL".equalsIgnoreCase(category)) {
            return healthTipRepository.findByCategoryIgnoreCaseOrderByCreatedAtDesc(category.trim());
        }
        return healthTipRepository.findAllByOrderByCreatedAtDesc();
    }

    public HealthTip getTip(Long id) {
        return healthTipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Health tip not found"));
    }

    public HealthTip createTip(HealthTipRequest request) {
        HealthTip tip = new HealthTip();
        apply(tip, request);
        tip.setCreatedAt(LocalDateTime.now());
        return healthTipRepository.save(tip);
    }

    public HealthTip updateTip(Long id, HealthTipRequest request) {
        HealthTip tip = getTip(id);
        apply(tip, request);
        return healthTipRepository.save(tip);
    }

    public void deleteTip(Long id) {
        healthTipRepository.delete(getTip(id));
    }

    private void apply(HealthTip tip, HealthTipRequest request) {
        tip.setTitle(request.getTitle().trim());
        tip.setCategory(request.getCategory().trim());
        tip.setSummary(request.getSummary());
        tip.setContent(request.getContent());
        tip.setIconClass(request.getIconClass() != null && !request.getIconClass().isBlank()
                ? request.getIconClass().trim() : "bi-heart-pulse");
    }
}
