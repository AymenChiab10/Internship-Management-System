package com.iit.internship.repository;

import com.iit.internship.entity.Observation;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ObservationRepository extends JpaRepository<Observation, Long> {

    @EntityGraph(attributePaths = {"authorTeacher", "step", "meeting", "internship"})
    List<Observation> findByInternshipIdOrderByCreatedAtDesc(Long internshipId);

    @EntityGraph(attributePaths = {"authorTeacher", "step", "meeting", "internship"})
    Optional<Observation> findWithDetailsById(Long id);

    long countByInternshipId(Long internshipId);
}

