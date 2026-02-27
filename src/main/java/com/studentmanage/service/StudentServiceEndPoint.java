package com.studentmanage.service;

import com.studentmanage.*;
import com.studentmanage.dao.StudentModel;
import com.studentmanage.entity.StudentEntity;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import io.micronaut.grpc.annotation.GrpcService;
import jakarta.inject.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

@GrpcService
public class StudentServiceEndPoint extends STUDENT_MANAGEMENT_SYSTEMServiceGrpc.
        STUDENT_MANAGEMENT_SYSTEMServiceImplBase {
    private static final Logger logger = LoggerFactory.getLogger(StudentServiceEndPoint.class);
    private final StudentService studentService;
    @Inject
    public StudentServiceEndPoint(StudentService studentService) {
        this.studentService = studentService;
    }
    public void addStudent(RequestStudent requestStudent, StreamObserver<ResponseStudent> responseObserver){
      try{
          if(requestStudent==null){
              throw new IllegalArgumentException("Request cannot be null");
          }
          if(requestStudent.getName().isEmpty()){
              throw new IllegalArgumentException("Name cannot be null");
          }
          if(requestStudent.getAddress().isEmpty()){
              throw new IllegalArgumentException("Address cannot be null");
          }
          String email=requestStudent.getEmail();
          if(requestStudent.getEmail().isEmpty()){
              throw new IllegalArgumentException("Email cannot be null");
          }
          if(studentService.emailExists(requestStudent.getEmail())){
              responseObserver.onError(
                      Status.ALREADY_EXISTS
                              .withDescription(" Email already exists : " + requestStudent.getEmail())
                              .asRuntimeException()
              );
          }
          if(!email.contains("@")){
              throw new IllegalArgumentException("Email must contains @");
          }
          if(requestStudent.getPhoneNumber().isEmpty()){
              throw new IllegalArgumentException("Phone number cannot be empty");
          }
          String phone=requestStudent.getPhoneNumber();
          if(phone.length()!=10){
              throw new IllegalArgumentException("Phone number must be 10 digit");
          }
          if(!(phone.startsWith("98") || phone.startsWith("97"))){
              throw new IllegalArgumentException("Phone number must start with 98 or 97");
          }
          if (!phone.matches("\\d+")) {
              throw new IllegalArgumentException("Phone number must contain only digits");
          }

        StudentModel studentModel=new StudentModel(
                requestStudent.getId(),
                requestStudent.getName(),
                requestStudent.getAddress(),
                requestStudent.getEmail(),
                requestStudent.getPhoneNumber());
        StudentModel savedStudent=studentService.addStudent(studentModel);
        ResponseStudent response=ResponseStudent.newBuilder()
                .setId(savedStudent.getId())
                .setName(savedStudent.getName())
                .setAddress(savedStudent.getAddress())
                .setEmail(savedStudent.getEmail())
                .setPhoneNumber(savedStudent.getPhoneNumber())
                .build();
        logger.info("Student added Successfully : {} " + studentModel.getId());
        responseObserver.onNext(response);
        responseObserver.onCompleted();
      }
      catch (IllegalArgumentException e){
          logger.warn("Validation failed : {}" + e.getMessage());
          responseObserver.onError(
                  Status.INTERNAL
                          .withDescription(e.getMessage())
                          .asRuntimeException()
          );
      }
      catch(Exception e){
          logger.error("Internal server error : {}" + e);
          responseObserver.onError(
                  Status.INTERNAL
                          .withDescription("Internal server error")
                          .asRuntimeException()
          );
      }
    }
    public void getStudentById(StudentId studentId, StreamObserver<ResponseStudent> responseObserver){
        try{
        StudentModel model=studentService.getStudentById(studentId.getId());
        if(model==null){
            responseObserver.onError(
                    Status.NOT_FOUND
                            .withDescription("Student with id" + studentId.getId() +" not found")
                            .asRuntimeException()
            );
            return;
        }
        ResponseStudent responseStudent=ResponseStudent.newBuilder()
                .setId(model.getId())
                .setName(model.getName())
                .setAddress(model.getAddress())
                .setEmail(model.getEmail())
                .setPhoneNumber(model.getPhoneNumber())
                .build();
        logger.info("Student id fetch successfully : {} " , studentId.getId());
        responseObserver.onNext(responseStudent);
        responseObserver.onCompleted();
    }
    catch(Exception e){
            logger.error("Error fetching student with id : {}" , studentId.getId(),e);
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Internal server error")
                            .asRuntimeException()
            );
    }
}
public void deleteStudent(StudentId studentId, StreamObserver<DeleteResponse> responseObserver){
        try{
            boolean deleted=studentService.deleteStudent(studentId.getId());
            if(!deleted){
                logger.warn(" Student with id : {} ", studentId.getId() + " not found ");
                responseObserver.onError(
                        Status.NOT_FOUND
                                .withDescription("Student with id :"+studentId.getId() +"not found")
                                .asRuntimeException()
                );
                return;
            }
            DeleteResponse deleteResponse=DeleteResponse.newBuilder()
                    .setMessage(" Student with id " + studentId.getId() + " deleted successfully ")
                    .build();
            logger.info("Student deleted successfully with ID: {}", studentId.getId());
            responseObserver.onNext(deleteResponse);
            responseObserver.onCompleted();
        }
        catch(Exception e){
            logger.error("Error deleting student with id : {}",studentId.getId(),e);
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Internal Server Error")
                            .asRuntimeException()
            );
    }
}
public void getAllStudent(Empty empty,StreamObserver<ResponseStudent> responseObserver){
    try {
    List<StudentModel> students = studentService.getAllStudent();
    if(students.isEmpty()){
        responseObserver.onError(
                Status.NOT_FOUND
                        .withDescription("Student not found")
                        .asRuntimeException()
        );
        return ;
    }
        for(StudentModel model : students){

            ResponseStudent response =
                    ResponseStudent.newBuilder()
                            .setId(model.getId())
                            .setName(model.getName())
                            .setAddress(model.getAddress())
                            .build();

            responseObserver.onNext(response);
        }

        responseObserver.onCompleted();
    } catch (Exception e) {
        logger.error("Error fetching student",e);
        responseObserver.onError(
                Status.INTERNAL
                        .withDescription("Internal Server Error")
                        .asRuntimeException()
        );
    }
}
public void updateStudent(RequestStudent requestStudent,StreamObserver<ResponseStudent> responseObserver){
    try{
        // Convert request → model
        StudentModel studentModel = new StudentModel(
                requestStudent.getId(),
                requestStudent.getName(),
                requestStudent.getAddress(),
                requestStudent.getEmail(),
                requestStudent.getPhoneNumber()
        );
// Call service update
        StudentModel updatedStudent = studentService.updateStudent(studentModel);

        // Build response
        ResponseStudent response = ResponseStudent.newBuilder()
                .setId(updatedStudent.getId())
                .setName(updatedStudent.getName())
                .setAddress(updatedStudent.getAddress())
                .setEmail(updatedStudent.getEmail())
                .setPhoneNumber(updatedStudent.getPhoneNumber())
                .build();
        logger.info("Student updated Successfully");
        responseObserver.onNext(response);
        responseObserver.onCompleted();
}
    catch (RuntimeException e) {

        responseObserver.onError(
                Status.NOT_FOUND
                        .withDescription(e.getMessage())
                        .asRuntimeException()
        );
    }
    catch(Exception e){
        logger.error("Student Update error : " + e);
        responseObserver.onError(
                Status.INTERNAL
                        .withDescription("Internal Server Error")
                        .asRuntimeException()
        );
    }
}
}
