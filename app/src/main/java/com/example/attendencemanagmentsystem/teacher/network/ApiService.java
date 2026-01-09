package com.example.attendencemanagmentsystem.teacher.network;

import com.example.attendencemanagmentsystem.teacher.models.LoginRequest;
import com.example.attendencemanagmentsystem.teacher.models.LoginResponse;
import com.example.attendencemanagmentsystem.teacher.models.Student;
import com.example.attendencemanagmentsystem.teacher.models.StudentRequest;
import com.example.attendencemanagmentsystem.teacher.models.TakeAttendanceRequest;
import com.example.attendencemanagmentsystem.teacher.models.TeacherRegistrationRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;
import com.example.attendencemanagmentsystem.teacher.models.StudentAttendanceStatus;

public interface ApiService {

    // --- AUTH ---
    @POST("auth/teacher/login")
    Call<LoginResponse> loginTeacher(@Body LoginRequest loginRequest);

    @POST("auth/teacher/register")
    Call<LoginResponse> registerTeacher(@Body TeacherRegistrationRequest registrationRequest);


    // --- CLASS MANAGEMENT ---
    @GET("teacher/classes")
    Call<List<String>> getClasses();


    // --- STUDENT MANAGEMENT ---
    @GET("teacher/students")
    Call<List<Student>> getStudents(@Query("class_name") String className);

    @GET("teacher/students/{id}")
    Call<Student> getStudentById(@Path("id") int studentId, @Query("class_name") String className);

    @POST("teacher/students")
    Call<Student> createStudent(@Body StudentRequest studentRequest);

    @PUT("teacher/students/{id}")
    Call<Student> updateStudent(@Path("id") int studentId, @Body StudentRequest studentRequest);

    @DELETE("teacher/students/{id}")
    Call<Void> deleteStudent(@Path("id") int studentId, @Query("class_name") String className);


    // --- ATTENDANCE ---
    @POST("teacher/attendance")
    Call<Void> postAttendance(@Body TakeAttendanceRequest attendanceRequest);

    @GET("teacher/attendance")
    Call<List<StudentAttendanceStatus>> getAttendanceByDate(@Query("date") String date, @Query("class_name") String className);
}
