package com.example.myapplication41

import android.graphics.BitmapFactory
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private lateinit var editTextName: EditText
    private lateinit var buttonSearch: Button
    private lateinit var imageViewCharacter: ImageView
    private lateinit var textViewInfo: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        editTextName = findViewById(R.id.editTextName)
        buttonSearch = findViewById(R.id.buttonSearch)
        imageViewCharacter = findViewById(R.id.imageViewCharacter)
        textViewInfo = findViewById(R.id.textViewInfo)

        buttonSearch.setOnClickListener {
            val name = editTextName.text.toString().trim()
            if (name.isNotEmpty()) {
                searchCharacter(name)
            } else {
                Toast.makeText(this, "Введите имя", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun searchCharacter(name: String) {
        thread {
            try {
                val url = URL("https://rickandmortyapi.com/api/character/?name=$name")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"

                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val inputStream = connection.inputStream
                    val response = inputStream.bufferedReader().use { it.readText() }

                    val jsonResponse = JSONObject(response)
                    val results = jsonResponse.getJSONArray("results")

                    if (results.length() > 0) {
                        val character = results.getJSONObject(0)
                        runOnUiThread {
                            displayCharacterInfo(character)
                        }
                    } else {
                        runOnUiThread {
                            Toast.makeText(this@MainActivity, "Персонаж не найден", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    runOnUiThread {
                        Toast.makeText(this@MainActivity, "Ошибка: $responseCode", Toast.LENGTH_SHORT).show()
                    }
                }
                connection.disconnect()
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun displayCharacterInfo(character: JSONObject) {
        val name = character.getString("name")
        val status = character.getString("status")
        val species = character.getString("species")
        val type = character.getString("type")
        val gender = character.getString("gender")
        val origin = character.getJSONObject("origin").getString("name")
        val location = character.getJSONObject("location").getString("name")
        val imageUrl = character.getString("image")
        val created = character.getString("created")

        val info = """
            Имя: $name
            Статус: $status
            Вид: $species
            Тип: $type
            Пол: $gender
            Происхождение: $origin
            Локация: $location
            Создан: $created
        """.trimIndent()

        textViewInfo.text = info

        thread {
            try {
                val url = URL(imageUrl)
                val connection = url.openConnection() as HttpURLConnection
                connection.doInput = true
                connection.connect()
                val inputStream = connection.inputStream
                val bitmap = BitmapFactory.decodeStream(inputStream)
                runOnUiThread {
                    imageViewCharacter.setImageBitmap(bitmap)
                }
                connection.disconnect()
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "Ошибка загрузки изображения", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}