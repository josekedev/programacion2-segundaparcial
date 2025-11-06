package com.bancojaponesa.app;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import com.bancojaponesa.app.data.remote.ApiResponse;
import com.bancojaponesa.app.data.remote.ApiService;
import com.bancojaponesa.app.data.remote.ClienteData;
import com.bancojaponesa.app.data.remote.RetrofitClient;
import com.bancojaponesa.app.data.repository.LogRepository;
import com.bancojaponesa.app.databinding.ActivityRegistroClienteBinding;
import com.google.gson.Gson;
import java.io.File;
import java.io.IOException;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegistroClienteActivity extends AppCompatActivity {

    private ActivityRegistroClienteBinding binding;
    private LogRepository logRepository;

    private Uri fotoCasa1Uri;
    private Uri fotoCasa2Uri;
    private Uri fotoCasa3Uri;

    private File currentPhotoFile;
    private int currentPhotoType = 0;

    private final ActivityResultLauncher<Uri> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicture(),
            success -> {
                if (success && currentPhotoFile != null) {
                    switch (currentPhotoType) {
                        case 1:
                            fotoCasa1Uri = Uri.fromFile(currentPhotoFile);
                            binding.tvFoto1Status.setText("✓ Capturada");
                            break;
                        case 2:
                            fotoCasa2Uri = Uri.fromFile(currentPhotoFile);
                            binding.tvFoto2Status.setText("✓ Capturada");
                            break;
                        case 3:
                            fotoCasa3Uri = Uri.fromFile(currentPhotoFile);
                            binding.tvFoto3Status.setText("✓ Capturada");
                            break;
                    }
                } else {
                    logRepository.insertLog(
                            "Error al capturar foto " + currentPhotoType,
                            "RegistroClienteActivity"
                    );
                }
            }
    );

    private final ActivityResultLauncher<String> cameraPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            granted -> {
                if (granted) {
                    capturePhoto(currentPhotoType);
                } else {
                    Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegistroClienteBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        logRepository = new LogRepository(this);

        setupListeners();
    }

    private void setupListeners() {
        binding.btnCapturarFoto1.setOnClickListener(v -> {
            currentPhotoType = 1;
            checkCameraPermissionAndCapture();
        });

        binding.btnCapturarFoto2.setOnClickListener(v -> {
            currentPhotoType = 2;
            checkCameraPermissionAndCapture();
        });

        binding.btnCapturarFoto3.setOnClickListener(v -> {
            currentPhotoType = 3;
            checkCameraPermissionAndCapture();
        });

        binding.btnEnviar.setOnClickListener(v -> enviarDatos());
    }

    private void checkCameraPermissionAndCapture() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            capturePhoto(currentPhotoType);
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void capturePhoto(int photoType) {
        try {
            currentPhotoFile = createImageFile("foto_casa_" + photoType);
            Uri photoUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    currentPhotoFile
            );
            cameraLauncher.launch(photoUri);
        } catch (IOException e) {
            logRepository.insertLog(
                    "Error al preparar cámara: " + e.getMessage(),
                    "RegistroClienteActivity"
            );
            Toast.makeText(this, "Error al abrir cámara", Toast.LENGTH_SHORT).show();
        }
    }

    private File createImageFile(String name) throws IOException {
        File storageDir = getExternalFilesDir("Pictures");
        return File.createTempFile(
                name + "_" + System.currentTimeMillis() + "_",
                ".jpg",
                storageDir
        );
    }

    private void enviarDatos() {
        String ci = binding.etCi.getText().toString().trim();
        String nombre = binding.etNombre.getText().toString().trim();
        String direccion = binding.etDireccion.getText().toString().trim();
        String telefono = binding.etTelefono.getText().toString().trim();

        if (!validarFormulario(ci, nombre, direccion, telefono)) {
            return;
        }

        if (fotoCasa1Uri == null || fotoCasa2Uri == null || fotoCasa3Uri == null) {
            Toast.makeText(this, "Debe capturar las 3 fotos", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnEnviar.setEnabled(false);
        binding.progressBar.setVisibility(View.VISIBLE);

        try {
            ClienteData clienteData = new ClienteData(ci, nombre, direccion, telefono);
            String clienteJson = new Gson().toJson(clienteData);
            RequestBody clienteBody = RequestBody.create(
                    MediaType.parse("application/json"),
                    clienteJson
            );

            MultipartBody.Part foto1Part = prepareFilePart("fotoCasa1", fotoCasa1Uri);
            MultipartBody.Part foto2Part = prepareFilePart("fotoCasa2", fotoCasa2Uri);
            MultipartBody.Part foto3Part = prepareFilePart("fotoCasa3", fotoCasa3Uri);

            ApiService apiService = RetrofitClient.getApiService();
            Call<ApiResponse> call = apiService.registrarCliente(
                    clienteBody, foto1Part, foto2Part, foto3Part
            );

            call.enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                    binding.btnEnviar.setEnabled(true);
                    binding.progressBar.setVisibility(View.GONE);

                    if (response.isSuccessful()) {
                        Toast.makeText(
                                RegistroClienteActivity.this,
                                "Cliente registrado exitosamente",
                                Toast.LENGTH_SHORT
                        ).show();
                        logRepository.insertLog(
                                "Cliente registrado: CI " + ci,
                                "RegistroClienteActivity"
                        );
                        finish();
                    } else {
                        Toast.makeText(
                                RegistroClienteActivity.this,
                                "Error en servidor: " + response.code(),
                                Toast.LENGTH_LONG
                        ).show();
                        logRepository.insertLog(
                                "Error al registrar cliente: " + response.code(),
                                "RegistroClienteActivity"
                        );
                    }
                }

                @Override
                public void onFailure(Call<ApiResponse> call, Throwable t) {
                    binding.btnEnviar.setEnabled(true);
                    binding.progressBar.setVisibility(View.GONE);

                    Toast.makeText(
                            RegistroClienteActivity.this,
                            "Error al enviar datos: " + t.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                    logRepository.insertLog(
                            "Error al registrar cliente: " + t.getMessage(),
                            "RegistroClienteActivity"
                    );
                }
            });

        } catch (Exception e) {
            binding.btnEnviar.setEnabled(true);
            binding.progressBar.setVisibility(View.GONE);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private boolean validarFormulario(String ci, String nombre, String direccion, String telefono) {
        if (ci.isEmpty()) {
            binding.etCi.setError("Campo requerido");
            return false;
        }
        if (nombre.isEmpty()) {
            binding.etNombre.setError("Campo requerido");
            return false;
        }
        if (direccion.isEmpty()) {
            binding.etDireccion.setError("Campo requerido");
            return false;
        }
        if (telefono.isEmpty()) {
            binding.etTelefono.setError("Campo requerido");
            return false;
        }
        return true;
    }

    private MultipartBody.Part prepareFilePart(String partName, Uri fileUri) {
        File file = new File(fileUri.getPath());
        RequestBody requestFile = RequestBody.create(
                MediaType.parse("image/jpeg"),
                file
        );
        return MultipartBody.Part.createFormData(partName, file.getName(), requestFile);
    }
}