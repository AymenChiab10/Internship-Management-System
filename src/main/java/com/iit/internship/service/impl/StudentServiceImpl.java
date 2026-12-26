package com.iit.internship.service.impl;

import com.iit.internship.dto.request.StudentRequestDto;
import com.iit.internship.dto.response.StudentResponseDto;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.User;
import com.iit.internship.entity.enums.Role;
import com.iit.internship.exception.BusinessRuleException;
import com.iit.internship.exception.ConflictException;
import com.iit.internship.exception.ResourceNotFoundException;
import com.iit.internship.mapper.StudentMapper;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.UserRepository;
import com.iit.internship.service.StudentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final InternshipRepository internshipRepository;
    private final PasswordEncoder passwordEncoder;
    private final StudentMapper studentMapper;

    public StudentServiceImpl(StudentRepository studentRepository,
                              UserRepository userRepository,
                              InternshipRepository internshipRepository,
                              PasswordEncoder passwordEncoder,
                              StudentMapper studentMapper) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.internshipRepository = internshipRepository;
        this.passwordEncoder = passwordEncoder;
        this.studentMapper = studentMapper;
    }

    @Override
    public Page<StudentResponseDto> search(String keyword, Pageable pageable) {
        return studentRepository.search(keyword, pageable).map(studentMapper::toDto);
    }

    @Override
    public List<StudentResponseDto> findAll() {
        return studentRepository.findAllByOrderByLastNameAscFirstNameAsc()
                .stream()
                .map(studentMapper::toDto)
                .toList();
    }

    @Override
    public StudentResponseDto findById(Long id) {
        Student student = studentRepository.findWithUserById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Etudiant", id));
        return studentMapper.toDto(student);
    }

    @Override
    @Transactional
    public StudentResponseDto create(StudentRequestDto dto) {
        if (dto.password() == null || dto.password().isBlank()) {
            throw new BusinessRuleException("Le mot de passe est obligatoire lors de la creation d'un etudiant.");
        }
        String normalizedEmail = dto.email().trim().toLowerCase();
        String normalizedCode = dto.studentCode().trim();

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("Un compte utilisateur existe deja avec l'email : " + normalizedEmail);
        }
        if (studentRepository.existsByStudentCodeIgnoreCase(normalizedCode)) {
            throw new ConflictException("Un etudiant existe deja avec le matricule : " + normalizedCode);
        }

        boolean enabled = dto.enabled() == null || dto.enabled();
        User user = new User(normalizedEmail, passwordEncoder.encode(dto.password()), Role.ROLE_STUDENT, enabled);
        user = userRepository.save(user);

        Student student = new Student(
                normalizedCode,
                dto.firstName().trim(),
                dto.lastName().trim(),
                trimOrNull(dto.phone()),
                dto.program().trim(),
                dto.academicLevel().trim(),
                user
        );
        return studentMapper.toDto(studentRepository.save(student));
    }

    @Override
    @Transactional
    public StudentResponseDto update(Long id, StudentRequestDto dto) {
        Student student = studentRepository.findWithUserById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Etudiant", id));

        String normalizedEmail = dto.email().trim().toLowerCase();
        String normalizedCode = dto.studentCode().trim();
        User user = student.getUser();

        if (!user.getEmail().equalsIgnoreCase(normalizedEmail)
                && userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("Un compte utilisateur existe deja avec l'email : " + normalizedEmail);
        }
        if (studentRepository.existsByStudentCodeIgnoreCaseAndIdNot(normalizedCode, id)) {
            throw new ConflictException("Un autre etudiant possede deja le matricule : " + normalizedCode);
        }

        user.setEmail(normalizedEmail);
        if (dto.password() != null && !dto.password().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(dto.password()));
        }
        if (dto.enabled() != null) {
            user.setEnabled(dto.enabled());
        }

        student.setStudentCode(normalizedCode);
        student.setFirstName(dto.firstName().trim());
        student.setLastName(dto.lastName().trim());
        student.setPhone(trimOrNull(dto.phone()));
        student.setProgram(dto.program().trim());
        student.setAcademicLevel(dto.academicLevel().trim());

        return studentMapper.toDto(studentRepository.save(student));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Student student = studentRepository.findWithUserById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Etudiant", id));
        if (internshipRepository.existsByStudentId(id)) {
            throw new ConflictException(
                    "Impossible de supprimer cet etudiant car il est lie a au moins un stage. Desactivez son compte a la place."
            );
        }
        User user = student.getUser();
        studentRepository.delete(student);
        userRepository.delete(user);
    }

    private String trimOrNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}

