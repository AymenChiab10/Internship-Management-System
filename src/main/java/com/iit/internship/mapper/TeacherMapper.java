package com.iit.internship.mapper;

import com.iit.internship.dto.response.TeacherResponseDto;
import com.iit.internship.entity.Teacher;
import org.springframework.stereotype.Component;

@Component
public class TeacherMapper {

    public TeacherResponseDto toDto(Teacher teacher) {
        return new TeacherResponseDto(
                teacher.getId(),
                teacher.getTeacherCode(),
                teacher.getFirstName(),
                teacher.getLastName(),
                teacher.getFullName(),
                teacher.getUser().getEmail(),
                teacher.getPhone(),
                teacher.getDepartment(),
                teacher.getSpecialty(),
                teacher.getUser().isEnabled()
        );
    }
}

