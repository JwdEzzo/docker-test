package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.dto.request.CreateStudentRequestDto;
import com.example.demo.model.Course;
import com.example.demo.model.Student;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.StudentRepository;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public StudentService(StudentRepository studentRepository, CourseRepository courseRepository) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Student getStudentById(Long id) {
        return studentRepository.findById(id).orElse(null);
    }

    public Student createStudent(CreateStudentRequestDto requestDto) {
        List<Course> courses = requestDto.getCourseCodes().stream()
                .map(courseRepository::findByCode)
                .toList();

        Student student = new Student();
        student.setName(requestDto.getName());
        student.setCourses(courses);

        // IMPORTANT: Update the owner side of the relationship
        for (Course course : courses) {
            if (course.getStudents() == null) {
                course.setStudents(new ArrayList<>());
            }
            course.getStudents().add(student);
        }

        return studentRepository.save(student);
    }

    public Student createStudent2(CreateStudentRequestDto requestDto) {
        Student student = new Student();
        student.setName(requestDto.getName());
        student.setCourses(new ArrayList<>()); // Initialize list

        requestDto.getCourseCodes().stream()
                .map(courseRepository::findByCode)
                .forEach(student::addCourse); // Uses the helper method

        return studentRepository.save(student);
}

    public void deleteStudent(Long id) {
        studentRepository.deleteById(id);
    }
}