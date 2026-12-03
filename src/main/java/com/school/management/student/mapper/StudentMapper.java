package com.school.management.student.mapper;

import com.school.management.student.dto.StudentAuthResponse;
import com.school.management.student.dto.StudentProfileResponse;
import com.school.management.student.entity.Student;
import org.springframework.stereotype.Component;

@Component
public class StudentMapper {

    public StudentAuthResponse toAuthResponse(Student student) {
        return new StudentAuthResponse(
                student.getId(),
                student.getAdmissionNumber(),
                student.getFullName(),
                student.getEmail(),
                student.getStudentClass(),
                student.getSection(),
                student.getRollNumber(),
                student.getAcademicSession(),
                student.getStatus().name(),
                "STUDENT"
        );
    }

    public StudentProfileResponse toProfileResponse(Student student) {
        return new StudentProfileResponse(
                student.getId(),
                student.getAdmissionNumber(),
                student.getFullName(),
                student.getDateOfBirth(),
                student.getGender(),
                student.getBloodGroup(),
                student.getContactNumber(),
                student.getEmail(),
                student.getAddress(),
                student.getFatherName(),
                student.getMotherName(),
                student.getParentContact(),
                student.getStudentClass(),
                student.getSection(),
                student.getRollNumber(),
                student.getAcademicSession(),
                student.getStatus().name()
        );
    }
}