package com.iit.internship.repository;

import com.iit.internship.entity.Teacher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    @EntityGraph(attributePaths = "user")
    Optional<Teacher> findWithUserById(Long id);

    @EntityGraph(attributePaths = "user")
    Optional<Teacher> findByUserId(Long userId);

    @EntityGraph(attributePaths = "user")
    Optional<Teacher> findByUserEmailIgnoreCase(String email);

    boolean existsByTeacherCodeIgnoreCase(String teacherCode);

    boolean existsByTeacherCodeIgnoreCaseAndIdNot(String teacherCode, Long id);

    @EntityGraph(attributePaths = "user")
    List<Teacher> findAllByOrderByLastNameAscFirstNameAsc();

    @EntityGraph(attributePaths = "user")
    @Query("""
            SELECT t FROM Teacher t
            WHERE (:keyword IS NULL OR :keyword = ''
                OR LOWER(t.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(t.lastName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(t.teacherCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(t.department) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY t.lastName ASC, t.firstName ASC
            """)
    Page<Teacher> search(@Param("keyword") String keyword, Pageable pageable);
}

