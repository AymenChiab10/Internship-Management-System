package com.iit.internship.service;

import com.iit.internship.dto.request.StudentRequestDto;
import com.iit.internship.dto.response.StudentResponseDto;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.User;
import com.iit.internship.entity.enums.Role;
import com.iit.internship.exception.ConflictException;
import com.iit.internship.mapper.StudentMapper;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.UserRepository;
import com.iit.internship.service.impl.StudentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

    @Mock
    private StudentRepository studentRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private InternshipRepository internshipRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    private StudentServiceImpl studentService;

    @BeforeEach
    void setUp() {
        studentService = new StudentServiceImpl(
                studentRepository, userRepository, internshipRepository, passwordEncoder, new StudentMapper()
        );
    }

    @Test
    @DisplayName("RM-02 : doit creer atomiquement l'etudiant et son compte User avec mot de passe hache")
    void shouldCreateStudentWithHashedPassword() {
        StudentRequestDto dto = new StudentRequestDto(
                "ETU-2026-010", "Nour", "Ben Salah", "nour@iit.tn",
                "secret123", "22123456", "Genie Logiciel", "Ingenieur 3A", true
        );
        when(userRepository.existsByEmailIgnoreCase("nour@iit.tn")).thenReturn(false);
        when(studentRepository.existsByStudentCodeIgnoreCase("ETU-2026-010")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("$2a$10$hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(5L);
            return u;
        });
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> {
            Student s = inv.getArgument(0);
            s.setId(15L);
            return s;
        });

        StudentResponseDto created = studentService.create(dto);

        assertThat(created.id()).isEqualTo(15L);
        assertThat(created.email()).isEqualTo("nour@iit.tn");
        assertThat(created.enabled()).isTrue();
        verify(passwordEncoder).encode("secret123");
    }

    @Test
    @DisplayName("RM-10 : doit refuser la suppression d'un etudiant reference par un stage")
    void shouldRejectDeletingReferencedStudent() {
        User user = new User("a@iit.tn", "hash", Role.ROLE_STUDENT, true);
        Student student = new Student("ETU-1", "A", "B", null, "GL", "3A", user);
        student.setId(1L);

        when(studentRepository.findWithUserById(1L)).thenReturn(Optional.of(student));
        when(internshipRepository.existsByStudentId(1L)).thenReturn(true);

        assertThatThrownBy(() -> studentService.delete(1L))
                .isInstanceOf(ConflictException.class);
        verify(studentRepository, never()).delete(any());
        verify(userRepository, never()).delete(any());
    }
}

