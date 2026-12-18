package com.example.masibuka

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

/**
 * Halaman penghubung navigasi. Perhitungan dan petunjuk rute jalan ditangani
 * aplikasi peta eksternal (Google Maps), bukan dihitung sendiri oleh aplikasi.
 */
class NavigationActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_NAME = "nav_place_name"
        const val EXTRA_ADDRESS = "nav_place_address"
        const val EXTRA_DISTANCE = "nav_place_distance"
        const val EXTRA_DESTINATION_LATITUDE = "nav_destination_latitude"
        const val EXTRA_DESTINATION_LONGITUDE = "nav_destination_longitude"
        const val EXTRA_ORIGIN_LATITUDE = "nav_origin_latitude"
        const val EXTRA_ORIGIN_LONGITUDE = "nav_origin_longitude"
    }

    private var travelMode = "driving"
    private var originLat = -7.7829
    private var originLng = 110.3671
    private var destinationLat = 0.0
    private var destinationLng = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_navigation)

        val name = intent.getStringExtra(EXTRA_NAME).orEmpty()
        val address = intent.getStringExtra(EXTRA_ADDRESS).orEmpty()
        val distance = intent.getFloatExtra(EXTRA_DISTANCE, 0f)
        originLat = intent.getDoubleExtra(EXTRA_ORIGIN_LATITUDE, originLat)
        originLng = intent.getDoubleExtra(EXTRA_ORIGIN_LONGITUDE, originLng)
        destinationLat = intent.getDoubleExtra(EXTRA_DESTINATION_LATITUDE, 0.0)
        destinationLng = intent.getDoubleExtra(EXTRA_DESTINATION_LONGITUDE, 0.0)

        findViewById<TextView>(R.id.btnBackNavigation).setOnClickListener { finish() }
        findViewById<TextView>(R.id.tvNavigationDestination).text = name.ifBlank { "Tujuan perjalanan" }
        findViewById<TextView>(R.id.tvNavigationAddress).text = address.ifBlank { "Alamat belum tersedia" }
        findViewById<TextView>(R.id.tvNavigationDistance).text = when {
            distance < 1000f -> "${distance.toInt()} m dari titik awal"
            else -> String.format(Locale.getDefault(), "%.1f km dari titik awal", distance / 1000f)
        }
        findViewById<TextView>(R.id.tvNavigationCoordinates).text =
            String.format(Locale.US, "%.6f, %.6f", destinationLat, destinationLng)

        val drive = findViewById<TextView>(R.id.btnModeDriving)
        val walk = findViewById<TextView>(R.id.btnModeWalking)
        fun updateMode() {
            drive.setBackgroundResource(if (travelMode == "driving") R.drawable.bg_chip_selected else R.drawable.bg_chip_unselected)
            drive.setTextColor(getColor(if (travelMode == "driving") R.color.white else R.color.text_secondary))
            walk.setBackgroundResource(if (travelMode == "walking") R.drawable.bg_chip_selected else R.drawable.bg_chip_unselected)
            walk.setTextColor(getColor(if (travelMode == "walking") R.color.white else R.color.text_secondary))
        }
        drive.setOnClickListener { travelMode = "driving"; updateMode() }
        walk.setOnClickListener { travelMode = "walking"; updateMode() }
        updateMode()

        findViewById<TextView>(R.id.btnStartNavigation).setOnClickListener {
            if (destinationLat == 0.0 || destinationLng == 0.0) {
                Toast.makeText(this, "Koordinat tujuan belum tersedia", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val uri = Uri.parse(
                "https://www.google.com/maps/dir/?api=1" +
                    "&origin=$originLat,$originLng" +
                    "&destination=$destinationLat,$destinationLng" +
                    "&travelmode=$travelMode"
            )
            val mapIntent = Intent(Intent.ACTION_VIEW, uri)
            try {
                startActivity(mapIntent)
            } catch (_: Exception) {
                Toast.makeText(this, "Aplikasi peta tidak dapat dibuka", Toast.LENGTH_LONG).show()
            }
        }
    }
}
