package com.iit.internship.repository;

import com.iit.internship.entity.Deliverable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeliverableRepository extends JpaRepository<Deliverable, Long> {

    @EntityGraph(attributePaths = {"step", "internship"})
    List<Deliverable> findByInternshipIdOrderBySubmittedAtDesc(Long internshipId);

    @EntityGraph(attributePaths = {"step", "internship"})
    Optional<Deliverable> findWithDetailsById(Long id);

    long countByInternshipId(Long internshipId);
}

