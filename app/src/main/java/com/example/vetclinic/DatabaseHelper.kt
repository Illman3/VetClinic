
package com.example.vetclinic

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Pet(
    val id: Int,
    val name: String,
    val type: String,
    val breed: String,
    val age: String,
    val owner: String
)

data class Appointment(
    val id: Int,
    val owner: String,
    val pet: String,
    val phone: String,
    val service: String,
    val date: String
)

data class Visit(
    val id: Int,
    val pet: String,
    val description: String,
    val date: String
)

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "VetClinic.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {

        db.execSQL(
            """
            CREATE TABLE Pets (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                type TEXT NOT NULL,
                breed TEXT,
                age TEXT,
                owner TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE Appointments (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                owner TEXT NOT NULL,
                pet TEXT NOT NULL,
                phone TEXT NOT NULL,
                service TEXT NOT NULL,
                date TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE Visits (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                pet TEXT NOT NULL,
                description TEXT NOT NULL,
                date TEXT NOT NULL
            )
            """.trimIndent()
        )
    }

    // Обновление базы данных без удаления сохранённых данных
    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        // Здесь пока нет изменений структуры таблиц.
        // При добавлении новых версий будут использоваться миграции.
    }

    // Добавление питомца
    fun addPet(
        name: String,
        type: String,
        breed: String,
        age: String,
        owner: String
    ): Boolean {

        val values = ContentValues().apply {
            put("name", name)
            put("type", type)
            put("breed", breed)
            put("age", age)
            put("owner", owner)
        }

        return writableDatabase.insert(
            "Pets",
            null,
            values
        ) != -1L
    }

    // Получение списка питомцев
    fun getPets(): ArrayList<Pet> {

        val pets = ArrayList<Pet>()

        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM Pets ORDER BY id DESC",
            null
        )

        cursor.use {
            while (it.moveToNext()) {

                pets.add(
                    Pet(
                        it.getInt(0),
                        it.getString(1),
                        it.getString(2),
                        it.getString(3) ?: "",
                        it.getString(4) ?: "",
                        it.getString(5)
                    )
                )
            }
        }

        return pets
    }

    // Удаление питомца
    fun deletePet(id: Int): Boolean {

        return writableDatabase.delete(
            "Pets",
            "id = ?",
            arrayOf(id.toString())
        ) > 0
    }

    // Редактирование данных питомца
    fun updatePet(
        id: Int,
        name: String,
        type: String,
        breed: String,
        age: String,
        owner: String
    ): Boolean {

        val values = ContentValues().apply {
            put("name", name)
            put("type", type)
            put("breed", breed)
            put("age", age)
            put("owner", owner)
        }

        return writableDatabase.update(
            "Pets",
            values,
            "id = ?",
            arrayOf(id.toString())
        ) > 0
    }

    // Добавление записи на приём
    fun addAppointment(
        owner: String,
        pet: String,
        phone: String,
        service: String,
        date: String
    ): Boolean {

        val values = ContentValues().apply {
            put("owner", owner)
            put("pet", pet)
            put("phone", phone)
            put("service", service)
            put("date", date)
        }

        return writableDatabase.insert(
            "Appointments",
            null,
            values
        ) != -1L
    }

    // Получение всех записей на приём
    fun getAppointments(): ArrayList<Appointment> {

        val appointments = ArrayList<Appointment>()

        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM Appointments ORDER BY id DESC",
            null
        )

        cursor.use {
            while (it.moveToNext()) {

                appointments.add(
                    Appointment(
                        it.getInt(0),
                        it.getString(1),
                        it.getString(2),
                        it.getString(3),
                        it.getString(4),
                        it.getString(5)
                    )
                )
            }
        }

        return appointments
    }

    // Удаление записи на приём
    fun deleteAppointment(id: Int): Boolean {

        return writableDatabase.delete(
            "Appointments",
            "id = ?",
            arrayOf(id.toString())
        ) > 0
    }

    // Добавление посещения
    fun addVisit(
        pet: String,
        description: String,
        date: String
    ): Boolean {

        val values = ContentValues().apply {
            put("pet", pet)
            put("description", description)
            put("date", date)
        }

        return writableDatabase.insert(
            "Visits",
            null,
            values
        ) != -1L
    }

    // Получение истории посещений
    fun getVisits(): ArrayList<Visit> {

        val visits = ArrayList<Visit>()

        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM Visits ORDER BY id DESC",
            null
        )

        cursor.use {
            while (it.moveToNext()) {

                visits.add(
                    Visit(
                        it.getInt(0),
                        it.getString(1),
                        it.getString(2),
                        it.getString(3)
                    )
                )
            }
        }

        return visits
    }

    // Удаление посещения
    fun deleteVisit(id: Int): Boolean {

        return writableDatabase.delete(
            "Visits",
            "id = ?",
            arrayOf(id.toString())
        ) > 0
    }
}
