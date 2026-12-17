
package com.example.vetclinic

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnVisits).setOnClickListener {
            startActivity(Intent(this, VisitsActivity::class.java))
        }

        findViewById<Button>(R.id.btnServices).setOnClickListener {
            showServicesDialog()
        }

        findViewById<Button>(R.id.btnDoctors).setOnClickListener {
            showDoctorsDialog()
        }

        findViewById<Button>(R.id.btnAppointment).setOnClickListener {
            startActivity(Intent(this, AppointmentsActivity::class.java))
        }

        findViewById<Button>(R.id.btnContacts).setOnClickListener {
            showInfo(
                "Контакты",
                "Ветеринарная клиника VetClinic\n\n" +
                        "Адрес: ул. Центральная, 15\n\n" +
                        "Телефон: +7 (900) 123-45-67\n\n" +
                        "График работы:\nПн - Сб: 09:00 - 20:00\nВс: 10:00 - 18:00"
            )
        }

        findViewById<Button>(R.id.btnPets).setOnClickListener {
            startActivity(Intent(this, PetsActivity::class.java))
        }
    }

    private fun showInfo(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Закрыть", null)
            .show()
    }

    private fun showServicesDialog() {
        val services = arrayOf(
            "Первичный осмотр - 1000 руб.",
            "Вакцинация - 1500 руб.",
            "Диагностика - 2000 руб.",
            "Лечение - от 1000 руб.",
            "Груминг - 1200 руб."
        )

        val descriptions = arrayOf(
            "Первичный осмотр питомца ветеринарным врачом. Оценка состояния здоровья и рекомендации по уходу.",
            "Профилактическая вакцинация домашних животных для защиты от инфекционных заболеваний.",
            "Обследование питомца для выявления возможных заболеваний и определения состояния здоровья.",
            "Подбор лечения с учётом диагноза и индивидуальных особенностей животного.",
            "Уход за шерстью и когтями питомца, купание и гигиенические процедуры."
        )

        AlertDialog.Builder(this)
            .setTitle("Услуги клиники")
            .setItems(services) { _, which ->
                showInfo(services[which], descriptions[which])
            }
            .setNegativeButton("Закрыть", null)
            .show()
    }

    private fun showDoctorsDialog() {
        val doctors = arrayOf(
            "Анна Иванова",
            "Сергей Петров",
            "Мария Смирнова",
            "Дмитрий Волков"
        )

        val descriptions = arrayOf(
            "Терапевт, стаж 8 лет.\n\nПроводит осмотр животных, диагностирует заболевания и назначает лечение.",
            "Хирург, стаж 10 лет.\n\nПроводит хирургические операции и наблюдает за восстановлением питомцев.",
            "Ветеринар-дерматолог, стаж 6 лет.\n\nСпециализируется на заболеваниях кожи, шерсти и аллергических реакциях.",
            "Ветеринар-стоматолог, стаж 7 лет.\n\nЗанимается лечением зубов и профилактикой заболеваний полости рта."
        )

        AlertDialog.Builder(this)
            .setTitle("Наши врачи")
            .setItems(doctors) { _, which ->
                showInfo(doctors[which], descriptions[which])
            }
            .setNegativeButton("Закрыть", null)
            .show()
    }
}
