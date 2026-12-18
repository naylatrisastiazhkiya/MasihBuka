package com.example.masibuka

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

class MainActivity : AppCompatActivity() {

    private val repo = PlaceRepository()
    private lateinit var adapter: PlaceAdapter
    private lateinit var tvEmpty: TextView

    // Posisi default (pusat Yogyakarta), dipakai sebelum GPS tersedia
    private val defaultLat = -7.7829
    private val defaultLng = 110.3671
    private var userLat = defaultLat
    private var userLng = defaultLng

    private var allPlaces: List<Place> = emptyList()
    private var selectedCategory: String? = null
    private var searchQuery: String = ""

    private lateinit var chips: List<Pair<TextView, String?>>

    private val locationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
            if (granted) {
                fetchUserLocation()
            } else {
                Toast.makeText(this, "Izin lokasi ditolak, memakai lokasi default", Toast.LENGTH_LONG).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvEmpty = findViewById(R.id.tvEmpty)

        // List tempat
        adapter = PlaceAdapter(
            emptyList(),
            onConfirm = { place ->
                repo.confirmOpen(place.id) {
                    Toast.makeText(this, "Terima kasih, konfirmasi tersimpan", Toast.LENGTH_SHORT).show()
                    loadPlaces()
                }
            },
            onOpenDetail = { place ->
                val intent = Intent(this, PlaceDetailActivity::class.java).apply {
                    putExtra(PlaceDetailActivity.EXTRA_ID, place.id)
                    putExtra(PlaceDetailActivity.EXTRA_NAME, place.name)
                    putExtra(PlaceDetailActivity.EXTRA_CATEGORY, place.category)
                    putExtra(PlaceDetailActivity.EXTRA_ADDRESS, place.address)
                    putExtra(PlaceDetailActivity.EXTRA_DISTANCE, place.distanceMeters)
                    putExtra(PlaceDetailActivity.EXTRA_VERIFIED, place.isVerified())
                    putExtra(PlaceDetailActivity.EXTRA_CONFIRM_COUNT, place.confirmCount)
                    putExtra(
                        PlaceDetailActivity.EXTRA_LAST_CONFIRMED,
                        place.lastConfirmedAt?.toDate()?.time ?: 0L
                    )
                    putExtra(PlaceDetailActivity.EXTRA_LATITUDE, place.latitude)
                    putExtra(PlaceDetailActivity.EXTRA_LONGITUDE, place.longitude)
                    putExtra(PlaceDetailActivity.EXTRA_ORIGIN_LATITUDE, userLat)
                    putExtra(PlaceDetailActivity.EXTRA_ORIGIN_LONGITUDE, userLng)
                }
                startActivity(intent)
            }
        )
        val rv = findViewById<RecyclerView>(R.id.rvPlaces)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        // Chip kategori (teks kategori harus sama persis dengan di Firestore)
        chips = listOf(
            findViewById<TextView>(R.id.chipSemua) to null,
            findViewById<TextView>(R.id.chipApotek) to "Apotek",
            findViewById<TextView>(R.id.chipMakanan) to "Makanan",
            findViewById<TextView>(R.id.chipPomBensin) to "Pom Bensin",
            findViewById<TextView>(R.id.chipFotokopi) to "Fotokopi",
            findViewById<TextView>(R.id.chipBengkel) to "Bengkel"
        )
        chips.forEach { (view, category) ->
            view.setOnClickListener {
                selectedCategory = category
                updateChipStyle()
                applyFilter()
            }
        }

        // Pencarian
        findViewById<EditText>(R.id.etSearch).doAfterTextChanged {
            searchQuery = it?.toString()?.trim() ?: ""
            applyFilter()
        }

        // Buka peta
        findViewById<android.view.View>(R.id.mapPreview).setOnClickListener {
            val intent = Intent(this, MapActivity::class.java)
            intent.putExtra("lat", userLat)
            intent.putExtra("lng", userLng)
            intent.putExtra("category", selectedCategory)
            startActivity(intent)
        }

        findViewById<TextView>(R.id.btnGuide).apply {
            text = "Peta"
            setOnClickListener {
                startActivity(Intent(this@MainActivity, MapActivity::class.java).apply {
                    putExtra("lat", userLat)
                    putExtra("lng", userLng)
                    putExtra("category", selectedCategory)
                })
            }
        }

        updateChipStyle()
        loadPlaces()
        requestUserLocation()
    }

    private fun loadPlaces() {
        repo.getPlaces(userLat, userLng, null,
            onResult = {
                allPlaces = it
                applyFilter()
            },
            onError = {
                Toast.makeText(this, "Gagal memuat data: ${it.message}", Toast.LENGTH_LONG).show()
            }
        )
    }

    private fun requestUserLocation() {
        val hasPermission =
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            fetchUserLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun fetchUserLocation() {
        LocationServices.getFusedLocationProviderClient(this)
            .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, CancellationTokenSource().token)
            .addOnSuccessListener { loc ->
                if (loc == null) return@addOnSuccessListener
                // Aplikasi fokus di Yogyakarta: kalau di luar radius 50 km, tetap pakai default
                val d = FloatArray(1)
                Location.distanceBetween(loc.latitude, loc.longitude, defaultLat, defaultLng, d)
                if (d[0] > 50_000f) return@addOnSuccessListener
                userLat = loc.latitude
                userLng = loc.longitude
                findViewById<TextView>(R.id.tvLocation).text = "Lokasi kamu saat ini"
                loadPlaces()
            }
    }

    private fun applyFilter() {
        val filtered = allPlaces.filter { p ->
            val categoryOk = selectedCategory == null || p.category == selectedCategory
            val searchOk = searchQuery.isEmpty() ||
                    p.name.contains(searchQuery, ignoreCase = true) ||
                    p.category.contains(searchQuery, ignoreCase = true)
            categoryOk && searchOk
        }
        adapter.setData(filtered)
        tvEmpty.visibility = if (filtered.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
    }

    private fun updateChipStyle() {
        chips.forEach { (view, category) ->
            val selected = selectedCategory == category
            view.setBackgroundResource(
                if (selected) R.drawable.bg_chip_selected
                else R.drawable.bg_chip_unselected
            )
            view.setTextColor(
                getColor(if (selected) R.color.white else R.color.text_secondary)
            )
        }
    }
}