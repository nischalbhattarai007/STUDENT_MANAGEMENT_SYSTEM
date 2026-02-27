package com.studentmanage.dao;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentModel {
    private Long id;
    private String name;
    private String address;
    private String email;
    private String phoneNumber;
    public StudentModel(Long id,String name,String address,String email,String phoneNumber){
        this.id=id;
        this.name=name;
        this.address=address;
        this.email=email;
        this.phoneNumber=phoneNumber;
    }
    public StudentModel(){
        //default constructor
    }
}
