package com.bancojaponesa.app;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.bancojaponesa.app.data.remote.ApiResponse;
import com.bancojaponesa.app.data.remote.ApiService;
import com.bancojaponesa.app.data.remote.RetrofitClient;
import com.bancojaponesa.app.data.repository.LogRepository;
import com.bancojaponesa.app.databinding.ActivityCargaArchivosBinding;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CargaArchivosActivity extends AppCompatActivity {

    private ActivityCargaArchivosBinding binding;
    private LogRepository logRepository;
    private final List<Uri> selectedFiles = new ArrayList<>();

    private final ActivityResultLauncher<String> filePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.GetMultipleContents(),
            uris -> {
                if (uris != null && !uris.isEmpty()) {
                    selectedFiles.clear();
                    selectedFiles.addAll(uris);
                    binding.tvArchivosSeleccionados.setText(uris.size() + " archivo(s) seleccionado(s)");
                }
            }
    );

    private final ActivityResultLauncher<String> storagePermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            granted -> {
                if (granted) {
                    selectFiles();
                } else {
                    Toast.makeText(this, "Permiso de almacenamiento denegado", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCargaArchivosBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        logRepository = new LogRepository(this);

        setupListeners();
    }

    private void setupListeners() {
        binding.btnSeleccionarArchivos.setOnClickListener(v ->
                checkStoragePermissionAndSelect()
        );

        binding.btnEnviarArchivos.setOnClickListener(v -> enviarArchivos());
    }

    private void checkStoragePermissionAndSelect() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            selectFiles();
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED) {
                selectFiles();
            } else {
                storagePermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
            }
        }
    }

    private void selectFiles() {
        filePickerLauncher.launch("*/*");
    }

    private void enviarArchivos() {
        String ci = binding.etCiCliente.getText().toString().trim();

        if (ci.isEmpty()) {
            binding.etCiCliente.setError("Campo requerido");
            return;
        }

        if (selectedFiles.isEmpty()) {
            Toast.makeText(this, "Debe seleccionar al menos un archivo", Toast.LENGTH_SHORT).show();
            return;
        }

        binding.btnEnviarArchivos.setEnabled(false);
        binding.progressBar.setVisibility(View.VISIBLE);

        new Thread(() -> {
            try {
                File zipFile = createZipFile(selectedFiles);

                runOnUiThread(() -> {
                    RequestBody ciBody = RequestBody.create(
                            MediaType.parse("text/plain"),
                            ci
                    );

                    RequestBody zipRequestFile = RequestBody.create(
                            MediaType.parse("application/zip"),
                            zipFile
                    );

                    MultipartBody.Part zipPart = MultipartBody.Part.createFormData(
                            "archivos",
                            zipFile.getName(),
                            zipRequestFile
                    );

                    ApiService apiService = RetrofitClient.getApiService();
                    Call<ApiResponse> call = apiService.cargarArchivos(ciBody, zipPart);

                    call.enqueue(new Callback<ApiResponse>() {
                        @Override
                        public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                            binding.btnEnviarArchivos.setEnabled(true);
                            binding.progressBar.setVisibility(View.GONE);

                            if (response.isSuccessful()) {
                                Toast.makeText(
                                        CargaArchivosActivity.this,
                                        "Archivos enviados exitosamente",
                                        Toast.LENGTH_SHORT
                                ).show();
                                logRepository.insertLog(
                                        "Archivos enviados para CI: " + ci + " (" + selectedFiles.size() + " archivos)",
                                        "CargaArchivosActivity"
                                );
                                zipFile.delete();
                                finish();
                            } else {
                                Toast.makeText(
                                        CargaArchivosActivity.this,
                                        "Error en servidor: " + response.code(),
                                        Toast.LENGTH_LONG
                                ).show();
                                logRepository.insertLog(
                                        "Error al enviar archivos: " + response.code(),
                                        "CargaArchivosActivity"
                                );
                            }
                        }

                        @Override
                        public void onFailure(Call<ApiResponse> call, Throwable t) {
                            binding.btnEnviarArchivos.setEnabled(true);
                            binding.progressBar.setVisibility(View.GONE);

                            Toast.makeText(
                                    CargaArchivosActivity.this,
                                    "Error al enviar archivos: " + t.getMessage(),
                                    Toast.LENGTH_LONG
                            ).show();
                            logRepository.insertLog(
                                    "Error al enviar archivos: " + t.getMessage(),
                                    "CargaArchivosActivity"
                            );
                        }
                    });
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    binding.btnEnviarArchivos.setEnabled(true);
                    binding.progressBar.setVisibility(View.GONE);
                    Toast.makeText(
                            CargaArchivosActivity.this,
                            "Error al crear ZIP: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                    logRepository.insertLog(
                            "Error al crear ZIP: " + e.getMessage(),
                            "CargaArchivosActivity"
                    );
                });
            }
        }).start();
    }

    private File createZipFile(List<Uri> files) throws IOException {
        File zipFile = new File(
                getExternalFilesDir("Files"),
                "archivos_" + System.currentTimeMillis() + ".zip"
        );

        ZipOutputStream zos = new ZipOutputStream(
                new BufferedOutputStream(new FileOutputStream(zipFile))
        );

        byte[] buffer = new byte[8192];

        for (int i = 0; i < files.size(); i++) {
            Uri uri = files.get(i);
            InputStream input = getContentResolver().openInputStream(uri);

            if (input != null) {
                String fileName = getFileName(uri);
                if (fileName == null) {
                    fileName = "archivo_" + i;
                }

                ZipEntry entry = new ZipEntry(fileName);
                zos.putNextEntry(entry);

                int len;
                while ((len = input.read(buffer)) > 0) {
                    zos.write(buffer, 0, len);
                }

                zos.closeEntry();
                input.close();
            }
        }

        zos.close();
        return zipFile;
    }

    private String getFileName(Uri uri) {
        String name = null;
        Cursor cursor = getContentResolver().query(uri, null, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
            if (nameIndex >= 0) {
                name = cursor.getString(nameIndex);
            }
            cursor.close();
        }
        return name;
    }
}
