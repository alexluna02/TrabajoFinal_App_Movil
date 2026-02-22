package com.example.deberbimestral;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.JointType;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.gms.maps.model.RoundCap;

import java.util.ArrayList;
import java.util.List;

public class MapRouteFragment extends Fragment implements OnMapReadyCallback {

    private static final String ARG_PEDIDO_LOCATION = "pedido_location";

    private MapView mapView;
    private GoogleMap googleMap;
    private LatLng pedidoLocation;

    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private Polyline routePolyline;
    private List<LatLng> routePoints = new ArrayList<>();

    public static MapRouteFragment newInstance(LatLng pedidoLocation) {
        MapRouteFragment fragment = new MapRouteFragment();
        Bundle args = new Bundle();
        args.putParcelable(ARG_PEDIDO_LOCATION, pedidoLocation);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            pedidoLocation = getArguments().getParcelable(ARG_PEDIDO_LOCATION);
        }
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_map_route, container, false);
        mapView = view.findViewById(R.id.map_route_view);
        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);
        return view;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;
        setupMap();
        startLocationUpdates();
    }

    private void setupMap() {
        if (googleMap == null || pedidoLocation == null) return;

        // Añadir marcador de destino
        googleMap.addMarker(new MarkerOptions().position(pedidoLocation).title("Destino del Pedido"));

        // Centrar cámara en el destino
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(pedidoLocation, 16f));

        // Estilo mejorado de la polilínea
        PolylineOptions polylineOptions = new PolylineOptions()
                .color(Color.parseColor("#4CAF50")) // Color verde de la app
                .width(25) // Línea más gruesa
                .startCap(new RoundCap()) // Extremos redondeados
                .endCap(new RoundCap())
                .jointType(JointType.ROUND); // Uniones suaves
        routePolyline = googleMap.addPolyline(polylineOptions);
    }

    private void startLocationUpdates() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(getContext(), "Permiso de ubicación no concedido.", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Habilitar la capa de "Mi Ubicación" (punto azul)
        googleMap.setMyLocationEnabled(true);
        googleMap.getUiSettings().setMyLocationButtonEnabled(true);

        // Petición de ubicación más frecuente para una ruta más suave
        LocationRequest locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000)
                .setWaitForAccurateLocation(false)
                .setMinUpdateIntervalMillis(1500)
                .build();

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                if (locationResult.getLastLocation() != null && googleMap != null) {
                    LatLng newPoint = new LatLng(locationResult.getLastLocation().getLatitude(), locationResult.getLastLocation().getLongitude());
                    
                    // Añadir el nuevo punto a la ruta y actualizar la línea
                    routePoints.add(newPoint);
                    routePolyline.setPoints(routePoints);

                    // Animar la cámara para seguir al usuario
                    googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(newPoint, 17f));
                }
            }
        };

        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
    }

    // --- Manejo del ciclo de vida del MapView ---
    @Override
    public void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    public void onStart() {
        super.onStart();
        mapView.onStart();
    }

    @Override
    public void onStop() {
        super.onStop();
        mapView.onStop();
    }

    @Override
    public void onPause() {
        super.onPause();
        mapView.onPause();
        if (fusedLocationClient != null && locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mapView.onDestroy();
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        mapView.onLowMemory();
    }
}
