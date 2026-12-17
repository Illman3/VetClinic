
package com.example.vetclinic

import android.os.Bundle
import android.graphics.Color
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class PetsActivity : AppCompatActivity() {

    private lateinit var database: DatabaseHelper
    private lateinit var petsContainer: LinearLayout

    private var currentSearchQuery = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pets)

        database = DatabaseHelper(this)
        petsContainer = findViewById(R.id.petsContainer)

        val searchInput = findViewById<EditText>(R.id.inputSearchPet)

        searchInput.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                currentSearchQuery = s.toString()
                loadPets(currentSearchQuery)
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        findViewById<Button>(R.id.btnAddPet).setOnClickListener {
            showAddPetDialog()
        }

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }

        loadPets()
    }

    // Добавление питомца
    private fun showAddPetDialog() {

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(40, 10, 40, 10)

        val nameInput = EditText(this)
        nameInput.hint = "Имя питомца"
        layout.addView(nameInput)

        val typeInput = EditText(this)
        typeInput.hint = "Вид животного"
        layout.addView(typeInput)

        val breedInput = EditText(this)
        breedInput.hint = "Порода"
        layout.addView(breedInput)

        val ageInput = EditText(this)
        ageInput.hint = "Возраст"
        layout.addView(ageInput)

        val ownerInput = EditText(this)
        ownerInput.hint = "Имя владельца"
        layout.addView(ownerInput)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Новый питомец")
            .setView(layout)
            .setPositiveButton("Сохранить", null)
            .setNegativeButton("Отмена", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val name = nameInput.text.toString().trim()
                    val type = typeInput.text.toString().trim()
                    val breed = breedInput.text.toString().trim()
                    val age = ageInput.text.toString().trim()
                    val owner = ownerInput.text.toString().trim()

                    if (name.isEmpty() || type.isEmpty() || owner.isEmpty()) {
                        Toast.makeText(
                            this,
                            "Заполните имя, вид и владельца",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {

                        val saved = database.addPet(
                            name,
                            type,
                            breed,
                            age,
                            owner
                        )

                        if (saved) {
                            Toast.makeText(
                                this,
                                "Питомец добавлен",
                                Toast.LENGTH_SHORT
                            ).show()

                            loadPets(currentSearchQuery)
                            dialog.dismiss()
                        } else {
                            Toast.makeText(
                                this,
                                "Не удалось сохранить данные",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
        }

        dialog.show()
    }

    // Загрузка списка питомцев
    private fun loadPets(searchQuery: String = "") {

        petsContainer.removeAllViews()

        val pets = database.getPets().filter {
            it.name.contains(searchQuery, ignoreCase = true)
        }

        if (pets.isEmpty()) {

            val emptyText = TextView(this)
            emptyText.text = if (searchQuery.isEmpty()) {
                "Пока питомцев нет. Добавьте первого!"
            } else {
                "По вашему запросу питомцы не найдены."
            }

            emptyText.textSize = 16f
            emptyText.setTextColor(Color.GRAY)
            emptyText.setPadding(10, 20, 10, 20)

            petsContainer.addView(emptyText)
            return
        }

        for (pet in pets) {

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
                Имя: ${pet.name}
                Вид: ${pet.type}
                Порода: ${pet.breed}
                Возраст: ${pet.age}
                Владелец: ${pet.owner}
            """.trimIndent()

            info.textSize = 16f
            info.setTextColor(Color.rgb(35, 77, 104))

            card.addView(info)

            // Кнопка редактирования
            val editButton = Button(this)
            editButton.text = "Редактировать"

            editButton.setOnClickListener {
                showEditPetDialog(pet)
            }

            card.addView(editButton)

            // Кнопка удаления
            val deleteButton = Button(this)
            deleteButton.text = "Удалить"

            deleteButton.setOnClickListener {

                AlertDialog.Builder(this)
                    .setTitle("Удаление")
                    .setMessage("Удалить питомца ${pet.name}?")
                    .setPositiveButton("Удалить") { _, _ ->

                        val deleted = database.deletePet(pet.id)

                        if (deleted) {
                            Toast.makeText(
                                this,
                                "Питомец удалён",
                                Toast.LENGTH_SHORT
                            ).show()

                            loadPets(currentSearchQuery)
                        } else {
                            Toast.makeText(
                                this,
                                "Не удалось удалить питомца",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    .setNegativeButton("Отмена", null)
                    .show()
            }

            card.addView(deleteButton)

            petsContainer.addView(card, params)
        }
    }

    // Редактирование питомца
    private fun showEditPetDialog(pet: Pet) {

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(40, 10, 40, 10)

        val nameInput = EditText(this)
        nameInput.hint = "Имя питомца"
        nameInput.setText(pet.name)
        layout.addView(nameInput)

        val typeInput = EditText(this)
        typeInput.hint = "Вид животного"
        typeInput.setText(pet.type)
        layout.addView(typeInput)

        val breedInput = EditText(this)
        breedInput.hint = "Порода"
        breedInput.setText(pet.breed)
        layout.addView(breedInput)

        val ageInput = EditText(this)
        ageInput.hint = "Возраст"
        ageInput.setText(pet.age)
        layout.addView(ageInput)

        val ownerInput = EditText(this)
        ownerInput.hint = "Имя владельца"
        ownerInput.setText(pet.owner)
        layout.addView(ownerInput)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Редактирование питомца")
            .setView(layout)
            .setPositiveButton("Сохранить", null)
            .setNegativeButton("Отмена", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val name = nameInput.text.toString().trim()
                    val type = typeInput.text.toString().trim()
                    val breed = breedInput.text.toString().trim()
                    val age = ageInput.text.toString().trim()
                    val owner = ownerInput.text.toString().trim()

                    if (name.isEmpty() || type.isEmpty() || owner.isEmpty()) {
                        Toast.makeText(
                            this,
                            "Заполните имя, вид и владельца",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {

                        val saved = database.updatePet(
                            pet.id,
                            name,
                            type,
                            breed,
                            age,
                            owner
                        )

                        if (saved) {
                            Toast.makeText(
                                this,
                                "Данные обновлены",
                                Toast.LENGTH_SHORT
                            ).show()

                            loadPets(currentSearchQuery)
                            dialog.dismiss()
                        } else {
                            Toast.makeText(
                                this,
                                "Не удалось обновить данные",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
        }

        dialog.show()
    }

    override fun onResume() {
        super.onResume()

        if (::petsContainer.isInitialized && ::database.isInitialized) {
            loadPets(currentSearchQuery)
        }
    }
}
