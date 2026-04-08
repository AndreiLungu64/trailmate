package com.trailmate.trail.repository;

import com.trailmate.trail.entity.Trail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrailRepository extends JpaRepository<Trail, Long> {

    List<Trail> findByRegion(String region);

    List<Trail> findByDifficulty(String difficulty);

    List<Trail> findByRegionAndDifficulty(String region, String difficulty);

    List<Trail> findByLengthKmLessThanEqual(Double maxLength);

    List<Trail> findByNameContainingIgnoreCase(String keyword);
}
