package com.stud.service;

import com.mongodb.DuplicateKeyException;
import com.stud.exception.StudentNotFoundException;
import com.stud.model.Student;
import com.stud.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.ReactiveHashOperations;
import org.springframework.data.redis.core.ReactiveRedisOperations;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class StudentService {
    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);
    private final String KEY = "STD";

    @Autowired
    private final StudentRepository studentRepository;

    private ReactiveRedisOperations<String, Student> redisStudentOperations;

    private ReactiveHashOperations<String, String, Student> reactiveValueOps;

    @Autowired
    public StudentService(StudentRepository studentRepository, ReactiveRedisOperations<String, Student> redisStudentOperations) {
        this.studentRepository = studentRepository;
        this.redisStudentOperations = redisStudentOperations;
        this.reactiveValueOps = redisStudentOperations.opsForHash();
    }

    public Mono<Student> getStudent(String id) {
        return reactiveValueOps.get(KEY, id)
                .doOnNext(stud ->logger.info("Get the details from Redis: "+stud.getId()))
                .switchIfEmpty(
                        studentRepository.findById(id)
                                .doOnNext(stud ->logger.info("Get the details from DB: "+stud.getId()))
                                .flatMap(stud -> reactiveValueOps.put(KEY, stud.getId(), stud)
                                        .doOnSuccess(success->logger.info("Inserted details in Redis: {}", stud.getId()))
                                        .thenReturn(stud))
                )
                .doOnNext(stud -> logger.info("Student not found: {} ", id))
                .switchIfEmpty(Mono.error(new StudentNotFoundException("Student not found: " + id)));
    }


    public Mono<Student> saveStudent(Student student) {
        String redisKey = KEY+student.getId();
        return studentRepository.save(student)
                .flatMap(stud->
                        reactiveValueOps.put(KEY,stud.getId(), stud)
                .thenReturn(stud))
                .onErrorResume(DuplicateKeyException.class,
                        cause -> studentRepository.findById(student.getId()));
    }

    public Mono<Void> deleteStudent(String id) {
        return studentRepository.deleteById(id);
    }




}
