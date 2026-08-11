package com.example.myapp

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.myapp.databinding.ActivitySecondBinding
import java.util.Calendar

class SecondActivity : AppCompatActivity() {
    private lateinit var binding:ActivitySecondBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySecondBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.Home.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent) }

        binding.TextBirthDate.setOnClickListener {
            showDatePicker() } }
    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val datePickerDialog = DatePickerDialog(this, {_, selectedYear, selectedMonth, selectedDay ->
            val selectedDate = "$selectedYear/${selectedMonth+1}/$selectedDay"
            binding.TextBirthDate.setText(selectedDate)
            val age = calculateAge(selectedYear, selectedMonth, selectedDay)
            binding.TextShowsAge.text = "You are $age years old"}, year, month, day)
        datePickerDialog.datePicker.maxDate = System.currentTimeMillis()
        datePickerDialog.show() }
    private fun calculateAge(birthYear: Int, birthMonth: Int, birthDay: Int): Int {
        val today = Calendar.getInstance()
        var age = today.get(Calendar.YEAR) - birthYear
        val birthdayNotHappened = today.get(Calendar.MONTH) < birthMonth || (today.get(Calendar.MONTH) == birthMonth && today.get(
            Calendar.DAY_OF_MONTH) < birthDay)
        if (birthdayNotHappened) {
            age-- }
        return age }
}