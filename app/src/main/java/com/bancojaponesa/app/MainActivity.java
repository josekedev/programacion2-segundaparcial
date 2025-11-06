package com.bancojaponesa.app;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.bancojaponesa.app.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnRegistroCliente.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RegistroClienteActivity.class);
            startActivity(intent);
        });

        binding.btnCargaArchivos.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CargaArchivosActivity.class);
            startActivity(intent);
        });
    }
}