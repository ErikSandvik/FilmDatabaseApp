package com.example.filmdatabaseapp

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.content.ContentValues

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    companion object {
        const val DATABASE_NAME = "movies.db"
        const val DATABASE_VERSION = 1


        const val TABLE_NAME = "movies"
        const val COLUMN_ID = "_id"
        const val COLUMN_TITLE = "title"
        const val COLUMN_DIRECTOR = "director"
        const val COLUMN_ACTORS = "actors"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = "CREATE TABLE $TABLE_NAME (" +
                "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_TITLE TEXT, " +
                "$COLUMN_DIRECTOR TEXT, " +
                "$COLUMN_ACTORS TEXT)"
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun insertMovie(title: String, director: String, actors: String) {
        val db = this.writableDatabase

        val values = ContentValues().apply {
            put(COLUMN_TITLE, title)
            put(COLUMN_DIRECTOR, director)
            put(COLUMN_ACTORS, actors)
        }

        db.insert(TABLE_NAME, null, values)
        db.close()
    }

    fun getAllMovies(): List<Movie> {
        val movies = mutableListOf<Movie>()
        val db = this.readableDatabase
        val cursor = db.query(TABLE_NAME, arrayOf(COLUMN_TITLE, COLUMN_DIRECTOR, COLUMN_ACTORS), null, null, null, null, null)

        cursor.use {
            while (it.moveToNext()) {
                val title = it.getString(it.getColumnIndexOrThrow(COLUMN_TITLE))
                val director = it.getString(it.getColumnIndexOrThrow(COLUMN_DIRECTOR))
                val actors = it.getString(it.getColumnIndexOrThrow(COLUMN_ACTORS))

                movies.add(Movie(title, director, actors))
            }
        }
        db.close()
        return movies
    }



    fun getMoviesByDirector(director: String): List<Movie> {
        val movies = mutableListOf<Movie>()
        val db = this.readableDatabase
        val cursor = db.query(TABLE_NAME, arrayOf(COLUMN_TITLE, COLUMN_DIRECTOR, COLUMN_ACTORS),
            "$COLUMN_DIRECTOR=?", arrayOf(director), null, null, null)

        cursor.use {
            while (it.moveToNext()) {
                val title = it.getString(it.getColumnIndexOrThrow(COLUMN_TITLE))
                val actors = it.getString(it.getColumnIndexOrThrow(COLUMN_ACTORS))
                movies.add(Movie(title, director, actors))
            }
        }
        db.close()
        return movies
    }

    fun getActorsByMovie(title: String): Movie {
        val db = this.readableDatabase
        val cursor = db.query(TABLE_NAME, arrayOf(COLUMN_TITLE, COLUMN_DIRECTOR, COLUMN_ACTORS),
            "$COLUMN_TITLE=?", arrayOf(title), null, null, null)

        cursor.use {
            if (it.moveToFirst()) {
                val director = it.getString(it.getColumnIndexOrThrow(COLUMN_DIRECTOR))
                val actors = it.getString(it.getColumnIndexOrThrow(COLUMN_ACTORS))
                return Movie(title, director, actors)
            }
        }
        db.close()
        throw IllegalArgumentException("Movie not found")
    }


}
