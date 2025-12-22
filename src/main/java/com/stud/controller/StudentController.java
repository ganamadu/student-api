package com.stud.controller;

import com.stud.model.Student;
import com.stud.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("stud")
@RequiredArgsConstructor
public class StudentController {

    @Autowired
    private StudentService studentService;

    @GetMapping("/{id}")
    public Mono<Student> getStudentById(@PathVariable("id") String id) {
        return studentService.getStudent(id);
    }

    @PostMapping
    public Mono<Student> saveStudent(@RequestBody Student student) {
        return studentService.saveStudent(student);
    }

}
