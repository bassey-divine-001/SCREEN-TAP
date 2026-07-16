package com.example.jrjokkie

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import com.example.jrjokkie.databinding.ActivitySettingsBinding
import android.widget.SeekBar

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = getSharedPreferences("jrjokkie_prefs", MODE_PRIVATE)
        binding.seekCps.progress = prefs.getInt("rapid_fire_cps", 10)
        binding.seekSize.progress = prefs.getInt("overlay_size_dp", 64)

        binding.btnOverlayPermission.setOnClickListener {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            startActivity(intent)
        }

        binding.btnStartOverlay.setOnClickListener {
            startService(Intent(this, OverlayService::class.java))
        }

        binding.seekCps.setOnSeekBarChangeListener(SimpleSeekChange { value ->
            prefs.edit().putInt("rapid_fire_cps", value).apply()
        })

        binding.seekSize.setOnSeekBarChangeListener(SimpleSeekChange { value ->
            prefs.edit().putInt("overlay_size_dp", value).apply()
        })
    }
}

class SimpleSeekChange(private val onChanged: (Int) -> Unit) : SeekBar.OnSeekBarChangeListener {
    override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
        onChanged(progress)
    }

    override fun onStartTrackingTouch(seekBar: SeekBar?) {}
    override fun onStopTrackingTouch(seekBar: SeekBar?) {}
}
