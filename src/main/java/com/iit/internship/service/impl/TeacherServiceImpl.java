package com.iit.internship.service.impl;

import com.iit.internship.dto.request.TeacherRequestDto;
import com.iit.internship.dto.response.TeacherResponseDto;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.entity.enums.Role;
import com.iit.internship.exception.BusinessRuleException;
import com.iit.internship.exception.ConflictException;
import com.iit.internship.exception.ResourceNotFoundException;
import com.iit.internship.mapper.TeacherMapper;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.repository.UserRepository;
import com.iit.internship.service.TeacherService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class TeacherServiceImpl implements TeacherService {

    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final InternshipRepository internshipRepository;
    private final PasswordEncoder passwordEncoder;
    private final TeacherMapper teacherMapper;

    public TeacherServiceImpl(TeacherRepository teacherRepository,
                              UserRepository userRepository,
                              InternshipRepository internshipRepository,
                              PasswordEncoder passwordEncoder,
                              TeacherMapper teacherMapper) {
        this.teacherRepository = teacherRepository;
        this.userRepository = userRepository;
        this.internshipRepository = internshipRepository;
        this.passwordEncoder = passwordEncoder;
        this.teacherMapper = teacherMapper;
    }

    @Override
    public Page<TeacherResponseDto> search(String keyword, Pageable pageable) {
        return teacherRepository.search(keyword, pageable).map(teacherMapper::toDto);
    }

    @Override
    public List<TeacherResponseDto> findAll() {
        return teacherRepository.findAllByOrderByLastNameAscFirstNameAsc()
                .stream()
                .map(teacherMapper::toDto)
                .toList();
    }

    @Override
    public TeacherResponseDto findById(Long id) {
        Teacher teacher = teacherRepository.findWithUserById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", id));
        return teacherMapper.toDto(teacher);
    }

    @Override
    @Transactional
    public TeacherResponseDto create(TeacherRequestDto dto) {
        if (dto.password() == null || dto.password().isBlank()) {
            throw new BusinessRuleException("Le mot de passe est obligatoire lors de la creation d'un enseignant.");
        }
        String normalizedEmail = dto.email().trim().toLowerCase();
        String normalizedCode = dto.teacherCode().trim();

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("Un compte utilisateur existe deja avec l'email : " + normalizedEmail);
        }
        if (teacherRepository.existsByTeacherCodeIgnoreCase(normalizedCode)) {
            throw new ConflictException("Un enseignant existe deja avec le matricule : " + normalizedCode);
        }

        boolean enabled = dto.enabled() == null || dto.enabled();
        User user = new User(normalizedEmail, passwordEncoder.encode(dto.password()), Role.ROLE_TEACHER, enabled);
        user = userRepository.save(user);

        Teacher teacher = new Teacher(
                normalizedCode,
                dto.firstName().trim(),
                dto.lastName().trim(),
                trimOrNull(dto.phone()),
                dto.department().trim(),
                trimOrNull(dto.specialty()),
                user
        );
        return teacherMapper.toDto(teacherRepository.save(teacher));
    }

    @Override
    @Transactional
    public TeacherResponseDto update(Long id, TeacherRequestDto dto) {
        Teacher teacher = teacherRepository.findWithUserById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", id));

        String normalizedEmail = dto.email().trim().toLowerCase();
        String normalizedCode = dto.teacherCode().trim();
        User user = teacher.getUser();

        if (!user.getEmail().equalsIgnoreCase(normalizedEmail)
                && userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("Un compte utilisateur existe deja avec l'email : " + normalizedEmail);
        }
        if (teacherRepository.existsByTeacherCodeIgnoreCaseAndIdNot(normalizedCode, id)) {
            throw new ConflictException("Un autre enseignant possede deja le matricule : " + normalizedCode);
        }

        user.setEmail(normalizedEmail);
        if (dto.password() != null && !dto.password().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(dto.password()));
        }
        if (dto.enabled() != null) {
            user.setEnabled(dto.enabled());
        }

        teacher.setTeacherCode(normalizedCode);
        teacher.setFirstName(dto.firstName().trim());
        teacher.setLastName(dto.lastName().trim());
        teacher.setPhone(trimOrNull(dto.phone()));
        teacher.setDepartment(dto.department().trim());
        teacher.setSpecialty(trimOrNull(dto.specialty()));

        return teacherMapper.toDto(teacherRepository.save(teacher));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Teacher teacher = teacherRepository.findWithUserById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", id));
        if (internshipRepository.existsByTeacherId(id)) {
            throw new ConflictException(
                    "Impossible de supprimer cet enseignant car il encadre au moins un stage. Reaffectez ses stages ou desactivez son compte."
            );
        }
        User user = teacher.getUser();
        teacherRepository.delete(teacher);
        userRepository.delete(user);
    }

    private String trimOrNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}

