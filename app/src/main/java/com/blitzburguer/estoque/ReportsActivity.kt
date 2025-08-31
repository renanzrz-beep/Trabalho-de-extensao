package com.blitzburguer.estoque

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import org.json.JSONArray

class ReportsActivity : AppCompatActivity() {

    private val itens = mutableListOf<ItemEstoque>()
    private val itensFiltrados get() = itens.filter { it.quantidade <= it.estoqueMinimo }

    private val createDocLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        if (uri != null) {
            gerarPdf(uri)
        } else {
            Toast.makeText(this, "Operação cancelada", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reports)

        carregarItens()

        val tvList: TextView = findViewById(R.id.tvList)
        if (itensFiltrados.isEmpty()) {
            tvList.text = getString(R.string.sem_itens)
        } else {
            tvList.text = itensFiltrados.joinToString("\n") {
                "• ${it.nome} — Qtd: ${it.quantidade} (min: ${it.estoqueMinimo})"
            }
        }

        findViewById<MaterialButton>(R.id.btnGerarPdf).setOnClickListener {
            val nome = "Lista_de_Compras_Blitz.pdf"
            createDocLauncher.launch(nome)
        }
    }

    private fun prefs() = getSharedPreferences("estoque_prefs", Context.MODE_PRIVATE)

    private fun carregarItens() {
        itens.clear()
        val txt = prefs().getString("itens", "[]")
        val arr = JSONArray(txt)
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            itens.add(
                ItemEstoque(
                    o.getString("nome"),
                    o.getInt("quantidade"),
                    o.getInt("estoqueMinimo")
                )
            )
        }
    }

    private fun gerarPdf(uri: Uri) {
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        var page = pdf.startPage(pageInfo)
        var canvas = page.canvas

        val titlePaint = Paint().apply {
            isAntiAlias = true
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val textPaint = Paint().apply { isAntiAlias = true; textSize = 12f }

        var y = 40f
        canvas.drawText("Lista de Compras - BlitzBurguerDelivery", 40f, y, titlePaint)
        y += 30f
        canvas.drawText("Itens com quantidade <= estoque mínimo", 40f, y, textPaint)
        y += 20f

        if (itensFiltrados.isEmpty()) {
            canvas.drawText("Nenhum item no limite de estoque.", 40f, y, textPaint)
        } else {
            for ((index, item) in itensFiltrados.withIndex()) {
                val line = "${index + 1}. ${item.nome} — Qtd: ${item.quantidade} (min: ${item.estoqueMinimo})"
                if (y > 800f) {
                    pdf.finishPage(page)
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, pdf.pages.size + 1).create())
                    canvas = page.canvas
                    y = 40f
                    canvas.drawText("Lista de Compras (cont.)", 40f, y, titlePaint)
                    y += 30f
                }
                canvas.drawText(line, 40f, y, textPaint)
                y += 20f
            }
        }

        pdf.finishPage(page)
        contentResolver.openOutputStream(uri)?.use { out -> pdf.writeTo(out) }
        pdf.close()
        Toast.makeText(this, "PDF salvo.", Toast.LENGTH_LONG).show()
    }
}
