package com.uninorte.segparcial.ui.clientform;

import android.Manifest;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Toast;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.gson.Gson;
import com.uninorte.segparcial.data.repo.LogRepository;
import com.uninorte.segparcial.databinding.ActivityClientFormBinding;
import com.uninorte.segparcial.network.ApiService;
import com.uninorte.segparcial.network.RetrofitClient;

import java.io.InputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ClientFormActivity extends AppCompatActivity {

    private ActivityClientFormBinding binding;
    private Uri uri1, uri2, uri3;
    private LogRepository logRepository;
    private Uri tempTarget;

    private final ActivityResultLauncher<String> requestCameraPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted ->
                    Toast.makeText(this, granted ? "Permiso cámara concedido" : "Permiso cámara denegado", Toast.LENGTH_SHORT).show()
            );

    private ActivityResultLauncher<Uri> takePictureLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityClientFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        logRepository = new LogRepository(getApplicationContext());

        takePictureLauncher = registerForActivityResult(new ActivityResultContracts.TakePicture(), result -> {
            if (result != null && result) {
                if (tempTarget == uri1) Toast.makeText(this, "Foto 1 capturada", Toast.LENGTH_SHORT).show();
                if (tempTarget == uri2) Toast.makeText(this, "Foto 2 capturada", Toast.LENGTH_SHORT).show();
                if (tempTarget == uri3) Toast.makeText(this, "Foto 3 capturada", Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnFoto1.setOnClickListener(v -> captureInto(1));
        binding.btnFoto2.setOnClickListener(v -> captureInto(2));
        binding.btnFoto3.setOnClickListener(v -> captureInto(3));
        binding.btnEnviar.setOnClickListener(v -> sendData());

        ensurePermissions();
        // === PERMISOS EN TIEMPO DE EJECUCIÓN (Android 13+ y anteriores) ===
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(new String[]{Manifest.permission.READ_MEDIA_IMAGES}, 200);
        } else {
            requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 201);
        }

    }

    private boolean isOnline() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        Network nw = cm.getActiveNetwork();
        if (nw == null) return false;
        NetworkCapabilities cap = cm.getNetworkCapabilities(nw);
        return cap != null && (cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                || cap.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                || cap.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
    }

    private void ensurePermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestCameraPermission.launch(Manifest.permission.CAMERA);
        }
    }

    private Uri createImageUri(String name) {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, name + ".jpg");
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
        return getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
    }

    private void captureInto(int which) {
        try {
            Uri target = createImageUri("cliente_foto_" + which + "_" + System.currentTimeMillis());
            if (which == 1) uri1 = target;
            if (which == 2) uri2 = target;
            if (which == 3) uri3 = target;
            tempTarget = target;
            takePictureLauncher.launch(target);
        } catch (Exception e) {
            logRepository.logError("Error al capturar foto: " + e.getMessage(), "ClientFormActivity");
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private MultipartBody.Part filePartFromUri(String partName, Uri uri) {
        try {
            if (uri == null) return null;
            InputStream is = getContentResolver().openInputStream(uri);
            if (is == null) return null;

            byte[] bytes = is.readAllBytes();
            is.close();

            RequestBody body = RequestBody.create(bytes, MediaType.parse("image/jpeg"));
            return MultipartBody.Part.createFormData(partName, partName + ".jpg", body);
        } catch (Exception e) {
            logRepository.logError("filePartFromUri: " + e.getMessage(), "ClientFormActivity");
            return null;
        }
    }
    private void sendData() {
        if (!isOnline()) {
            Toast.makeText(this, "Sin conexión a internet", Toast.LENGTH_LONG).show();
            logRepository.logError("Intento sin internet", "ClientFormActivity");
            return;
        }

        try {
            String ci = binding.etCi.getText().toString().trim();
            String nombre = binding.etNombre.getText().toString().trim();
            String direccion = binding.etDireccion.getText().toString().trim();
            String telefono = binding.etTelefono.getText().toString().trim();

            if (ci.isEmpty() || nombre.isEmpty()) {
                Toast.makeText(this, "CI y Nombre son obligatorios", Toast.LENGTH_SHORT).show();
                return;
            }

            ClientPayload payload = new ClientPayload(ci, nombre, direccion, telefono);
            String json = new Gson().toJson(payload);
            RequestBody jsonBody = RequestBody.create(json, MediaType.parse("application/json"));

            MultipartBody.Part p1 = filePartFromUri("fotoCasa1", uri1);
            MultipartBody.Part p2 = filePartFromUri("fotoCasa2", uri2);
            MultipartBody.Part p3 = filePartFromUri("fotoCasa3", uri3);

            ApiService api = RetrofitClient.getInstance(this).create(ApiService.class);

            Call<ResponseBody> call = api.uploadClient(jsonBody, p1, p2, p3);
            call.enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                    Toast.makeText(ClientFormActivity.this, "Enviado ✅ Código: " + response.code(), Toast.LENGTH_LONG).show();
                }

                @Override
                public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                    logRepository.logError("Fallo Retrofit: " + t.getMessage(), "ClientFormActivity");
                    Toast.makeText(ClientFormActivity.this, "Error de red: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });

        } catch (Exception e) {
            logRepository.logError("Error al enviar: " + e.getMessage(), "ClientFormActivity");
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    static class ClientPayload {
        String ci, nombreCompleto, direccion, telefono;
        ClientPayload(String ci, String nombreCompleto, String direccion, String telefono) {
            this.ci = ci; this.nombreCompleto = nombreCompleto; this.direccion = direccion; this.telefono = telefono;
        }
    }
}

