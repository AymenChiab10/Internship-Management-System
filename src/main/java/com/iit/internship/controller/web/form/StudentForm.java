package com.iit.internship.controller.web.form;

import com.iit.internship.dto.request.StudentRequestDto;
import com.iit.internship.dto.response.StudentResponseDto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class StudentForm {

    @NotBlank(message = "Le matricule etudiant est obligatoire.")
    @Size(max = 30)
    private String studentCode;

    @NotBlank(message = "Le prenom est obligatoire.")
    @Size(max = 80)
    private String firstName;

    @NotBlank(message = "Le nom est obligatoire.")
    @Size(max = 80)
    private String lastName;

    @NotBlank(message = "L'email est obligatoire.")
    @Email(message = "Format d'email invalide.")
    @Size(max = 150)
    private String email;

    @Size(max = 100)
    private String password;

    @Size(max = 30)
    private String phone;

    @NotBlank(message = "La filiere est obligatoire.")
    @Size(max = 120)
    private String program;

    @NotBlank(message = "Le niveau academique est obligatoire.")
    @Size(max = 50)
    private String academicLevel;

    private boolean enabled = true;

    public static StudentForm fromDto(StudentResponseDto dto) {
        StudentForm form = new StudentForm();
        form.setStudentCode(dto.studentCode());
        form.setFirstName(dto.firstName());
        form.setLastName(dto.lastName());
        form.setEmail(dto.email());
        form.setPhone(dto.phone());
        form.setProgram(dto.program());
        form.setAcademicLevel(dto.academicLevel());
        form.setEnabled(dto.enabled());
        return form;
    }

    public StudentRequestDto toRequestDto() {
        String pwd = (password == null || password.isBlank()) ? null : password;
        return new StudentRequestDto(studentCode, firstName, lastName, email, pwd, phone, program, academicLevel, enabled);
    }

    public String getStudentCode() { return studentCode; }
    public void setStudentCode(String studentCode) { this.studentCode = studentCode; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getProgram() { return program; }
    public void setProgram(String program) { this.program = program; }
    public String getAcademicLevel() { return academicLevel; }
    public void setAcademicLevel(String academicLevel) { this.academicLevel = academicLevel; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}

