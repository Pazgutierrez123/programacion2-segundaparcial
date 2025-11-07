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

public class LogSyncWorker extends Worker {

    private final LogRepository repo;

    public LogSyncWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
        repo = new LogRepository(context);
    }

    @NonNull
    @Override
    public Result doWork() {

        try {
            // ✅ Obtenemos logs directamente
            List<LogApp> logs = repo.getAllLogs();

            if (logs.isEmpty()) {
                return Result.success(); // No hay nada que enviar
            }

            // ✅ Convertir logs a JSON
            String json = new Gson().toJson(logs);
            RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));

            // ✅ Llamar al API
            ApiService api = RetrofitClient
                    .getInstance(getApplicationContext())
                    .create(ApiService.class);

            Response<ResponseBody> response = api.sendLogs(body).execute();

            if (response.isSuccessful()) {
                repo.clearLogs();  // ✅ limpiar después de enviar
                return Result.success();
            } else {
                return Result.retry();
            }

        } catch (Exception e) {
            return Result.retry();
        }
    }
}
