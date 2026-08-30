package com.example.myapp

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapp.databinding.ActivitySecondBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import org.json.JSONObject
import java.util.Calendar
import org.json.JSONException

class SecondActivity : AppCompatActivity() {
    private lateinit var binding:ActivitySecondBinding
    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySecondBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.Home.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent) }

        binding.TextBirthDate.setOnClickListener {
            showDatePicker() }

        binding.Save.setOnClickListener {
            createUser()
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent) } }

    private fun createUser() {
        val userEmail = intent.extras?.getString("user_email") ?: ""
        val userFirstName = binding.TextFirstName.text.toString()
        val userLastName = binding.TextLastName.text.toString()
        val userBirthDate = binding.TextBirthDate.text.toString()
        val userAge = binding.TextShowsAge.text.toString().filter {it.isDigit()}
        lifecycleScope.launch {
            val result = sendUserToServer(userEmail, userFirstName, userLastName, userAge, userBirthDate)
            result.onSuccess { (_, message) ->
                Toast.makeText(this@SecondActivity, message, Toast.LENGTH_SHORT).show() }.onFailure{error
                -> Toast.makeText(this@SecondActivity, "${error.message}", Toast.LENGTH_SHORT).show() } }
    }
    private suspend fun sendUserToServer(email: String, fname: String, lname: String, age: String, birthdate: String): Result<Pair<Boolean, String>> {
        return withContext(Dispatchers.IO) {
            try {
                val json = JSONObject().apply {
                    put("email", email)
                    put("first_name", fname)
                    put("last_name", lname)
                    put("age", age)
                    put("birth_date", birthdate)
                    put("profile_image", "") }
            val body = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder().url("http://10.0.2.2:5000/users/create").post(body).build()
            client.newCall(request).execute().use { response ->
                val responseText = response.body?.string() ?: "{}"
                if (!response.isSuccessful) {
                    return@withContext Result.failure(IOException("Server error: ${response.code}")) }
                val jsonResponse = JSONObject(responseText)
                val success = jsonResponse.optBoolean("success", false)
                val message = jsonResponse.optString("message", "")
                Result.success(success to message) }
            } catch (e: JSONException) { Result.failure(IOException("Invalid response from server")) }
              catch(e: IOException) { Result.failure(e) } }
    }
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