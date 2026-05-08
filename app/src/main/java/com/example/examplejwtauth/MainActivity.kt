package com.example.examplejwtauth

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.examplejwtauth.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        TokenManager.init(this)

        fetchProfile()

        binding.btnLogout.setOnClickListener {
            TokenManager.clearToken()
            Toast.makeText(this, "Вы вышли", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun fetchProfile() {
        val token = TokenManager.getToken()
        if (token == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getProfile(token)
                if (response.isSuccessful) {
                    binding.tvResult.text = response.body()?.message ?: "Нет данных"
                } else {
                    if (response.code() == 401) {
                        // Токен истёк или неверный
                        TokenManager.clearToken()
                        startActivity(Intent(this@MainActivity, LoginActivity::class.java))
                        finish()
                    } else {
                        binding.tvResult.text = "Ошибка сервера: ${response.code()}"
                    }
                }
            } catch (e: Exception) {
                binding.tvResult.text = "Ошибка сети: ${e.message}"
            }
        }
    }
}