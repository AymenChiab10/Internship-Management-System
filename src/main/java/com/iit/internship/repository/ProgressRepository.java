package com.iit.internship.repository;

import com.iit.internship.entity.Progress;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.Collection;

public interface ProgressRepository extends JpaRepository<Progress, Long> {

    @EntityGraph(attributePaths = {"step", "internship"})
    List<Progress> findByInternshipIdOrderByDeclaredAtDesc(Long internshipId);

    @EntityGraph(attributePaths = {"step", "internship"})
    Optional<Progress> findWithDetailsById(Long id);

    Optional<Progress> findFirstByInternshipIdOrderByDeclaredAtDesc(Long internshipId);

    long countByInternshipId(Long internshipId);

    @EntityGraph(attributePaths = {"internship"})
    List<Progress> findByInternshipIdInOrderByDeclaredAtDesc(Collection<Long> internshipIds);
}

