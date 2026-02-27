package com.studentmanage.service;

import com.studentmanage.dao.StudentModel;
import com.studentmanage.dto.StudentRepo;
import com.studentmanage.entity.StudentEntity;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Singleton
public class StudentService {
private final StudentRepo studentRepo;
@Inject
    public StudentService(StudentRepo studentRepo) {
        this.studentRepo = studentRepo;
    }
    public boolean emailExists(String email){
        Optional<StudentEntity> existing=studentRepo.findByEmail(email);
        return existing.isPresent();
    }
    public StudentModel addStudent(StudentModel studentModel){
        StudentEntity studentEntity=new StudentEntity(
                studentModel.getName(),
                studentModel.getAddress(),
                studentModel.getEmail(),
                studentModel.getPhoneNumber());
        studentEntity=studentRepo.save(studentEntity);
        return new StudentModel(
                studentEntity.getId(),
                studentEntity.getName(),
                studentEntity.getAddress(),
                studentEntity.getEmail(),
                studentEntity.getPhoneNumber());
    }

    public StudentModel getStudentById(Long id){
        Optional<StudentEntity> entityOpt=studentRepo.findById(id);
        if(entityOpt.isEmpty()){
            return null;
        }
        StudentEntity entity=entityOpt.get();
        return new StudentModel(entity.getId(),
                entity.getName(),
                entity.getAddress(),
                entity.getEmail(),
                entity.getPhoneNumber());
    }
    public boolean deleteStudent(Long id){
    Optional<StudentEntity> optional=studentRepo.findById(id);
    if(optional.isEmpty()){
        return false;
    }
    studentRepo.deleteById(id);
    return true;
    }
    public List<StudentModel> getAllStudent(){
    List<StudentModel> list=new ArrayList<>();
    for(StudentEntity entity:studentRepo.findAll()){
        list.add(
                new StudentModel(
                        entity.getId(),
                        entity.getName(),
                        entity.getAddress(),
                        entity.getEmail(),
                        entity.getPhoneNumber()
                )
        );

    }
        return list;
    }
    public StudentModel updateStudent(StudentModel studentModel) {

        StudentEntity entity = studentRepo.findById(studentModel.getId())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        // Optional: check email already exists for another student
        Optional<StudentEntity> existing = studentRepo.findByEmail(studentModel.getEmail());
        if(existing.isPresent() && !existing.get().getId().equals(studentModel.getId())){
            throw new RuntimeException("Email already exists");
        }

        entity.setName(studentModel.getName());
        entity.setAddress(studentModel.getAddress());
        entity.setEmail(studentModel.getEmail());
        entity.setPhoneNumber(studentModel.getPhoneNumber());

        entity = studentRepo.update(entity);

        return new StudentModel(
                entity.getId(),
                entity.getName(),
                entity.getAddress(),
                entity.getEmail(),
                entity.getPhoneNumber()
        );
    }
}
