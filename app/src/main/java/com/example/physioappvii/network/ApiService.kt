package com.example.physioappvii.network

import com.example.physioappvii.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    @GET("api/auth/checkDevice/{deviceId}")
    suspend fun checkDevice(@Path("deviceId")deviceId: String): Response<DeviceCheckResponse>

    @POST("api/auth/register")
    suspend fun registerUser(@Body user: Map<String, String>): Response<RegisterResponse>

    @POST("api/auth/login")
    suspend fun login(@Body loginRequest: LoginRequest): Response<LoginResponse>

    @GET("api/auth/checkEmail/{email}")
    suspend fun checkEmail(@Path("email") email: String): Response<EmailExistsResponse>

    @GET("api/patient/by-device")
    suspend fun getPatientByDeviceId(
        @Header("Authorization") authHeader: String,
        @Query("deviceId") deviceId: String): Response<Patient>

    @GET("api/doctor/by-device")
    suspend fun getDoctorByDeviceId(
        @Header("Authorization") authHeaders: String,
        @Query("deviceId") deviceId: String
    ): Response<DoctorIdResponse>

    @POST("api/patient/add")
    suspend fun addPatient(
        @Header("Authorization") token: String,
        @Body patient: Patient
    ): Response<AddPatientResponse>

    @POST("api/doctor/add")
    suspend fun addDoctor(
        @Header("Authorization") token: String,
        @Body doctor: Doctor
    ): Response<AddDoctorResponse>


    @PUT("api/patient/update-doctor/{patientUserId}")
    suspend fun updatePatientDoctorId(
        @Header("Authorization") token: String,
        @Path("patientUserId") userId: String,
        @Body request: UpdateDoctorRequest
    ): Response<Patient>

    @GET("api/patient/exercise")
    suspend fun getMyExercises(
        @Header("Authorization") token: String
    ): Response<List<AssignedExerciseResponse>>

    @GET("api/doctor/my-patient-list")
    suspend fun getAssignedPatients(
        @Header("Authorization") token: String
    ): Response<List<PatientResponse>>

    @GET("api/doctor/details/{patientId}")
    suspend fun getPatientDetails(
        @Path("patientId") patientId: String,
        @Header("Authorization") token: String
    ): Response<PatientResponse>

    @GET("api/doctor/assigned-exercises/{patientUserId}")
    suspend fun getAssignedExercises(
        @Path("patientUserId") patientUserId: String,
        @Header("Authorization") token:String
    ): Response<List<AssignedExerciseResponse>>

    @PUT("api/doctor/update-assessment/{patientId}")
    suspend fun updatePatientAssessment(
        @Path("patientId") patientId: String,
        @Header("Authorization") token: String,
        @Body assessment: UpdateAssessmentRequest
    ): Response<Unit> // To be added in backend

    @POST("api/doctor/assign-exercise")
    suspend fun assignExercise(
        @Body request: ExerciseAssignmentRequest,
        @Header("Authorization") token: String
    ): Response<ExerciseAssignmentResponse>

    @GET("api/patient/exercisebyId/{id}")
    suspend fun getExerciseById(
        @Path("id") id: String,
        @Header("Authorization") token: String
    ): Response<ExerciseResponse>

    @POST("api/patient/exercises/{id}/progress") // Adjust endpoint as necessary
    suspend fun updateExerciseProgress(
        @Path("id") id: String,
        @Header("Authorization") token: String,
        @Body data: UpdateProgressRequest
    ): Response<Unit>
}