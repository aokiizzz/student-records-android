package com.example.studentrecords.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Student::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun studentDao(): StudentDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        // Runs only once, when the database file is first created.
        private val sampleDataCallback = object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                db.execSQL("INSERT INTO students (name, course, yearLevel) VALUES ('Ana Reyes', 'BSIT', 1)")
                db.execSQL("INSERT INTO students (name, course, yearLevel) VALUES ('Ben Cruz', 'BSCS', 2)")
                db.execSQL("INSERT INTO students (name, course, yearLevel) VALUES ('Carla Santos', 'BSIT', 3)")
                db.execSQL("INSERT INTO students (name, course, yearLevel) VALUES ('Dan Lopez', 'BSIS', 4)")
                db.execSQL("INSERT INTO students (name, course, yearLevel) VALUES ('Ella Tan', 'BSCS', 5)")
            }
        }

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "student_records.db"
                )
                    .addCallback(sampleDataCallback)
                    .build().also { INSTANCE = it }
            }
    }
}