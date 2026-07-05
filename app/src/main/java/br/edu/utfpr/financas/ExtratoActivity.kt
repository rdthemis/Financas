package br.edu.utfpr.financas

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import br.edu.utfpr.financas.adapter.ElementoListaAdapterActivity
import br.edu.utfpr.financas.database.DatabaseHandler
import br.edu.utfpr.financas.databinding.ActivityExtratoBinding
import br.edu.utfpr.financas.entity.Conta
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class ExtratoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityExtratoBinding
    private lateinit var banco: DatabaseHandler

    private fun confirmaExclusao(tx: Conta) {
        AlertDialog.Builder(this)
            .setTitle(R.string.deletar)
            .setMessage(getString(R.string.delete_mensagem, tx.descricao))
            .setPositiveButton(R.string.deletar) { _, _ ->
                lifecycleScope.launch {
                    try {
                        banco.excluir(tx.id)
                        Snackbar.make(binding.root, R.string.msg_deletado, Snackbar.LENGTH_SHORT)
                            .show()
                        delay(1000.milliseconds)
                            finish()
                    } catch (e: Exception) {
                        showError(e.message ?: "")
                    }
                }
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    private fun showError(msg: String) {
        Snackbar.make(binding.root, getString(R.string.error_loading, msg), Snackbar.LENGTH_LONG)
            .show()
    }

    private fun abrirEdicao(tx: Conta) {
        startActivity(
            Intent(this, LancamentoActivity::class.java)
                .putExtra(LancamentoActivity.EXTRA_TX_ID, tx.id)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExtratoBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        banco = DatabaseHandler(this)

    }

    override fun onStart() {
        super.onStart()

        lifecycleScope.launch {

            val registros = banco.listarTodos()

            if(!registros.isEmpty()) {

                val adapter = ElementoListaAdapterActivity(
                    this@ExtratoActivity,
                    registros,
                    onClick = {tx -> abrirEdicao(tx)},
                    onLongClick = {tx -> confirmaExclusao(tx)}
                )

                binding.lvConta.adapter = adapter
            }else{
                Toast.makeText(this@ExtratoActivity, "Nenhum registro encontrado", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
    }

}