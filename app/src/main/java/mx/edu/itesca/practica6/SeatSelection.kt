package mx.edu.itesca.practica6

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SeatSelection : AppCompatActivity() {

    private var selectedSeat = -1
    private val seatButtons = mutableMapOf<Int, RadioButton>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_seatselection)

        val title: TextView = findViewById(R.id.titleSeats)
        title.text = intent.getStringExtra("name") ?: "MOVIES"

        val taken = intent.getIntArrayExtra("takenSeats") ?: intArrayOf()

        val row1: RadioGroup = findViewById(R.id.row1)
        val row2: RadioGroup = findViewById(R.id.row2)
        val row3: RadioGroup = findViewById(R.id.row3)
        val row4: RadioGroup = findViewById(R.id.row4)
        val confirm: Button = findViewById(R.id.confirm)

        // Mapear botones por número
        mapSeats(row1)
        mapSeats(row2)
        mapSeats(row3)
        mapSeats(row4)

        // Marcar ocupados (disabled)
        for (s in taken) {
            seatButtons[s]?.apply {
                isEnabled = false
                isClickable = false
                background = getDrawable(R.drawable.radio_disabled)
            }
        }

        // Solo 1 selección total
        row1.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId != -1) {
                row2.clearCheck(); row3.clearCheck(); row4.clearCheck()
                selectedSeat = findSeatNumber(checkedId)
            }
        }
        row2.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId != -1) {
                row1.clearCheck(); row3.clearCheck(); row4.clearCheck()
                selectedSeat = findSeatNumber(checkedId)
            }
        }
        row3.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId != -1) {
                row1.clearCheck(); row2.clearCheck(); row4.clearCheck()
                selectedSeat = findSeatNumber(checkedId)
            }
        }
        row4.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId != -1) {
                row1.clearCheck(); row2.clearCheck(); row3.clearCheck()
                selectedSeat = findSeatNumber(checkedId)
            }
        }

        confirm.setOnClickListener {
            if (selectedSeat == -1) {
                Toast.makeText(this, "Selecciona un asiento", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val data = Intent()
            data.putExtra("seat", selectedSeat)
            setResult(Activity.RESULT_OK, data)

            Toast.makeText(this, "Enjoy the movie! :D", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun mapSeats(group: RadioGroup) {
        for (i in 0 until group.childCount) {
            val rb = group.getChildAt(i) as? RadioButton ?: continue
            val seatNumber = rb.text.toString().toIntOrNull() ?: continue
            seatButtons[seatNumber] = rb
        }
    }

    private fun findSeatNumber(checkedId: Int): Int {
        val rb = findViewById<RadioButton>(checkedId)
        return rb.text.toString().toIntOrNull() ?: -1
    }
}