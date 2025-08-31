package com.blitzburguer.estoque

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class EstoqueAdapter(
    private val lista: MutableList<ItemEstoque>,
    private val onEdit: (position: Int) -> Unit,
    private val onDelete: (position: Int) -> Unit,
    private val onLongPress: (position: Int) -> Unit,
    private val onBindStatusColor: (view: View, item: ItemEstoque) -> Unit
) : RecyclerView.Adapter<EstoqueAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvNome: TextView = v.findViewById(R.id.tvNome)
        val tvQuantidade: TextView = v.findViewById(R.id.tvQuantidade)
        val btnEdit: ImageButton = v.findViewById(R.id.btnEdit)
        val btnDelete: ImageButton = v.findViewById(R.id.btnDelete)
        val vStatus: View = v.findViewById(R.id.vStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_estoque, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = lista[position]
        holder.tvNome.text = item.nome
        holder.tvQuantidade.text = "Qtd: ${item.quantidade} (min: ${item.estoqueMinimo})"
        onBindStatusColor(holder.vStatus, item)

        holder.btnEdit.setOnClickListener { onEdit(holder.bindingAdapterPosition) }
        holder.btnDelete.setOnClickListener { onDelete(holder.bindingAdapterPosition) }
        holder.itemView.setOnLongClickListener {
            onLongPress(holder.bindingAdapterPosition); true
        }
    }

    override fun getItemCount(): Int = lista.size
}
