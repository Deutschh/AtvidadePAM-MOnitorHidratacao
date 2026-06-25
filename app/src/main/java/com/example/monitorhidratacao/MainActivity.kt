package com.example.monitorhidratacao

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    /*
    -------------------------------------------------------------------------
    Monitor de Hidratação
    -------------------------------------------------------------------------
    O app registra consumos de água em ml e calcula a soma acumulada por dia
    usando SUM no SQLite.
    -------------------------------------------------------------------------
    */

    private lateinit var db: DatabaseHelper

    private lateinit var btnDiaAnterior: Button
    private lateinit var btnHoje: Button
    private lateinit var btnProximoDia: Button

    private lateinit var edtQuantidade: EditText
    private lateinit var btnRegistrar: Button
    private lateinit var btn200: Button
    private lateinit var btn300: Button
    private lateinit var btn500: Button
    private lateinit var btnExcluirUltimo: Button

    private lateinit var tvDataSelecionada: TextView
    private lateinit var tvTotalHoje: TextView
    private lateinit var tvMeta: TextView
    private lateinit var tvFaltam: TextView
    private lateinit var tvPorcentagem: TextView
    private lateinit var tvRegistrosDia: TextView
    private lateinit var tvResumoGeral: TextView
    private lateinit var tvHistoricoGeral: TextView
    private lateinit var progressoAgua: ProgressBar

    private val metaDiaria = 2000
    private var dataSelecionada = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        db = DatabaseHelper(this)
        dataSelecionada = obterDataAtual()

        inicializarComponentes()
        configurarCliques()
        atualizarTela()
    }

    private fun inicializarComponentes() {
        btnDiaAnterior = findViewById(R.id.btnDiaAnterior)
        btnHoje = findViewById(R.id.btnHoje)
        btnProximoDia = findViewById(R.id.btnProximoDia)

        edtQuantidade = findViewById(R.id.edtQuantidade)
        btnRegistrar = findViewById(R.id.btnRegistrar)
        btn200 = findViewById(R.id.btn200)
        btn300 = findViewById(R.id.btn300)
        btn500 = findViewById(R.id.btn500)
        btnExcluirUltimo = findViewById(R.id.btnExcluirUltimo)

        tvDataSelecionada = findViewById(R.id.tvDataSelecionada)
        tvTotalHoje = findViewById(R.id.tvTotalHoje)
        tvMeta = findViewById(R.id.tvMeta)
        tvFaltam = findViewById(R.id.tvFaltam)
        tvPorcentagem = findViewById(R.id.tvPorcentagem)
        tvRegistrosDia = findViewById(R.id.tvRegistrosDia)
        tvResumoGeral = findViewById(R.id.tvResumoGeral)
        tvHistoricoGeral = findViewById(R.id.tvHistoricoGeral)
        progressoAgua = findViewById(R.id.progressoAgua)
    }

    private fun configurarCliques() {
        btnDiaAnterior.setOnClickListener {
            alterarDia(-1)
        }

        btnHoje.setOnClickListener {
            dataSelecionada = obterDataAtual()
            atualizarTela()
        }

        btnProximoDia.setOnClickListener {
            alterarDia(1)
        }

        btnRegistrar.setOnClickListener {
            val textoQuantidade = edtQuantidade.text.toString()

            if (textoQuantidade.isBlank()) {
                Toast.makeText(this, "Digite uma quantidade em ml.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val quantidade = textoQuantidade.toIntOrNull()

            if (quantidade == null || quantidade <= 0) {
                Toast.makeText(this, "Digite uma quantidade válida.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            registrarAgua(quantidade)
            edtQuantidade.text.clear()
        }

        btn200.setOnClickListener {
            registrarAgua(200)
        }

        btn300.setOnClickListener {
            registrarAgua(300)
        }

        btn500.setOnClickListener {
            registrarAgua(500)
        }

        btnExcluirUltimo.setOnClickListener {
            excluirUltimoRegistro()
        }
    }

    private fun registrarAgua(quantidadeMl: Int) {
        /*
        Salva o consumo de água no dia selecionado.
        Isso permite registrar valores em datas diferentes.
        */

        val horarioAtual = obterDataHoraAtual()

        val sucesso = db.adicionarRegistro(
            quantidadeMl = quantidadeMl,
            dataRegistro = dataSelecionada,
            criadoEm = horarioAtual
        )

        if (sucesso) {
            Toast.makeText(this, "$quantidadeMl ml registrados!", Toast.LENGTH_SHORT).show()
            atualizarTela()
        } else {
            Toast.makeText(this, "Erro ao salvar registro.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun excluirUltimoRegistro() {
        val sucesso = db.excluirUltimoRegistroDoDia(dataSelecionada)

        if (sucesso) {
            Toast.makeText(this, "Último registro excluído.", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Nenhum registro para excluir neste dia.", Toast.LENGTH_SHORT).show()
        }

        atualizarTela()
    }

    private fun atualizarTela() {
        /*
        Atualiza todos os dados exibidos na tela:
        - Total do dia
        - Progresso
        - Histórico do dia
        - Histórico geral
        - Resumo geral
        */

        val totalDia = db.buscarTotalDoDia(dataSelecionada)
        val faltam = (metaDiaria - totalDia).coerceAtLeast(0)
        val porcentagem = ((totalDia.toDouble() / metaDiaria) * 100).toInt().coerceAtMost(100)

        tvDataSelecionada.text = "Dia selecionado: ${formatarDataVisual(dataSelecionada)}"
        tvTotalHoje.text = "Total do dia: $totalDia ml"
        tvMeta.text = "Meta diária: $metaDiaria ml"

        tvFaltam.text = if (totalDia >= metaDiaria) {
            "Meta diária atingida! 🎉"
        } else {
            "Faltam: $faltam ml"
        }

        progressoAgua.progress = totalDia.coerceAtMost(metaDiaria)
        tvPorcentagem.text = "$porcentagem% da meta"

        atualizarHistoricoDoDia()
        atualizarHistoricoGeral()
        atualizarResumoGeral()
    }

    private fun atualizarHistoricoDoDia() {
        val registros = db.buscarRegistrosDoDia(dataSelecionada)

        tvRegistrosDia.text = if (registros.isEmpty()) {
            "Nenhum registro neste dia."
        } else {
            registros.joinToString(separator = "\n")
        }
    }

    private fun atualizarHistoricoGeral() {
        val historico = db.buscarHistoricoPorDia()

        tvHistoricoGeral.text = if (historico.isEmpty()) {
            "Nenhum registro encontrado."
        } else {
            historico.joinToString(separator = "\n")
        }
    }

    private fun atualizarResumoGeral() {
        val totalGeral = db.buscarTotalGeral()
        val diasRegistrados = db.buscarQuantidadeDiasRegistrados()
        val mediaPorDia = db.buscarMediaPorDia()

        tvResumoGeral.text = """
            Total geral consumido: $totalGeral ml
            Dias com registros: $diasRegistrados
            Média por dia: $mediaPorDia ml
        """.trimIndent()
    }

    private fun alterarDia(quantidadeDias: Int) {
        /*
        Altera a data selecionada para o dia anterior ou próximo dia.
        */

        val formato = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val calendario = Calendar.getInstance()

        val data = formato.parse(dataSelecionada)

        if (data != null) {
            calendario.time = data
        }

        calendario.add(Calendar.DAY_OF_MONTH, quantidadeDias)

        dataSelecionada = formato.format(calendario.time)

        atualizarTela()
    }

    private fun obterDataAtual(): String {
        val formato = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return formato.format(Date())
    }

    private fun obterDataHoraAtual(): String {
        val formato = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return formato.format(Date())
    }

    private fun formatarDataVisual(dataInterna: String): String {
        /*
        Converte a data do formato do banco yyyy-MM-dd
        para o formato visual brasileiro dd/MM/yyyy.
        */

        val formatoInterno = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val formatoVisual = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

        val data = formatoInterno.parse(dataInterna)

        return if (data != null) {
            formatoVisual.format(data)
        } else {
            dataInterna
        }
    }
}