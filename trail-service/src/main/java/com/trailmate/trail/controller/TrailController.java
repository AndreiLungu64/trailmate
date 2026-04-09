package com.trailmate.trail.controller;

import com.trailmate.trail.dto.TrailRequest;
import com.trailmate.trail.dto.TrailResponse;
import com.trailmate.trail.service.TrailService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trails")
@AllArgsConstructor
public class TrailController {

    private final TrailService trailService;

    @GetMapping
    public ResponseEntity<List<TrailResponse>> getAllTrails() {
        return ResponseEntity.ok(trailService.getAllTrails());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TrailResponse> getTrailById(@PathVariable Long id) {
        return ResponseEntity.ok(trailService.getTrailById(id));
    }

    @PostMapping
    public ResponseEntity<TrailResponse> createTrail(@RequestBody TrailRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(trailService.createTrail(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TrailResponse> updateTrail(@PathVariable Long id, @RequestBody TrailRequest request) {
        return ResponseEntity.ok(trailService.updateTrail(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTrail(@PathVariable Long id) {
        trailService.deleteTrail(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/region/{region}")
    public ResponseEntity<List<TrailResponse>> getTrailsByRegion(@PathVariable String region) {
        return ResponseEntity.ok(trailService.getTrailsByRegion(region));
    }

    @GetMapping("/difficulty/{difficulty}")
    public ResponseEntity<List<TrailResponse>> getTrailsByDifficulty(@PathVariable String difficulty) {
        return ResponseEntity.ok(trailService.getTrailsByDifficulty(difficulty));
    }

    @GetMapping("/search")
    public ResponseEntity<List<TrailResponse>> searchTrails(@RequestParam String keyword) {
        return ResponseEntity.ok(trailService.searchTrails(keyword));
    }

    @GetMapping("/max-length/{maxLength}")
    public ResponseEntity<List<TrailResponse>> getTrailsByMaxLength(@PathVariable Double maxLength) {
        return ResponseEntity.ok(trailService.getTrailsByMaxLength(maxLength));
    }
}
