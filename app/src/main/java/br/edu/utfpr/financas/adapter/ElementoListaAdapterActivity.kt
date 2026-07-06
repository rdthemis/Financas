package br.edu.utfpr.financas.adapter

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.ColorFilter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.getSystemService
import br.edu.utfpr.financas.LancamentoActivity
import br.edu.utfpr.financas.MainActivity
import br.edu.utfpr.financas.R
import br.edu.utfpr.financas.entity.Conta
import br.edu.utfpr.financas.entity.Tipo
import com.google.firebase.annotations.concurrent.Background

class ElementoListaAdapterActivity(val context: Context,
                                   val registros: MutableList<Conta>,
                                   val onClick: (Conta) -> Unit,
                                   val onLongClick: (Conta) -> Unit) :
    BaseAdapter() {
    override fun getCount(): Int {
        return registros.size
    }

    override fun getItem(pos: Int): Any? {
        val conta = Conta(
            registros[pos].id,
            registros[pos].tipo,
            registros[pos].data,
            registros[pos].descricao,
            registros[pos].valor
        )
        return conta
    }

    override fun getItemId(pos: Int): Long {
        return pos.toLong()
    }

    override fun getView(
        pos: Int,
        componenteOrigem: View?,
        rootComponent: ViewGroup?
    ): View? {

        val inflater = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        val viewAdapter = inflater.inflate(R.layout.activity_elemento_lista, null)

        val tvTipo: TextView = viewAdapter.findViewById(R.id.tvTipo)
        val tvValor: TextView = viewAdapter.findViewById(R.id.tvValor)
        val tvDescricao: TextView = viewAdapter.findViewById(R.id.tvDescricao)
        val tvData: TextView = viewAdapter.findViewById(R.id.tvData)

        tvTipo.text = registros[pos].tipo.nome
        tvValor.text = registros[pos].valor.toString()
        tvDescricao.text = registros[pos].descricao
        tvData.text = registros[pos].data.toDate().toString()

        if (registros[pos].tipo == Tipo.DESPESA) {
            viewAdapter.setBackgroundColor(ContextCompat.getColor(context, R.color.colorVermelho))
        } else {
            viewAdapter.setBackgroundColor(ContextCompat.getColor(context, R.color.colorVerde))
        }

        viewAdapter.setOnClickListener{
            onClick(registros[pos])
        }

        viewAdapter.setOnLongClickListener {
            onLongClick(registros[pos])
            true
        }

        return viewAdapter
    }
}