package com.getapp.ui.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.getapp.databinding.ActivityLoginBinding
import com.getapp.ui.utils.SessionManager

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        // Si l'admin est déjà connecté, on le renvoie directement au dashboard.
        if (sessionManager.isAdminLoggedIn()) {
            startActivity(Intent(this, AdminDashboardActivity::class.java))
            finish()
            return
        }

        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text?.toString()?.trim().orEmpty()
            val password = binding.etPassword.text?.toString()?.trim().orEmpty()

            if (username == ADMIN_USERNAME && password == ADMIN_PASSWORD) {
                sessionManager.login(username)
                startActivity(Intent(this, AdminDashboardActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, getString(com.getapp.R.string.invalid_login), Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }

    companion object {
        private const val ADMIN_USERNAME = "admin"
        private const val ADMIN_PASSWORD = "1234"
    }
}

