package br.edu.utfpr.financas.entity

import com.google.firebase.Timestamp
import java.util.Date

data class Conta(
    val id: String,
    val tipo: Tipo,
    val data: Timestamp = Timestamp.now(),
    val descricao: String,
    val valor: Double?
)

enum class Tipo(val nome: String) {
    RECEITA("Receita"),
    DESPESA("Despesa");

    companion object {
        fun salveFirebase(nome: String?): Tipo {
            val nomeNormalizado = nome?.trim()
            return entries.firstOrNull {
                it.nome.equals(nomeNormalizado, ignoreCase = true)
            } ?: run {
                // Loga o valor inesperado em vez de mascarar silenciosamente
                android.util.Log.w("Tipo", "Valor de tipo desconhecido no Firestore: '$nome', usando DESPESA como fallback")
                DESPESA
            }
        }
        fun displayList(): List<String> = entries.map { it.nome }
    }
}