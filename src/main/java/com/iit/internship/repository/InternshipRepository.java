package com.iit.internship.repository;

import com.iit.internship.entity.Internship;
import com.iit.internship.entity.enums.InternshipStatus;
import com.iit.internship.entity.enums.InternshipType;
import com.iit.internship.repository.specification.InternshipSpecifications;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.domain.Specification;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

public interface InternshipRepository extends JpaRepository<Internship, Long>, JpaSpecificationExecutor<Internship> {

    @EntityGraph(attributePaths = {"student", "student.user", "teacher", "teacher.user", "company"})
    Optional<Internship> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"student", "teacher", "company"})
    List<Internship> findByStudentIdOrderByStartDateDesc(Long studentId);

    @EntityGraph(attributePaths = {"student", "teacher", "company"})
    List<Internship> findByTeacherIdOrderByStartDateDesc(Long teacherId);

    @EntityGraph(attributePaths = {"student", "teacher", "company"})
    List<Internship> findByStudentUserIdOrderByStartDateDesc(Long userId);

    @EntityGraph(attributePaths = {"student", "teacher", "company"})
    List<Internship> findByTeacherUserIdOrderByStartDateDesc(Long userId);

    boolean existsByStudentId(Long studentId);

    boolean existsByTeacherId(Long teacherId);

    boolean existsByCompanyId(Long companyId);

    boolean existsByStudentIdAndAcademicYearAndInternshipTypeAndStatusIn(
            Long studentId,
            String academicYear,
            InternshipType internshipType,
            Collection<InternshipStatus> statuses
    );

    boolean existsByStudentIdAndAcademicYearAndInternshipTypeAndStatusInAndIdNot(
            Long studentId,
            String academicYear,
            InternshipType internshipType,
            Collection<InternshipStatus> statuses,
            Long id
    );

    @Override
    @EntityGraph(attributePaths = {"student", "teacher", "company"})
    Page<Internship> findAll(Specification<Internship> specification, Pageable pageable);

    default Page<Internship> search(InternshipStatus status, InternshipType type,
                                    String academicYear, String keyword, Pageable pageable) {
        Pageable sortedPageable = pageable.getSort().isSorted()
                ? pageable
                : PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                        Sort.by(Sort.Direction.DESC, "createdAt"));
        return findAll(InternshipSpecifications.withFilters(status, type, academicYear, keyword), sortedPageable);
    }

    long countByStatus(InternshipStatus status);

    long countByInternshipType(InternshipType type);

    long countByTeacherIsNull();

    @EntityGraph(attributePaths = {"student", "student.user", "teacher", "company"})
    List<Internship> findByEndDateBetweenOrderByEndDateAsc(LocalDate from, LocalDate to);

    @EntityGraph(attributePaths = {"student", "student.user", "teacher", "company"})
    List<Internship> findByUpdatedAtBeforeAndStatusInOrderByUpdatedAtAsc(java.time.LocalDateTime cutoff,
                                                                          Collection<InternshipStatus> statuses);

    @Query("SELECT i.status, COUNT(i) FROM Internship i GROUP BY i.status")
    List<Object[]> countGroupedByStatus();

    @Query("SELECT i.internshipType, COUNT(i) FROM Internship i GROUP BY i.internshipType")
    List<Object[]> countGroupedByType();

    @Query("SELECT DISTINCT i.academicYear FROM Internship i ORDER BY i.academicYear DESC")
    List<String> findDistinctAcademicYears();
}

