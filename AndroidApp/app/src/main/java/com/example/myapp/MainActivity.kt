package com.example.myapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.myapp.databinding.ActivityMainBinding
import android.widget.Toast

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.LoginButton.setOnClickListener {
            val message: String = binding.TextEmail.text.toString()
            Toast.makeText(this, "You entered: $message", Toast.LENGTH_SHORT).show() }

        binding.RegisterButton.setOnClickListener {
            val email: String = binding.TextEmail.text.toString()
            val intent = Intent(this, SecondActivity::class.java)
            intent.putExtra("user_email", email)
            startActivity(intent) } }
}
