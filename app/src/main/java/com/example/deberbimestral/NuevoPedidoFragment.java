package com.example.deberbimestral;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner;
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NuevoPedidoFragment extends Fragment {

    private static final String TAG = "NuevoPedidoFragment";

    // UI Components
    private EditText etCliente, etTelefono, etDireccion, etDetalle;
    private RadioGroup rgTipoPago;
    private ImageView ivFotoPreview;
    private Button btnTomarFoto, btnGuardar, btnScanQr;

    // Location
    private FusedLocationProviderClient fusedLocationClient;
    private Location lastKnownLocation;

    // Camera
    private Uri photoURI;
    private String currentPhotoPath;

    // Activity Result Launchers
    private ActivityResultLauncher<String> requestLocationPermissionLauncher;
    private ActivityResultLauncher<String> requestCameraPermissionLauncher;
    private ActivityResultLauncher<Uri> takePictureLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        registerPermissionLaunchers();
        registerTakePictureLauncher();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_nuevo_pedido, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        bindViews(view);
        checkArguments();

        btnScanQr.setOnClickListener(v -> startQrScan());
        btnTomarFoto.setOnClickListener(v -> checkCameraPermissionAndTakePhoto());
        btnGuardar.setOnClickListener(v -> savePedido());

        checkLocationPermissionAndGetLocation();
    }

    private void bindViews(View view) {
        etCliente = view.findViewById(R.id.et_cliente);
        etTelefono = view.findViewById(R.id.et_telefono);
        etDireccion = view.findViewById(R.id.et_direccion);
        etDetalle = view.findViewById(R.id.et_detalle);
        rgTipoPago = view.findViewById(R.id.rg_tipo_pago);
        ivFotoPreview = view.findViewById(R.id.iv_foto_preview);
        btnTomarFoto = view.findViewById(R.id.btn_tomar_foto);
        btnGuardar = view.findViewById(R.id.btn_guardar);
        btnScanQr = view.findViewById(R.id.btn_scan_qr_fragment);
    }

    private void checkArguments() {
        Bundle args = getArguments();
        if (args != null) {
            etCliente.setText(args.getString("nombreCliente"));
            etTelefono.setText(args.getString("telefono"));
            etDireccion.setText(args.getString("direccion"));
        }
    }

    // --- Lógica de QR ---
    private void startQrScan() {
        GmsBarcodeScannerOptions options = new GmsBarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .build();

        GmsBarcodeScanner scanner = GmsBarcodeScanning.getClient(requireContext(), options);

        scanner.startScan()
                .addOnSuccessListener(barcode -> {
                    String rawValue = barcode.getRawValue();
                    Log.d(TAG, "QR Code detectado: " + rawValue);
                    processQrCode(rawValue);
                })
                .addOnCanceledListener(() -> Toast.makeText(getContext(), "Escaneo cancelado", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Error al escanear: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void processQrCode(String qrText) {
        QrCodeParser.QrData qrData = QrCodeParser.parseQrData(qrText);
        if (qrData != null) {
            etCliente.setText(qrData.nombreCliente);
            etTelefono.setText(qrData.telefono);
            etDireccion.setText(qrData.direccion);
            Toast.makeText(getContext(), "Datos del cliente cargados desde QR", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(getContext(), "Formato de QR no válido", Toast.LENGTH_LONG).show();
        }
    }

    // --- Lógica de Permisos y Resultados ---
    private void registerPermissionLaunchers() {
        requestLocationPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        getCurrentLocation();
                    } else {
                        Toast.makeText(getContext(), "Permiso de ubicación denegado.", Toast.LENGTH_SHORT).show();
                    }
                });

        requestCameraPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        dispatchTakePictureIntent();
                    } else {
                        Toast.makeText(getContext(), "Permiso de cámara denegado.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void registerTakePictureLauncher() {
        takePictureLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                success -> {
                    if (success) {
                        ivFotoPreview.setImageURI(photoURI);
                    } else {
                        Toast.makeText(getContext(), "No se tomó la foto.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // --- Lógica de Ubicación ---
    private void checkLocationPermissionAndGetLocation() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            getCurrentLocation();
        } else {
            requestLocationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    private void getCurrentLocation() {
        try {
            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(requireActivity(), location -> {
                        if (location != null) {
                            lastKnownLocation = location;
                        } else {
                            Toast.makeText(getContext(), "No se pudo obtener la ubicación.", Toast.LENGTH_SHORT).show();
                        }
                    });
        } catch (SecurityException e) {
            Log.e(TAG, "Error de seguridad al obtener la ubicación.", e);
        }
    }

    // --- Lógica de la Cámara ---
    private void checkCameraPermissionAndTakePhoto() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            dispatchTakePictureIntent();
        } else {
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void dispatchTakePictureIntent() {
        try {
            File photoFile = createImageFile();
            photoURI = FileProvider.getUriForFile(requireContext(), "com.example.deberbimestral.provider", photoFile);
            takePictureLauncher.launch(photoURI);
        } catch (IOException ex) {
            Toast.makeText(getContext(), "Error al preparar la cámara.", Toast.LENGTH_SHORT).show();
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".jpg", storageDir);
        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    // --- Lógica para Guardar el Pedido ---
    private void savePedido() {
        String nombreCliente = etCliente.getText().toString().trim();
        String telefono = etTelefono.getText().toString().trim();
        String direccion = etDireccion.getText().toString().trim();

        if (TextUtils.isEmpty(nombreCliente)) {
            etCliente.setError("El nombre es obligatorio");
            return;
        }
        if (TextUtils.isEmpty(telefono)) {
            etTelefono.setError("El teléfono es obligatorio");
            return;
        }
        if (TextUtils.isEmpty(direccion)) {
            etDireccion.setError("La dirección es obligatoria");
            return;
        }
        if (lastKnownLocation == null) {
            Toast.makeText(getContext(), "Ubicación no obtenida. Inténtalo de nuevo.", Toast.LENGTH_LONG).show();
            return;
        }

        String detalle = etDetalle.getText().toString().trim();
        int selectedId = rgTipoPago.getCheckedRadioButtonId();
        RadioButton selectedRadioButton = rgTipoPago.findViewById(selectedId);
        String tipoPago = selectedRadioButton.getText().toString();

        Pedido nuevoPedido = new Pedido(
                nombreCliente,
                telefono,
                direccion,
                detalle,
                tipoPago,
                currentPhotoPath,
                lastKnownLocation.getLatitude(),
                lastKnownLocation.getLongitude(),
                System.currentTimeMillis(),
                "Pendiente"
        );

        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(getContext());
                db.pedidoDao().insertarPedido(nuevoPedido);

                if(getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Pedido guardado localmente", Toast.LENGTH_LONG).show();
                        getParentFragmentManager().popBackStack();
                    });
                }
            } catch (Exception e) {
                Log.e(TAG, "Error al guardar el pedido en la base de datos", e);
            }
        });
    }
}
