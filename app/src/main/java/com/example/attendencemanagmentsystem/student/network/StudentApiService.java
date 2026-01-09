package com.example.attendencemanagmentsystem.student.network;

import com.example.attendencemanagmentsystem.student.models.Attendance;
import com.example.attendencemanagmentsystem.student.models.StudentLoginRequest;
import com.example.attendencemanagmentsystem.student.models.StudentLoginResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface StudentApiService {

    @POST("auth/student/login")
    Call<StudentLoginResponse> loginStudent(@Body StudentLoginRequest loginRequest);

    @GET("student/attendance/{studentId}")
    Call<List<Attendance>> getAttendance(@Path("studentId") int studentId);
}
