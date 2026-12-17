
package com.example.vetclinic

import android.os.Bundle
import android.graphics.Color
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class AppointmentsActivity : AppCompatActivity() {

    private lateinit var database: DatabaseHelper
    private lateinit var appointmentsContainer: LinearLayout
    private lateinit var spinnerService: Spinner
    private lateinit var spinnerPet: Spinner

    private val services = arrayOf(
        "Консультация ветеринара",
        "Вакцинация",
        "Осмотр",
        "Анализы",
        "Стоматология"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_appointments)

        database = DatabaseHelper(this)

        appointmentsContainer =
            findViewById(R.id.appointmentsContainer)

        spinnerService = findViewById(R.id.spinnerService)
        spinnerPet = findViewById(R.id.spinnerPet)

        val serviceAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            services
        )

        serviceAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerService.adapter = serviceAdapter

        loadPetsIntoSpinner()

        findViewById<Button>(R.id.btnSaveAppointment)
            .setOnClickListener {
                saveAppointment()
            }

        val dateInput = findViewById<EditText>(R.id.inputDate)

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

        findViewById<Button>(R.id.btnBackAppointments)
            .setOnClickListener {
                finish()
            }

        loadAppointments()
    }

    // Загрузка питомцев в список
    private fun loadPetsIntoSpinner() {

        val pets = database.getPets()
        val petNames = pets.map { it.name }

        val petAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            petNames
        )

        petAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerPet.adapter = petAdapter
    }

    // Сохранение записи
    private fun saveAppointment() {

        val owner = findViewById<EditText>(R.id.inputOwner)
            .text.toString().trim()

        val pet = spinnerPet.selectedItem?.toString().orEmpty()

        val phone = findViewById<EditText>(R.id.inputPhone)
            .text.toString().trim()

        val date = findViewById<EditText>(R.id.inputDate)
            .text.toString().trim()

        val service = spinnerService.selectedItem?.toString().orEmpty()

        if (owner.isEmpty() || pet.isEmpty() ||
            phone.isEmpty() || date.isEmpty()
        ) {
            Toast.makeText(
                this,
                "Заполните все поля и добавьте питомца",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val saved = database.addAppointment(
            owner,
            pet,
            phone,
            service,
            date
        )

        if (saved) {

            Toast.makeText(
                this,
                "Запись сохранена",
                Toast.LENGTH_SHORT
            ).show()

            findViewById<EditText>(R.id.inputOwner).text.clear()
            findViewById<EditText>(R.id.inputPhone).text.clear()
            findViewById<EditText>(R.id.inputDate).text.clear()

            spinnerPet.setSelection(0)
            spinnerService.setSelection(0)

            loadAppointments()

        } else {

            Toast.makeText(
                this,
                "Ошибка сохранения",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Отображение записей
    private fun loadAppointments() {

        appointmentsContainer.removeAllViews()

        val appointments = database.getAppointments()

        if (appointments.isEmpty()) {

            val emptyText = TextView(this)
            emptyText.text = "Пока записей нет"
            emptyText.textSize = 16f
            emptyText.setTextColor(Color.GRAY)
            emptyText.setPadding(10, 20, 10, 20)

            appointmentsContainer.addView(emptyText)
            return
        }

        for (appointment in appointments) {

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
                Владелец: ${appointment.owner}
                Питомец: ${appointment.pet}
                Телефон: ${appointment.phone}
                Услуга: ${appointment.service}
                Дата: ${appointment.date}
            """.trimIndent()

            info.textSize = 16f
            info.setTextColor(Color.rgb(35, 77, 104))

            card.addView(info)

            val deleteButton = Button(this)
            deleteButton.text = "Отменить запись"

            deleteButton.setOnClickListener {

                AlertDialog.Builder(this)
                    .setTitle("Отмена записи")
                    .setMessage("Удалить эту запись?")
                    .setPositiveButton("Удалить") { _, _ ->

                        val deleted =
                            database.deleteAppointment(appointment.id)

                        if (deleted) {
                            Toast.makeText(
                                this,
                                "Запись удалена",
                                Toast.LENGTH_SHORT
                            ).show()

                            loadAppointments()
                        } else {
                            Toast.makeText(
                                this,
                                "Не удалось удалить запись",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    .setNegativeButton("Назад", null)
                    .show()
            }

            card.addView(deleteButton)

            appointmentsContainer.addView(card, params)
        }
    }

    override fun onResume() {
        super.onResume()

        if (::appointmentsContainer.isInitialized &&
            ::database.isInitialized
        ) {
            loadPetsIntoSpinner()
            loadAppointments()
        }
    }
}
