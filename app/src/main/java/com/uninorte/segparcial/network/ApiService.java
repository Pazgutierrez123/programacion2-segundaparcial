package com.uninorte.segparcial.network;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface ApiService {

    // === YA EXISTENTES ===
    @Multipart
    @POST(".")
    Call<ResponseBody> uploadClient(
            @Part("datos") RequestBody jsonDatos,
            @Part MultipartBody.Part fotoCasa1,
            @Part MultipartBody.Part fotoCasa2,
            @Part MultipartBody.Part fotoCasa3
    );

    @Multipart
    @POST(".")
    Call<ResponseBody> uploadZip(
            @Part("ci") RequestBody ci,
            @Part MultipartBody.Part archivoZip
    );

    // === ➕ NUEVO MÉTODO PARA WorkManager (Logs) ===
    @POST(".")
    Call<ResponseBody> sendLogs(@Body RequestBody body);
}
