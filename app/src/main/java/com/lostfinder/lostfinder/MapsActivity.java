package com.lostfinder;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.SearchView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.AutocompletePrediction;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest;
import com.google.android.libraries.places.api.net.PlacesClient;

import java.util.Arrays;

public class MapsActivity extends AppCompatActivity implements OnMapReadyCallback {

    // Google Map object to interact with the map
    private GoogleMap mMap;

    // Marker to place on the map
    private Marker marker;

    // Button to confirm the selected location
    private Button confirmButton;

    // Buttons to zoom in and out on the map
    private Button zoomInButton;
    private Button zoomOutButton;

    // Button to locate the user's current position
    private Button locateMeButton;

    // SearchView to search for locations on the map
    private SearchView searchView;

    // Client to access the user's fused location
    private FusedLocationProviderClient fusedLocationProviderClient;

    // Client to interact with Google Places API
    private PlacesClient placesClient;

    // Constant for location permission request code
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        // Initialize Places
        Places.initialize(getApplicationContext(), getString(R.string.my_api_key));
        placesClient = Places.createClient(this);

        // Initialize UI elements
        confirmButton = findViewById(R.id.confirm_button);
        zoomInButton = findViewById(R.id.zoom_in_button);
        zoomOutButton = findViewById(R.id.zoom_out_button);
        locateMeButton = findViewById(R.id.locate_me_button);
        searchView = findViewById(R.id.search_view);
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);

        // Set up the confirm button click listener
        confirmButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Get the marker's position and return it to the calling activity
                if (marker != null) {
                    LatLng position = marker.getPosition();
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("latitude", position.latitude);
                    resultIntent.putExtra("longitude", position.longitude);
                    setResult(Activity.RESULT_OK, resultIntent);
                    finish();
                }
            }
        });

        // Set up the zoom in button click listener
        zoomInButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mMap != null) {
                    mMap.animateCamera(CameraUpdateFactory.zoomIn());
                }
            }
        });

        // Set up the zoom out button click listener
        zoomOutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mMap != null) {
                    mMap.animateCamera(CameraUpdateFactory.zoomOut());
                }
            }
        });

        // Set up the locate me button click listener
        locateMeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ActivityCompat.checkSelfPermission(MapsActivity.this,
                        Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                        ActivityCompat.checkSelfPermission(MapsActivity.this,
                                Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat
                            .requestPermissions(MapsActivity.this,
                                    new String[] { Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION },
                                    LOCATION_PERMISSION_REQUEST_CODE);
                } else {
                    getLastKnownLocation();
                }
            }
        });

        // Set up the map fragment and get notified when the map is ready to be used
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        // Set up search view text listener
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                // Perform location search when user submits query
                searchLocation(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Handle text change if needed
                return false;
            }
        });

        // Request location permissions if not already granted
        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this,
                        Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[] { Manifest.permission.ACCESS_FINE_LOCATION },
                    LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            getLastKnownLocation();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
            @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        // Handle location permission request result
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getLastKnownLocation();
            } else {
                Toast.makeText(this, "Location permission is required to use this feature", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Get last known location of user
    private void getLastKnownLocation() {
        try {
            fusedLocationProviderClient.getLastLocation()
                    .addOnSuccessListener(this, location -> {
                        // Handle location result
                        if (location != null) {
                            LatLng currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                            if (marker != null) {
                                marker.setPosition(currentLatLng);
                            } else {
                                marker = mMap.addMarker(new MarkerOptions().position(currentLatLng).draggable(true));
                            }
                            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f));
                        } else {
                            Toast.makeText(this, "Location not found", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(
                            e -> Toast.makeText(this, "Failed to get location", Toast.LENGTH_SHORT).show());
        } catch (SecurityException e) {
            android.util.Log.e("MapsActivity", "SecurityException: Location permission missing", e);
            Toast.makeText(this, "Location permission is required to use this feature", Toast.LENGTH_SHORT).show();
        }
    }

    // Handle map ready event
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Add a marker at a default location (Sri Lanka) and move the camera
        LatLng defaultLocation = new LatLng(7.8731, 80.7718); // Coordinates for Sri Lanka
        marker = mMap.addMarker(new MarkerOptions().position(defaultLocation).draggable(true));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 7f)); // Zoom level adjusted

        // Set marker drag listener
        mMap.setOnMarkerDragListener(new GoogleMap.OnMarkerDragListener() {
            @Override
            public void onMarkerDragStart(Marker marker) {
                // Handle marker drag start
            }

            @Override
            public void onMarkerDrag(Marker marker) {
                // Handle marker being dragged
            }

            @Override
            public void onMarkerDragEnd(Marker marker) {
                // Handle marker drag end
            }
        });

        // Set map click listener
        mMap.setOnMapClickListener(new GoogleMap.OnMapClickListener() {
            @Override
            public void onMapClick(LatLng latLng) {
                // Handle map click to place marker
                if (marker != null) {
                    marker.setPosition(latLng);
                } else {
                    marker = mMap.addMarker(new MarkerOptions().position(latLng).draggable(true));
                }
            }
        });
    }

    // Search location
    private void searchLocation(String query) {
        FindAutocompletePredictionsRequest request = FindAutocompletePredictionsRequest.builder()
                .setQuery(query)
                .build();

        placesClient.findAutocompletePredictions(request).addOnSuccessListener(response -> {
            for (AutocompletePrediction prediction : response.getAutocompletePredictions()) {
                // Fetch the place details using place ID
                String placeId = prediction.getPlaceId();
                placesClient
                        .fetchPlace(com.google.android.libraries.places.api.net.FetchPlaceRequest
                                .builder(placeId, Arrays.asList(Place.Field.LAT_LNG)).build())
                        .addOnSuccessListener(fetchPlaceResponse -> {
                            // Handle place details result
                            Place place = fetchPlaceResponse.getPlace();
                            LatLng latLng = place.getLatLng();
                            if (latLng != null) {
                                if (marker != null) {
                                    marker.setPosition(latLng);
                                } else {
                                    marker = mMap.addMarker(new MarkerOptions().position(latLng).draggable(true));
                                }
                                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f));
                            }
                        })
                        .addOnFailureListener(exception -> {
                            // Handle failure to fetch place details
                            Toast.makeText(this, "Location not found: " + exception.getMessage(), Toast.LENGTH_SHORT)
                                    .show();
                        });
                break;
            }
        }).addOnFailureListener(exception -> {
            // Handle autocomplete prediction failure
            Toast.makeText(this, "Location not found: " + exception.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
}
