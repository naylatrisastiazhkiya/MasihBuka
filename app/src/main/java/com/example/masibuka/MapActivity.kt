
package com.example.masibuka

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker


class MapActivity : AppCompatActivity() {

    private lateinit var mapView: MapView

    companion object {
        // Radius maksimal lokasi yang ditampilkan: 50 km
        private const val MAX_DISTANCE_METERS = 50_000f

        // Koordinat default pusat Yogyakarta
        private const val DEFAULT_LAT = -7.7829
        private const val DEFAULT_LNG = 110.3671
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().userAgentValue =
            "MasihBuka/1.0 (Android)"

        setContentView(R.layout.activity_map)

        findViewById<TextView>(R.id.btnBackMap).setOnClickListener {
            finish()
        }

        mapView = findViewById(R.id.map)
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)

        // Mengambil koordinat pengguna
        val latitude = intent.getDoubleExtra("lat", DEFAULT_LAT)
        val longitude = intent.getDoubleExtra("lng", DEFAULT_LNG)

        // Memastikan koordinat pengguna valid
        val userLat = if (latitude.isFinite() && latitude in -90.0..90.0) {
            latitude
        } else {
            DEFAULT_LAT
        }

        val userLng = if (longitude.isFinite() && longitude in -180.0..180.0) {
            longitude
        } else {
            DEFAULT_LNG
        }

        val category = intent.getStringExtra("category")

        // Tampilan awal sebelum data Firebase selesai dimuat
        mapView.controller.setZoom(11.0)
        mapView.controller.setCenter(GeoPoint(userLat, userLng))

        // Menampilkan lokasi pengguna dengan ikon biru
        tambahMarker(
            latitude = userLat,
            longitude = userLng,
            nama = "Lokasi kamu",
            informasi = "Posisi pengguna",
            isUserLocation = true
        )

        // Mengambil data tempat dari Firebase
        PlaceRepository().getPlaces(
            userLat,
            userLng,
            category,

            onResult = { places ->

                // Memastikan koordinat tempat valid
                // dan berada maksimal 50 km dari pengguna
                val mapPlaces = places.filter { place ->

                    val validCoordinate =
                        place.latitude.isFinite() &&
                                place.longitude.isFinite() &&
                                place.latitude in -90.0..90.0 &&
                                place.longitude in -180.0..180.0 &&
                                !(place.latitude == 0.0 && place.longitude == 0.0)

                    val withinRadius =
                        place.distanceMeters.isFinite() &&
                                place.distanceMeters <= MAX_DISTANCE_METERS

                    validCoordinate && withinRadius
                }

                // Menambahkan marker untuk setiap tempat
                mapPlaces.forEach { place ->

                    val status = if (place.isVerified()) {
                        "Terverifikasi buka"
                    } else {
                        "Belum ada konfirmasi terbaru"
                    }

                    tambahMarker(
                        latitude = place.latitude,
                        longitude = place.longitude,
                        nama = place.name,
                        informasi = "${place.category} • $status"
                    )
                }

                // Mengumpulkan seluruh koordinat
                val allPoints = mutableListOf<GeoPoint>()

                // Memasukkan posisi pengguna
                allPoints.add(
                    GeoPoint(userLat, userLng)
                )

                // Memasukkan seluruh tempat yang lolos filter
                mapPlaces.forEach { place ->
                    allPoints.add(
                        GeoPoint(
                            place.latitude,
                            place.longitude
                        )
                    )
                }

                // Mengatur tampilan peta berdasarkan persebaran lokasi
                if (mapPlaces.isNotEmpty()) {

                    val north = allPoints.maxOf { it.latitude }
                    val south = allPoints.minOf { it.latitude }
                    val east = allPoints.maxOf { it.longitude }
                    val west = allPoints.minOf { it.longitude }

                    // Mencegah batas peta terlalu sempit
                    val minSpan = 0.005

                    val adjustedNorth =
                        if (north - south < minSpan) north + minSpan / 2
                        else north

                    val adjustedSouth =
                        if (north - south < minSpan) south - minSpan / 2
                        else south

                    val adjustedEast =
                        if (east - west < minSpan) east + minSpan / 2
                        else east

                    val adjustedWest =
                        if (east - west < minSpan) west - minSpan / 2
                        else west

                    val bounds = BoundingBox(
                        adjustedNorth,
                        adjustedEast,
                        adjustedSouth,
                        adjustedWest
                    )

                    // Zoom otomatis agar semua marker terlihat
                    mapView.post {
                        mapView.zoomToBoundingBox(
                            bounds,
                            false,
                            120
                        )
                    }

                } else {

                    // Jika tidak ada tempat, fokus pada lokasi pengguna
                    mapView.controller.setZoom(13.0)
                    mapView.controller.setCenter(
                        GeoPoint(userLat, userLng)
                    )
                }

                mapView.invalidate()
            },

            onError = { error ->
                Toast.makeText(
                    this,
                    "Gagal memuat tempat: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        )
    }

    // Fungsi untuk menambahkan marker
    private fun tambahMarker(
        latitude: Double,
        longitude: Double,
        nama: String,
        informasi: String,
        isUserLocation: Boolean = false
    ) {

        val marker = Marker(mapView)

        marker.position = GeoPoint(latitude, longitude)
        marker.title = nama
        marker.snippet = informasi

        // Ikon berbeda untuk pengguna dan tempat
        marker.icon = ContextCompat.getDrawable(
            this,
            if (isUserLocation) {
                R.drawable.ic_user_location
            } else {
                R.drawable.ic_place_pin
            }
        )

        // Mengatur posisi ikon pada koordinat
        marker.setAnchor(
            Marker.ANCHOR_CENTER,
            if (isUserLocation) {
                Marker.ANCHOR_CENTER
            } else {
                Marker.ANCHOR_BOTTOM
            }
        )

        mapView.overlays.add(marker)
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        mapView.onDetach()
    }
}
