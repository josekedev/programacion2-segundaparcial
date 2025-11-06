package com.bancojaponesa.app.data.remote;

import com.bancojaponesa.app.data.local.LogApp;
import java.util.List;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface ApiService {

    @Multipart
    @POST("https://webhook.site/833ff1aa-ab44-414a-817b-354ff9e21ef2")
    Call<ApiResponse> registrarCliente(
            @Part("cliente") RequestBody cliente,
            @Part MultipartBody.Part fotoCasa1,
            @Part MultipartBody.Part fotoCasa2,
            @Part MultipartBody.Part fotoCasa3
    );

    @Multipart
    @POST("your-webhook-id")
    Call<ApiResponse> cargarArchivos(
            @Part("ci") RequestBody ci,
            @Part MultipartBody.Part archivoZip
    );

    @POST("your-webhook-id")
    Call<ApiResponse> sincronizarLogs(@Body List<LogApp> logs);
}
