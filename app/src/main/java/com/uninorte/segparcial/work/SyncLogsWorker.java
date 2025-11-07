package com.uninorte.segparcial.work;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.google.gson.Gson;
import com.uninorte.segparcial.data.entity.LogApp;
import com.uninorte.segparcial.data.repo.LogRepository;
import com.uninorte.segparcial.network.ApiService;
import com.uninorte.segparcial.network.RetrofitClient;

import java.util.List;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;

public class SyncLogsWorker extends Worker {

    private final LogRepository repo;

    public SyncLogsWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
        repo = new LogRepository(context);
    }

    @NonNull
    @Override
    public Result doWork() {

        try {
            // 1. Obtener logs
            List<LogApp> logs = repo.getAllLogs();
            if (logs.isEmpty()) return Result.success(); // No hay nada que enviar

            // 2. Convertir logs a JSON
            String json = new Gson().toJson(logs);
            RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));

            // 3. Enviar con Retrofit
            ApiService api = RetrofitClient.getInstance(getApplicationContext())
                    .create(ApiService.class);

            Call<ResponseBody> call = api.sendLogs(body);
            Response<ResponseBody> response = call.execute();

            if (response.isSuccessful()) {
                // 4. Borrar logs después de enviar
                repo.clearLogs();
                return Result.success();
            } else {
                return Result.retry();
            }

        } catch (Exception e) {
            return Result.retry();
        }
    }
}
