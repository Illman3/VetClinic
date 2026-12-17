
package com.example.vetclinic

import android.os.Bundle
import android.graphics.Color
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class VisitsActivity : AppCompatActivity() {

    private lateinit var database: DatabaseHelper
    private lateinit var visitsContainer: LinearLayout
    private lateinit var spinnerVisitPet: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_visits)

        database = DatabaseHelper(this)

        visitsContainer = findViewById(R.id.visitsContainer)
        spinnerVisitPet = findViewById(R.id.spinnerVisitPet)

        loadPetsIntoSpinner()

        findViewById<Button>(R.id.btnSaveVisit).setOnClickListener {
            saveVisit()
        }

        val dateInput = findViewById<EditText>(R.id.inputVisitDate)

        dateInput.setOnClickListener {
            val calendar = Calendar.getInstance()

            android.app.DatePickerDialog(
                this,
                { _, year, month, day ->
                    val selectedDate = String.format(
                        "%02d.%02d.%04d",
                        day,
                        month + 1,
                        year
                    )
                    dateInput.setText(selectedDate)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        findViewById<Button>(R.id.btnBackVisits).setOnClickListener {
            finish()
        }

        loadVisits()
    }

    private fun loadPetsIntoSpinner() {
        val pets = database.getPets()
        val petNames = pets.map { it.name }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            petNames
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerVisitPet.adapter = adapter
    }

    private fun saveVisit() {
        val pet = spinnerVisitPet.selectedItem?.toString().orEmpty()

        val description = findViewById<EditText>(
            R.id.inputVisitDescription
        ).text.toString().trim()

        val date = findViewById<EditText>(
            R.id.inputVisitDate
        ).text.toString().trim()

        if (pet.isEmpty() || description.isEmpty() || date.isEmpty()) {
            Toast.makeText(
                this,
                "Заполните все поля и добавьте питомца",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val saved = database.addVisit(pet, description, date)

        if (saved) {
            Toast.makeText(
                this,
                "Посещение сохранено",
                Toast.LENGTH_SHORT
            ).show()

            findViewById<EditText>(
                R.id.inputVisitDescription
            ).text.clear()

            findViewById<EditText>(
                R.id.inputVisitDate
            ).text.clear()

            spinnerVisitPet.setSelection(0)
            loadVisits()
        } else {
            Toast.makeText(
                this,
                "Не удалось сохранить посещение",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun loadVisits() {
        visitsContainer.removeAllViews()

        val visits = database.getVisits()

        if (visits.isEmpty()) {
            val emptyText = TextView(this)
            emptyText.text = "История посещений пока пуста"
            emptyText.textSize = 16f
            emptyText.setTextColor(Color.GRAY)
            emptyText.setPadding(10, 20, 10, 20)

            visitsContainer.addView(emptyText)
            return
        }

        for (visit in visits) {
            val card = LinearLayout(this)
            card.orientation = LinearLayout.VERTICAL
            card.setPadding(25, 20, 25, 20)
            card.setBackgroundColor(Color.WHITE)

            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )

            params.setMargins(0, 0, 0, 16)

            val info = TextView(this)
            info.text = """
                Питомец: ${visit.pet}
                Описание: ${visit.description}
                Дата: ${visit.date}
            """.trimIndent()

            info.textSize = 16f
            info.setTextColor(Color.rgb(35, 77, 104))

            card.addView(info)

            val deleteButton = Button(this)
            deleteButton.text = "Удалить посещение"

            deleteButton.setOnClickListener {
                AlertDialog.Builder(this)
                    .setTitle("Удаление посещения")
                    .setMessage("Удалить эту запись из истории?")
                    .setPositiveButton("Удалить") { _, _ ->
                        val deleted = database.deleteVisit(visit.id)

                        if (deleted) {
                            Toast.makeText(
                                this,
                                "Посещение удалено",
                                Toast.LENGTH_SHORT
                            ).show()
                            loadVisits()
                        } else {
                            Toast.makeText(
                                this,
                                "Не удалось удалить посещение",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    .setNegativeButton("Отмена", null)
                    .show()
            }

            card.addView(deleteButton)
            visitsContainer.addView(card, params)
        }
    }

    override fun onResume() {
        super.onResume()

        if (::visitsContainer.isInitialized && ::database.isInitialized) {
            loadPetsIntoSpinner()
            loadVisits()
        }
    }
}
