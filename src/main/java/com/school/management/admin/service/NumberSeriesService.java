package com.school.management.admin.service;

import com.school.management.admin.entity.NumberSeries;
import com.school.management.admin.repository.NumberSeriesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class NumberSeriesService {

    private final NumberSeriesRepository repository;

    public List<NumberSeries> getAll() {
        return repository.findAllByOrderByIdAsc();
    }

    public NumberSeries create(NumberSeries input) {
        validate(input);
        input.setId(null);
        input.setDepartment(input.getDepartment().trim());
        input.setPrefix(input.getPrefix().trim().toUpperCase());
        if (input.getActive() == null) {
            input.setActive(true);
        }
        return repository.save(input);
    }

    public NumberSeries update(Long id, NumberSeries input) {
        validate(input);
        NumberSeries existing = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Number series not found: " + id));
        existing.setDepartment(input.getDepartment().trim());
        existing.setPrefix(input.getPrefix().trim().toUpperCase());
        existing.setStartNumber(input.getStartNumber());
        existing.setEndNumber(input.getEndNumber());
        existing.setNumberLength(input.getNumberLength());
        existing.setNextNumber(input.getNextNumber());
        existing.setActive(input.getActive() != null ? input.getActive() : Boolean.TRUE);
        return repository.save(existing);
    }

    public NumberSeries toggleStatus(Long id) {
        NumberSeries existing = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Number series not found: " + id));
        existing.setActive(!Boolean.TRUE.equals(existing.getActive()));
        return repository.save(existing);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Number series not found: " + id);
        }
        repository.deleteById(id);
    }

    @Transactional
    public Optional<String> allocateNextId(String department) {
        if (department == null || department.isBlank()) {
            return Optional.empty();
        }
        Optional<NumberSeries> opt = repository.findFirstByDepartmentIgnoreCaseAndActiveTrue(department.trim());
        if (opt.isEmpty()) {
            return Optional.empty();
        }
        NumberSeries series = opt.get();
        int current = series.getNextNumber();
        if (current > series.getEndNumber()) {
            throw new IllegalStateException("Number series exhausted for department: " + department);
        }
        int len = Math.max(1, series.getNumberLength());
        String formatted = series.getPrefix() + String.format("%0" + len + "d", current);
        series.setNextNumber(current + 1);
        repository.save(series);
        return Optional.of(formatted);
    }

    private void validate(NumberSeries s) {
        if (s.getDepartment() == null || s.getDepartment().isBlank()) {
            throw new IllegalArgumentException("Department is required.");
        }
        if (s.getPrefix() == null || s.getPrefix().isBlank()) {
            throw new IllegalArgumentException("Prefix is required.");
        }
        if (s.getStartNumber() == null || s.getEndNumber() == null || s.getStartNumber() > s.getEndNumber()) {
            throw new IllegalArgumentException("Starting number cannot exceed ending number.");
        }
        if (s.getNumberLength() == null || s.getNumberLength() < 1 || s.getNumberLength() > 12) {
            throw new IllegalArgumentException("Number length must be between 1 and 12.");
        }
        if (s.getNextNumber() == null || s.getNextNumber() < s.getStartNumber()) {
            s.setNextNumber(s.getStartNumber());
        }
    }
}
