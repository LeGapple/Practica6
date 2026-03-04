package mx.edu.itesca.practica6

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class detalle_pelicula : AppCompatActivity() {

    private var index = 0
    private var esSerie = false

    private lateinit var ivHeader: ImageView
    private lateinit var tvTitulo: TextView
    private lateinit var tvSinopsis: TextView
    private lateinit var seatLeft: TextView
    private lateinit var buyTickets: Button

    private val launcher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            val seat = result.data!!.getIntExtra("seat", -1)
            if (seat != -1) {
                val pelicula = obtenerPelicula()

                // Evitar duplicados
                val yaExiste = pelicula.seats.any { it.asiento == seat }
                if (!yaExiste) {
                    pelicula.seats.add(Cliente("Cliente", "N/A", seat))
                }

                actualizarUI()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_pelicula)

        ivHeader = findViewById(R.id.iv_pelicula_imagen)
        tvTitulo = findViewById(R.id.tv_nombre_pelicula)
        tvSinopsis = findViewById(R.id.tv_pelicula_desc)
        seatLeft = findViewById(R.id.seatLeft)
        buyTickets = findViewById(R.id.buyTickets)

        val b = intent.extras
        if (b != null) {
            index = b.getInt("index", 0)
            esSerie = b.getBoolean("esSerie", false)
        }

        actualizarUI()

        buyTickets.setOnClickListener {
            val pelicula = obtenerPelicula()

            val intento = Intent(this, SeatSelection::class.java)
            intento.putExtra("name", pelicula.titulo)
            intento.putExtra("takenSeats", pelicula.seats.map { it.asiento }.toIntArray())
            launcher.launch(intento)
        }
    }

    private fun obtenerPelicula(): Pelicula {
        return if (esSerie) Catalogo.seriesGlobal[index] else Catalogo.peliculasGlobal[index]
    }

    private fun actualizarUI() {
        val pelicula = obtenerPelicula()

        ivHeader.setImageResource(pelicula.header)
        tvTitulo.text = pelicula.titulo
        tvSinopsis.text = pelicula.sinopsis

        val disponibles = 20 - pelicula.seats.size
        seatLeft.text = "$disponibles seats available"

        buyTickets.isEnabled = disponibles > 0
    }
}