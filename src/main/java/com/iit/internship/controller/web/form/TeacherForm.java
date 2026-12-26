package com.iit.internship.controller.web.form;

import com.iit.internship.dto.request.TeacherRequestDto;
import com.iit.internship.dto.response.TeacherResponseDto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class TeacherForm {

    @NotBlank(message = "Le matricule enseignant est obligatoire.")
    @Size(max = 30)
    private String teacherCode;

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

    @NotBlank(message = "Le departement est obligatoire.")
    @Size(max = 120)
    private String department;

    @Size(max = 120)
    private String specialty;

    private boolean enabled = true;

    public static TeacherForm fromDto(TeacherResponseDto dto) {
        TeacherForm form = new TeacherForm();
        form.setTeacherCode(dto.teacherCode());
        form.setFirstName(dto.firstName());
        form.setLastName(dto.lastName());
        form.setEmail(dto.email());
        form.setPhone(dto.phone());
        form.setDepartment(dto.department());
        form.setSpecialty(dto.specialty());
        form.setEnabled(dto.enabled());
        return form;
    }

    public TeacherRequestDto toRequestDto() {
        String pwd = (password == null || password.isBlank()) ? null : password;
        return new TeacherRequestDto(teacherCode, firstName, lastName, email, pwd, phone, department, specialty, enabled);
    }

    public String getTeacherCode() { return teacherCode; }
    public void setTeacherCode(String teacherCode) { this.teacherCode = teacherCode; }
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
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}

