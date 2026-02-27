package com.studentmanage.entity;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
@Serdeable
@Entity
@Table(name="student_data")
public class StudentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "Name cannot be null")
    @Size(max = 50, message = "Name cannot be long more than 50")
    private String name;
    @NotBlank(message = "Address cannot be empty")
    private String address;
    @NotBlank(message = "Email cannot be empty")
    @Email(message = "Invalid email format")
    private String email;
    @NotBlank(message = "Phone number cannot be empty")
    @Size(min=10,max = 10,message = "phone number should be 10 digit and valid format")
    private String phoneNumber;
    public StudentEntity(String name,String address,String email,String phoneNumber){
        this.name=name;
        this.address=address;
        this.email=email;
        this.phoneNumber=phoneNumber;
    }
    public StudentEntity(){
        //default constructor
    }
}
