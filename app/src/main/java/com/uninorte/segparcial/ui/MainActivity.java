package com.uninorte.segparcial.ui;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.uninorte.segparcial.databinding.ActivityMainBinding;
import com.uninorte.segparcial.ui.clientform.ClientFormActivity;
import com.uninorte.segparcial.ui.multiupload.MultiUploadActivity;
import com.uninorte.segparcial.work.WorkSchedulers;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnClientForm.setOnClickListener(v ->
                startActivity(new Intent(this, ClientFormActivity.class)));

        binding.btnMultiUpload.setOnClickListener(v ->
                startActivity(new Intent(this, MultiUploadActivity.class)));

        // Enqueue self-rescheduling worker every 5 minutes
        WorkSchedulers.enqueueLogSyncLoop(this);
    }
}
