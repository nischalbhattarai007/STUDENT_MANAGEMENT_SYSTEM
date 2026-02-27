package com.studentmanage.dto;

import com.studentmanage.entity.StudentEntity;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.jpa.repository.JpaRepository;
import io.micronaut.data.repository.CrudRepository;

import java.util.Optional;

@Repository
public interface StudentRepo extends JpaRepository<StudentEntity,Long> {
    Optional<StudentEntity> findByEmail(String email);
}
