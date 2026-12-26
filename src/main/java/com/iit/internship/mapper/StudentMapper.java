package com.iit.internship.mapper;

import com.iit.internship.dto.response.StudentResponseDto;
import com.iit.internship.entity.Student;
import org.springframework.stereotype.Component;

@Component
public class StudentMapper {

    public StudentResponseDto toDto(Student student) {
        return new StudentResponseDto(
                student.getId(),
                student.getStudentCode(),
                student.getFirstName(),
                student.getLastName(),
                student.getFullName(),
                student.getUser().getEmail(),
                student.getPhone(),
                student.getProgram(),
                student.getAcademicLevel(),
                student.getUser().isEnabled()
        );
    }
}

