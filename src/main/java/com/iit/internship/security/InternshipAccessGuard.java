package com.iit.internship.security;

import com.iit.internship.entity.Internship;
import com.iit.internship.entity.enums.Role;
import com.iit.internship.exception.ForbiddenAccessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Controle d'acces au niveau donnee (ownership / affectation)
 * applique de maniere centralisee dans les services SSR et REST.
 */
@Component("internshipAccessGuard")
public class InternshipAccessGuard {

    public CustomUserDetails requireCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails principal)) {
            throw new ForbiddenAccessException("Utilisateur non authentifie.");
        }
        return principal;
    }

    public void assertCanRead(Internship internship) {
        CustomUserDetails user = requireCurrentUser();
        if (user.getRole() == Role.ROLE_ADMIN) {
            return;
        }
        if (isAssignedTeacher(internship, user) || isOwnerStudent(internship, user)) {
            return;
        }
        throw new ForbiddenAccessException("Acces refuse a ce stage.");
    }

    public void assertAssignedTeacherOrAdmin(Internship internship) {
        CustomUserDetails user = requireCurrentUser();
        if (user.getRole() == Role.ROLE_ADMIN || isAssignedTeacher(internship, user)) {
            return;
        }
        throw new ForbiddenAccessException("Action reservee a l'enseignant encadrant affecte ou a l'administrateur.");
    }

    public void assertAssignedTeacher(Internship internship) {
        CustomUserDetails user = requireCurrentUser();
        if (isAssignedTeacher(internship, user)) {
            return;
        }
        throw new ForbiddenAccessException("Action reservee a l'enseignant encadrant affecte a ce stage.");
    }

    public void assertOwnerStudent(Internship internship) {
        CustomUserDetails user = requireCurrentUser();
        if (isOwnerStudent(internship, user)) {
            return;
        }
        throw new ForbiddenAccessException("Action reservee a l'etudiant proprietaire de ce stage.");
    }

    public void assertAdmin() {
        CustomUserDetails user = requireCurrentUser();
        if (user.getRole() != Role.ROLE_ADMIN) {
            throw new ForbiddenAccessException("Action reservee a l'administrateur pedagogique.");
        }
    }

    private boolean isAssignedTeacher(Internship internship, CustomUserDetails user) {
        return user.getRole() == Role.ROLE_TEACHER
                && internship.getTeacher() != null
                && internship.getTeacher().getUser() != null
                && user.getUserId().equals(internship.getTeacher().getUser().getId());
    }

    private boolean isOwnerStudent(Internship internship, CustomUserDetails user) {
        return user.getRole() == Role.ROLE_STUDENT
                && internship.getStudent() != null
                && internship.getStudent().getUser() != null
                && user.getUserId().equals(internship.getStudent().getUser().getId());
    }
}

