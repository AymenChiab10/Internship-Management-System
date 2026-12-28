package com.iit.internship.repository.specification;

import com.iit.internship.entity.Internship;
import com.iit.internship.entity.enums.InternshipStatus;
import com.iit.internship.entity.enums.InternshipType;
import org.springframework.data.jpa.domain.Specification;

public final class InternshipSpecifications {

    private InternshipSpecifications() {
    }

    public static Specification<Internship> withFilters(InternshipStatus status, InternshipType type,
                                                        String academicYear, String keyword) {
        Specification<Internship> specification = (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();

        if (status != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("status"), status));
        }
        if (type != null) {
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("internshipType"), type));
        }
        if (academicYear != null && !academicYear.isBlank()) {
            String normalizedYear = academicYear.trim();
            specification = specification.and((root, query, criteriaBuilder) ->
                    criteriaBuilder.equal(root.get("academicYear"), normalizedYear));
        }
        if (keyword != null && !keyword.isBlank()) {
            String pattern = "%" + keyword.trim().toLowerCase() + "%";
            specification = specification.and((root, query, criteriaBuilder) -> {
                var student = root.join("student", jakarta.persistence.criteria.JoinType.LEFT);
                var company = root.join("company", jakarta.persistence.criteria.JoinType.LEFT);
                return criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), pattern),
                        criteriaBuilder.like(criteriaBuilder.lower(student.get("firstName")), pattern),
                        criteriaBuilder.like(criteriaBuilder.lower(student.get("lastName")), pattern),
                        criteriaBuilder.like(criteriaBuilder.lower(company.get("name")), pattern)
                );
            });
        }
        return specification;
    }
}
