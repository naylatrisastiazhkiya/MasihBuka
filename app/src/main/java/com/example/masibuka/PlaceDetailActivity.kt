package com.example.masibuka

import android.content.Intent
import android.os.Bundle
import android.text.format.DateUtils
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class PlaceDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "place_id"
        const val EXTRA_NAME = "place_name"
        const val EXTRA_CATEGORY = "place_category"
        const val EXTRA_ADDRESS = "place_address"
        const val EXTRA_DISTANCE = "place_distance"
        const val EXTRA_VERIFIED = "place_verified"
        const val EXTRA_CONFIRM_COUNT = "place_confirm_count"
        const val EXTRA_LAST_CONFIRMED = "place_last_confirmed"
        const val EXTRA_LATITUDE = "place_latitude"
        const val EXTRA_LONGITUDE = "place_longitude"
        const val EXTRA_ORIGIN_LATITUDE = "origin_latitude"
        const val EXTRA_ORIGIN_LONGITUDE = "origin_longitude"
    }

    private val repository = PlaceRepository()
    private var placeId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_place_detail)

        placeId = intent.getStringExtra(EXTRA_ID).orEmpty()
        val name = intent.getStringExtra(EXTRA_NAME).orEmpty()
        val category = intent.getStringExtra(EXTRA_CATEGORY).orEmpty()
        val address = intent.getStringExtra(EXTRA_ADDRESS).orEmpty()
        val distance = intent.getFloatExtra(EXTRA_DISTANCE, 0f)
        val verified = intent.getBooleanExtra(EXTRA_VERIFIED, false)
        val count = intent.getLongExtra(EXTRA_CONFIRM_COUNT, 0L)
        val lastConfirmed = intent.getLongExtra(EXTRA_LAST_CONFIRMED, 0L)
        val latitude = intent.getDoubleExtra(EXTRA_LATITUDE, 0.0)
        val longitude = intent.getDoubleExtra(EXTRA_LONGITUDE, 0.0)
        val originLatitude = intent.getDoubleExtra(EXTRA_ORIGIN_LATITUDE, -7.7829)
        val originLongitude = intent.getDoubleExtra(EXTRA_ORIGIN_LONGITUDE, 110.3671)

        findViewById<TextView>(R.id.btnBackDetail).setOnClickListener { finish() }
        findViewById<TextView>(R.id.tvDetailName).text = name
        findViewById<TextView>(R.id.tvDetailCategory).text = category
        findViewById<TextView>(R.id.tvDetailAddress).text = address.ifBlank { "Alamat belum tersedia" }
        findViewById<TextView>(R.id.tvDetailDistance).text = if (distance < 1000f) {
            "%.0f meter dari lokasi pencarian".format(distance)
        } else {
            "%.1f km dari lokasi pencarian".format(distance / 1000f)
        }
        findViewById<TextView>(R.id.tvDetailCoordinates).text =
            "%.6f, %.6f".format(latitude, longitude)

        val status = findViewById<TextView>(R.id.tvDetailStatus)
        status.text = if (verified) "Terverifikasi buka" else "Belum ada konfirmasi terbaru"
        status.setTextColor(getColor(if (verified) R.color.status_open_text else R.color.status_pending_text))
        status.setBackgroundResource(if (verified) R.drawable.bg_chip_green else R.drawable.bg_chip_pink)

        findViewById<TextView>(R.id.tvDetailConfirmation).text = if (lastConfirmed > 0L) {
            "Konfirmasi terakhir " + DateUtils.getRelativeTimeSpanString(
                lastConfirmed, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS
            ) + " · $count kali konfirmasi"
        } else {
            "Belum ada riwayat konfirmasi dari pengguna"
        }

        findViewById<TextView>(R.id.btnConfirmDetail).setOnClickListener {
            if (placeId.isBlank()) {
                Toast.makeText(this, "Data tempat tidak ditemukan", Toast.LENGTH_SHORT).show()
            } else {
                repository.confirmOpen(placeId) {
                    Toast.makeText(this, "Terima kasih, konfirmasi tersimpan", Toast.LENGTH_SHORT).show()
                    status.text = "Terverifikasi buka"
                    status.setTextColor(getColor(R.color.status_open_text))
                    status.setBackgroundResource(R.drawable.bg_chip_green)
                    findViewById<TextView>(R.id.tvDetailConfirmation).text = "Baru saja dikonfirmasi · ${count + 1} kali konfirmasi"
                }
            }
        }

        findViewById<TextView>(R.id.btnOpenDirections).setOnClickListener {
            if (latitude == 0.0 || longitude == 0.0) {
                Toast.makeText(this, "Koordinat tempat belum tersedia", Toast.LENGTH_SHORT).show()
            } else {
                val navigationIntent = Intent(this, NavigationActivity::class.java).apply {
                    putExtra(NavigationActivity.EXTRA_NAME, name)
                    putExtra(NavigationActivity.EXTRA_ADDRESS, address)
                    putExtra(NavigationActivity.EXTRA_DISTANCE, distance)
                    putExtra(NavigationActivity.EXTRA_DESTINATION_LATITUDE, latitude)
                    putExtra(NavigationActivity.EXTRA_DESTINATION_LONGITUDE, longitude)
                    putExtra(NavigationActivity.EXTRA_ORIGIN_LATITUDE, originLatitude)
                    putExtra(NavigationActivity.EXTRA_ORIGIN_LONGITUDE, originLongitude)
                }
                startActivity(navigationIntent)
            }
        }
    }
}
