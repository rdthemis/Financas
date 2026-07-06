package br.edu.utfpr.financas

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import br.edu.utfpr.financas.database.DatabaseHandler
import br.edu.utfpr.financas.databinding.ActivityMainBinding
import br.edu.utfpr.financas.entity.Conta
import br.edu.utfpr.financas.entity.Tipo
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private var registros = mutableListOf<Conta>()

    private lateinit var banco: DatabaseHandler

    private val saldo = 0.0
    private val formatarNumero: NumberFormat =
        NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)

        enableEdgeToEdge()
        setContentView(binding.main)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        banco = DatabaseHandler(this)

        binding.btExtrato.setOnClickListener {
            startActivity(Intent(this, ExtratoActivity::class.java))
        }
        binding.btAdicionar.setOnClickListener {
            startActivity(Intent(this, LancamentoActivity::class.java))
        }

    }

    private fun CorBackground(saldo: Double) {
        binding.tvSaldoAtual.text = formatarNumero.format(saldo)
        val bgColor = when {
            saldo > 0.0 -> R.color.colorVerde
            saldo < 0.0 -> R.color.colorVermelho
            else          -> R.color.colorPrimary
        }
        val color = ContextCompat.getColor(this, bgColor)
        binding.root.setBackgroundColor(color)
    }

    override fun onStart() {

        super.onStart()

        lifecycleScope.launch {

            registros = banco.listarTodos()

            if(!registros.isEmpty()) {
                val totalReceitas = registros
                    .filter { it.tipo == Tipo.RECEITA }
                    .sumOf { it.valor as Double }
                val totalDespesas = registros
                    .filter { it.tipo == Tipo.DESPESA }
                    .sumOf { it.valor as Double}

                CorBackground(totalReceitas - totalDespesas)
            }else{
                Toast.makeText(this@MainActivity, "Nenhum registro encontrado", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroy() {
        registros.clear()
        super.onDestroy()
    }
}