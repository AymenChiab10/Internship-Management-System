package com.iit.internship.repository;

import com.iit.internship.entity.Internship;
import com.iit.internship.entity.enums.InternshipStatus;
import com.iit.internship.entity.enums.InternshipType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface InternshipRepository extends JpaRepository<Internship, Long> {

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

    @EntityGraph(attributePaths = {"student", "teacher", "company"})
    @Query("""
            SELECT i FROM Internship i
            WHERE (:status IS NULL OR i.status = :status)
              AND (:type IS NULL OR i.internshipType = :type)
              AND (:academicYear IS NULL OR :academicYear = '' OR i.academicYear = :academicYear)
              AND (:keyword IS NULL OR :keyword = ''
                  OR LOWER(i.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(i.student.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(i.student.lastName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(i.company.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY i.createdAt DESC
            """)
    Page<Internship> search(
            @Param("status") InternshipStatus status,
            @Param("type") InternshipType type,
            @Param("academicYear") String academicYear,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    long countByStatus(InternshipStatus status);

    long countByInternshipType(InternshipType type);

    long countByTeacherIsNull();

    @Query("SELECT i.status, COUNT(i) FROM Internship i GROUP BY i.status")
    List<Object[]> countGroupedByStatus();

    @Query("SELECT i.internshipType, COUNT(i) FROM Internship i GROUP BY i.internshipType")
    List<Object[]> countGroupedByType();

    @Query("SELECT DISTINCT i.academicYear FROM Internship i ORDER BY i.academicYear DESC")
    List<String> findDistinctAcademicYears();
}

