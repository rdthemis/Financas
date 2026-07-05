package br.edu.utfpr.financas.database

import android.content.Context
import br.edu.utfpr.financas.entity.Conta
import br.edu.utfpr.financas.entity.Tipo
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await
import java.util.Date


class DatabaseHandler(context: Context) {

    private val banco = Firebase.firestore

    companion object {
        private const val TABLE_NAME = "contas"
        private const val ID = "id"
        private const val TIPO = "tipo"
        private const val DATA = "data"
        private const val DESCRICAO = "descricao"
        private const val VALOR = "valor"
    }

    suspend fun incluir(conta: Conta) {

        val registro = hashMapOf(
            TIPO to conta.tipo.nome,
            DESCRICAO to conta.descricao,
            DATA to conta.data,
            VALOR to conta.valor
        )

        banco
            .collection( TABLE_NAME )
            .add( registro )
            .await()
    }

    suspend fun alterar(conta: Conta) {

        val registro = hashMapOf(
            TIPO to conta.tipo.nome,
            DESCRICAO to conta.descricao,
            DATA to conta.data,
            VALOR to conta.valor
        )

        banco
            .collection(TABLE_NAME)
            .document(conta.id)
            .set(registro)
            .await()
    }


    suspend fun excluir(id: String) {

        banco
            .collection( TABLE_NAME )
            .document(id)
            .delete()
            .await()

    }

    suspend fun pesquisarPorData(data: String): Conta? {

        val documento = banco
            .collection(TABLE_NAME)
            .document(data)
            .get()
            .await()

        if (documento.exists()) {
            val conta = Conta(
                id = documento.get(ID).toString(),
                tipo = Tipo.salveFirebase(documento.getString(TIPO)),
                descricao = documento.get(DESCRICAO).toString(),
                valor = documento.getDouble(VALOR) ?: 0.0,
                data = documento.getTimestamp(DATA) ?: Timestamp.now()
            )
            return conta
        } else {
            return null
        }

    }

    suspend fun pesquisarPorId(id: String): Conta? {
        val documento = banco
            .collection(TABLE_NAME)
            .document(id)
            .get()
            .await()

        if (!documento.exists()) return null

        return Conta(
            id = documento.id,
            tipo = Tipo.salveFirebase(documento.getString(TIPO)),
            data = documento.getTimestamp(DATA) ?: Timestamp.now(),
            descricao = documento.getString(DESCRICAO) ?: "",
            valor = documento.getDouble(VALOR) ?: 0.0
        )
    }

    suspend fun listarTodos(): MutableList<Conta> {
        val documento = banco
            .collection(TABLE_NAME)
            .get()
            .await()

        return documento.map { doc ->
            Conta(
                id = doc.id,
                tipo = Tipo.salveFirebase(doc.getString(TIPO)),
                data = doc.getTimestamp(DATA) ?: Timestamp.now(),
                descricao = doc.getString(DESCRICAO) ?: "",
                valor = doc.getDouble(VALOR) ?: 0.0
            )
        } as MutableList<Conta>
    }
}