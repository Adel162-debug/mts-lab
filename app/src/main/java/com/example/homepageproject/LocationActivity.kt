package com.example.homepageproject

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.button.MaterialButton

class LocationActivity : AppCompatActivity(), OnMapReadyCallback {

    private val storeLatitude = -6.201733
    private val storeLongitude = 106.781592
    private val storeTitle = "KarFlex"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_location)

        val toolbarLocation = findViewById<Toolbar>(R.id.toolbarLocation)
        setSupportActionBar(toolbarLocation)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        toolbarLocation.setNavigationOnClickListener {
            finish()
        }

        val tvLatitudeValue = findViewById<TextView>(R.id.tvLatitudeValue)
        val tvLongitudeValue = findViewById<TextView>(R.id.tvLongitudeValue)
        val btnOpenGoogleMaps = findViewById<MaterialButton>(R.id.btnOpenGoogleMaps)

        tvLatitudeValue.text = storeLatitude.toString()
        tvLongitudeValue.text = storeLongitude.toString()

        runCatching {
            val mapFragment = supportFragmentManager
                .findFragmentById(R.id.mapFragment) as? SupportMapFragment
            mapFragment?.getMapAsync(this)
        }.onFailure {
            Toast.makeText(
                this,
                "Peta belum dapat dimuat, gunakan tombol Open in Google Maps.",
                Toast.LENGTH_SHORT
            ).show()
        }

        btnOpenGoogleMaps.setOnClickListener {
            openExternalGoogleMaps()
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        runCatching {
            val karflexLocation = LatLng(storeLatitude, storeLongitude)
            googleMap.addMarker(
                MarkerOptions()
                    .position(karflexLocation)
                    .title(storeTitle)
            )?.showInfoWindow()
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(karflexLocation, 16f))
        }
    }

    private fun openExternalGoogleMaps() {
        val geoUri = Uri.parse(
            "geo:$storeLatitude,$storeLongitude?q=$storeLatitude,$storeLongitude(${Uri.encode(storeTitle)})"
        )
        val mapIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
            setPackage("com.google.android.apps.maps")
        }

        if (mapIntent.resolveActivity(packageManager) != null) {
            startActivity(mapIntent)
        } else {
            val webUri = Uri.parse(
                "https://www.google.com/maps/search/?api=1&query=$storeLatitude,$storeLongitude"
            )
            runCatching {
                startActivity(Intent(Intent.ACTION_VIEW, webUri))
            }.onFailure {
                Toast.makeText(this, "No map application available.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}