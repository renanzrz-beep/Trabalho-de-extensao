package com.blitzburguer.estoque

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: EstoqueAdapter
    private val listaItens = mutableListOf<ItemEstoque>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = EstoqueAdapter(
            lista = listaItens,
            onEdit = { pos -> abrirDialogEditar(pos) },
            onDelete = { pos -> confirmarExclusao(pos) },
            onLongPress = { pos -> mostrarOpcoes(pos) },
            onBindStatusColor = { v: View, item ->
                val color = when {
                    item.quantidade <= item.estoqueMinimo -> 0xFFFFCDD2.toInt() // red
                    item.quantidade == item.estoqueMinimo + 1 -> 0xFFFFF9C4.toInt() // yellow
                    else -> 0xFFC8E6C9.toInt() // green
                }
                v.setBackgroundColor(color)
            }
        )
        recyclerView.adapter = adapter

        carregarItens()

        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener { abrirDialogAdicionar() }
        findViewById<View>(R.id.btnGoReports).setOnClickListener {
            startActivity(Intent(this, ReportsActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        adapter.notifyDataSetChanged()
    }

    // ---------- Persistência ----------
    private fun prefs() = getSharedPreferences("estoque_prefs", Context.MODE_PRIVATE)

    private fun salvarItens() {
        val arr = JSONArray()
        for (i in listaItens) {
            val obj = JSONObject()
            obj.put("nome", i.nome)
            obj.put("quantidade", i.quantidade)
            obj.put("estoqueMinimo", i.estoqueMinimo)
            arr.put(obj)
        }
        prefs().edit().putString("itens", arr.toString()).apply()
    }

    private fun carregarItens() {
        val txt = prefs().getString("itens", null)
        if (txt.isNullOrBlank()) {
            listaItens.addAll(
                listOf(
                    ItemEstoque("Pão Hambúrguer", 12, 5),
                    ItemEstoque("Queijo", 2, 3),
                    ItemEstoque("Ovo", 30, 10),
                    ItemEstoque("Carne", 3, 5),
                    ItemEstoque("Carne especial", 3, 5),
                    ItemEstoque("Alface", 2, 4)
                )
            )
            salvarItens()
        } else {
            val arr = JSONArray(txt)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                listaItens.add(
                    ItemEstoque(
                        o.getString("nome"),
                        o.getInt("quantidade"),
                        o.getInt("estoqueMinimo")
                    )
                )
            }
        }
        adapter.notifyDataSetChanged()
    }

    // ---------- UI: Add / Edit / Delete ----------
    private fun abrirDialogAdicionar() {
        val layout = criarLayoutDialog()

        AlertDialog.Builder(this)
            .setTitle("Adicionar Item")
            .setView(layout.view)
            .setPositiveButton("Adicionar") { _, _ ->
                val nome = layout.etNome.text.toString()
                val qtd = layout.etQtd.text.toString().toIntOrNull() ?: 0
                val minimo = layout.etMin.text.toString().toIntOrNull() ?: 0
                if (nome.isNotBlank()) {
                    listaItens.add(ItemEstoque(nome, qtd, minimo))
                    adapter.notifyItemInserted(listaItens.size - 1)
                    salvarItens()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun abrirDialogEditar(position: Int) {
        val item = listaItens[position]
        val layout = criarLayoutDialog(item.nome, item.quantidade, item.estoqueMinimo)

        AlertDialog.Builder(this)
            .setTitle("Editar Item")
            .setView(layout.view)
            .setPositiveButton("Salvar") { _, _ ->
                val novoNome = layout.etNome.text.toString()
                val novaQtd = layout.etQtd.text.toString().toIntOrNull() ?: 0
                val novoMin = layout.etMin.text.toString().toIntOrNull() ?: 0
                listaItens[position] = ItemEstoque(novoNome, novaQtd, novoMin)
                adapter.notifyItemChanged(position)
                salvarItens()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun confirmarExclusao(position: Int) {
        AlertDialog.Builder(this)
            .setTitle("Excluir")
            .setMessage("Tem certeza que deseja excluir \"${listaItens[position].nome}\"?")
            .setPositiveButton("Excluir") { _, _ ->
                listaItens.removeAt(position)
                adapter.notifyItemRemoved(position)
                salvarItens()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun mostrarOpcoes(position: Int) {
        val opcoes = arrayOf("Editar", "Excluir", "Cancelar")
        AlertDialog.Builder(this)
            .setTitle(listaItens[position].nome)
            .setItems(opcoes) { dialog, which ->
                when (which) {
                    0 -> abrirDialogEditar(position)
                    1 -> confirmarExclusao(position)
                    else -> dialog.dismiss()
                }
            }.show()
    }

    private data class DialogViews(
        val view: LinearLayout,
        val etNome: EditText,
        val etQtd: EditText,
        val etMin: EditText
    )

    private fun criarLayoutDialog(
        nome: String = "",
        quantidade: Int = 0,
        minimo: Int = 0
    ): DialogViews {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 40, 50, 10)
        }
        val etNome = EditText(this).apply { hint = "Nome do item"; setText(nome) }
        val etQtd = EditText(this).apply {
            hint = "Quantidade"; inputType = InputType.TYPE_CLASS_NUMBER; setText(quantidade.toString())
        }
        val etMin = EditText(this).apply {
            hint = "Estoque mínimo"; inputType = InputType.TYPE_CLASS_NUMBER; setText(minimo.toString())
        }
        layout.addView(etNome); layout.addView(etQtd); layout.addView(etMin)
        return DialogViews(layout, etNome, etQtd, etMin)
    }
}
