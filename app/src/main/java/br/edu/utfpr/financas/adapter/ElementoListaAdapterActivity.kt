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
        return registros[pos].id.toLong()
    }

    override fun getView(
        pos: Int,
        componenteOrigem: View?,
        rootComponent: ViewGroup?
    ): View? {

        val inflater = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        val v = inflater.inflate(R.layout.activity_elemento_lista, null)

        val tvId: TextView = v.findViewById(R.id.tvId)
        val tvTipo: TextView = v.findViewById(R.id.tvTipo)
        val tvValor: TextView = v.findViewById(R.id.tvValor)
        val tvDescricao: TextView = v.findViewById(R.id.tvDescricao)
        val tvData: TextView = v.findViewById(R.id.tvData)
        val btEditarElementoLista: ImageButton = v.findViewById(R.id.btEditar)

        tvId.text = registros[pos].id
        tvTipo.text = registros[pos].tipo.nome
        tvValor.text = registros[pos].valor.toString()
        tvDescricao.text = registros[pos].descricao
        tvData.text = registros[pos].data.toString()

        if (registros[pos].tipo == Tipo.DESPESA) {
            v.setBackgroundColor(ContextCompat.getColor(context, R.color.colorVermelho))
        } else {
            v.setBackgroundColor(ContextCompat.getColor(context, R.color.colorVerde))
        }


        btEditarElementoLista.setOnClickListener {
            onClick(registros[pos])
            val intent = Intent( context, LancamentoActivity::class.java )
            intent.putExtra( "id", registros[pos].id )
            intent.putExtra( "tipo", registros[pos].tipo )
            intent.putExtra( "valor", registros[pos].valor )
            intent.putExtra( "descricao", registros[pos].descricao )
            intent.putExtra( "data", registros[pos].data )
            context.startActivity( intent )
        }

        btEditarElementoLista.setOnLongClickListener {
            onLongClick(registros[pos])
            true
        }

        return v
    }
}