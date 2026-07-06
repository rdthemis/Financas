package br.edu.utfpr.financas
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import br.edu.utfpr.financas.database.DatabaseHandler
import br.edu.utfpr.financas.databinding.ActivityLancamentoBinding
import br.edu.utfpr.financas.entity.Conta
import br.edu.utfpr.financas.entity.Tipo
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.Timestamp
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class LancamentoActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_TX_ID = "extra_tx_id"
    }
    private lateinit var binding: ActivityLancamentoBinding
    private lateinit var tiposDisponiveis: List<Tipo>
    private var selecionarTipoLancamento: Tipo = Tipo.RECEITA
    private val displayFormatoData = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    private var selecionaData: Long = pegaDataAtual()
    private lateinit var banco: DatabaseHandler
    private var modoEdicao: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityLancamentoBinding.inflate(layoutInflater)
        setContentView(binding.main)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
        banco = DatabaseHandler(this)
        binding.toolbar.setNavigationOnClickListener { finish() }
        setTipoLancamento()
        binding.etData.setText(displayFormatoData.format(Date(selecionaData)))
        binding.etData.setOnClickListener { showDatePicker() }
        binding.tilData.setEndIconOnClickListener { showDatePicker() }

        modoEdicao = intent.getStringExtra(EXTRA_TX_ID)
        if(modoEdicao != null) {
            binding.toolbar.title = getString(R.string.titulo_edicao)
            editando(modoEdicao!!)
        }

        binding.btnSalvar.setOnClickListener {
            lifecycleScope.launch {
                salvar()
            }
        }
    }

    private fun editando(id: String) {
        binding.btnSalvar.isEnabled = false
        lifecycleScope.launch {
            try {
                val tx = banco.pesquisarPorId(id)
                if (tx == null) {
                    Snackbar.make(binding.root, R.string.error_not_found, Snackbar.LENGTH_LONG).show()
                    finish(); return@launch}
                // Preenche o formulário
                binding.etValor.setText(String.format(Locale("pt","BR"), "%.2f", tx.valor))
                binding.etDescricao.setText(tx.descricao)
                selecionaData = tx.data.toDate().time
                binding.etData.setText(displayFormatoData.format(tx.data.toDate().time))
                selecionarTipoLancamento = tx.tipo
                binding.acTipo.setText(tx.tipo.nome, false)
                binding.btnSalvar.text = getString(R.string.update)
                binding.btnSalvar.isEnabled = true
            } catch (e: Exception) {
                binding.btnSalvar.isEnabled = true
                Snackbar.make(
                    binding.root,
                    getString(R.string.error_loading, e.message ?: ""),
                    Snackbar.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun setTipoLancamento() {
        tiposDisponiveis = Tipo.entries.toList()
        val nomes = tiposDisponiveis.map { it.nome }
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, nomes)
        binding.acTipo.setAdapter(adapter)

        selecionarTipoLancamento = tiposDisponiveis.last()
        binding.acTipo.setText(selecionarTipoLancamento.nome, false)

        binding.acTipo.setOnItemClickListener { _, _, position, _ ->
            selecionarTipoLancamento = tiposDisponiveis[position]
        }
    }

    private suspend fun salvar() {
        val valorText = binding.etValor.text?.toString()
            ?.replace(",", ".")
            ?.trim()
            .orEmpty()

        val conta = Conta(
            id = modoEdicao ?: "",
            valor = valorText.toDoubleOrNull(),
            tipo = selecionarTipoLancamento,
            data = Timestamp(Date(pegaDataAtual())),
            descricao = binding.etDescricao.text.toString(),
        )

        if (modoEdicao == null) {
            banco.incluir(conta)
        } else {
            banco.alterar(conta)
        }
        finish()
    }

    private fun pegaDataAtual(): Long {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun showDatePicker() {
        val picker = MaterialDatePicker.Builder.datePicker()
            .setTitleText(getString(R.string.pick_date))
            .setSelection(selecionaData)
            .build()
        picker.addOnPositiveButtonClickListener { millis ->
            selecionaData = millis
            binding.etData.setText(displayFormatoData.format(Date(millis)))
        }
        picker.show(supportFragmentManager, "date_picker")
    }
}