package com.example.filmdatabaseapp

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.preference.PreferenceManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.io.BufferedWriter
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var movieAdapter: MovieAdapter
    private lateinit var movieList: List<Movie>
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        dbHelper = DatabaseHelper(this)
        recyclerView = findViewById(R.id.recyclerViewMovies)
        recyclerView.layoutManager = LinearLayoutManager(this)

        movieList = dbHelper.getAllMovies()
        movieAdapter = MovieAdapter(movieList)
        recyclerView.adapter = movieAdapter

    }

    override fun onResume() {
        super.onResume()
        applyBackgroundColor()

        movieList = dbHelper.getAllMovies()
        Log.d("DatabaseCheck", "Accessed the database to keep it open.")
    }

    private fun applyBackgroundColor() {
        val sharedPreferences: SharedPreferences = PreferenceManager.getDefaultSharedPreferences(this)

        val color = sharedPreferences.getString("background_color", "#FFFFFF")

        val mainLayout = findViewById<RecyclerView>(R.id.recyclerViewMovies)
        mainLayout.setBackgroundColor(android.graphics.Color.parseColor(color))
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_view_all_movies -> {
                movieList = dbHelper.getAllMovies()
                movieAdapter = MovieAdapter(movieList)
                recyclerView.adapter = movieAdapter
                true
            }
            R.id.action_view_by_director -> {
                promptForDirectorName()
                true
            }
            R.id.action_view_actors -> {
                promptForMovieTitle()
                true
            }
            R.id.action_settings -> {
                val intent = Intent(this, SettingsActivity::class.java)
                startActivity(intent)
                true
            }
            R.id.action_save_to_file -> {
                saveDataToFile()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }


    private fun saveDataToFile() {
        val fileName = "movies_data.txt"
        val file = File(filesDir, fileName)

        try {
            val fileOutputStream = FileOutputStream(file)
            val writer = BufferedWriter(OutputStreamWriter(fileOutputStream))

            for (movie in movieList) {
                writer.write("Title: ${movie.title}, Director: ${movie.director}, Actors: ${movie.actors}\n")
            }

            writer.close()

            Toast.makeText(this, "Data saved to $fileName", Toast.LENGTH_SHORT).show()

            Log.d("FilePath", "File saved at: ${file.absolutePath}")

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Failed to save data", Toast.LENGTH_SHORT).show()
        }
    }

    private fun promptForDirectorName() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Enter Director Name")

        val input = EditText(this)
        input.hint = "Director's name"
        builder.setView(input)

        builder.setPositiveButton("OK") { _, _ ->
            val director = input.text.toString().trim()
            if (director.isNotEmpty()) {
                movieList = dbHelper.getMoviesByDirector(director)
                movieAdapter = MovieAdapter(movieList)
                recyclerView.adapter = movieAdapter
            } else {
                Toast.makeText(this, "Director name cannot be empty", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.cancel()
        }

        builder.show()
    }

    private fun promptForMovieTitle() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Enter Movie Title")

        val input = EditText(this)
        input.hint = "Movie title"
        builder.setView(input)

        builder.setPositiveButton("OK") { _, _ ->
            val title = input.text.toString().trim()
            if (title.isNotEmpty()) {
                try {
                    val movie = dbHelper.getActorsByMovie(title)
                    movieList = listOf(movie)
                    movieAdapter = MovieAdapter(movieList)
                    recyclerView.adapter = movieAdapter
                } catch (e: IllegalArgumentException) {
                    Toast.makeText(this, "Movie not found", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Movie title cannot be empty", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.cancel()
        }

        builder.show()
    }

}
