package com.school.management.admin.controller;

import com.school.management.admin.entity.NumberSeries;
import com.school.management.admin.service.NumberSeriesService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/number-series")
@RequiredArgsConstructor
public class NumberSeriesController {

    private final NumberSeriesService numberSeriesService;

    @GetMapping
    public List<NumberSeries> getAll() {
        return numberSeriesService.getAll();
    }

    @PostMapping
    public NumberSeries create(@RequestBody NumberSeries request) {
        return numberSeriesService.create(request);
    }

    @PutMapping("/{id}")
    public NumberSeries update(@PathVariable Long id, @RequestBody NumberSeries request) {
        return numberSeriesService.update(id, request);
    }

    @PatchMapping("/{id}/toggle")
    public NumberSeries toggle(@PathVariable Long id) {
        return numberSeriesService.toggleStatus(id);
    }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        numberSeriesService.delete(id);
        return Map.of("message", "Number series deleted successfully.");
    }
}
