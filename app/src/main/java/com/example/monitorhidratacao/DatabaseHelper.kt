package com.example.monitorhidratacao

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    "hidratacao.db",
    null,
    1
) {
    /*
    -------------------------------------------------------------------------
    Banco de dados local do app Monitor de Hidratação.
    A tabela registra cada consumo de água e permite calcular a soma acumulada
    por dia usando a função SUM do SQLite.
    -------------------------------------------------------------------------
    */

    override fun onCreate(db: SQLiteDatabase) {
        val sql = """
            CREATE TABLE registros_hidratacao (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                quantidade_ml INTEGER NOT NULL,
                data_registro TEXT NOT NULL,
                criado_em TEXT NOT NULL
            )
        """.trimIndent()

        db.execSQL(sql)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS registros_hidratacao")
        onCreate(db)
    }

    fun adicionarRegistro(quantidadeMl: Int, dataRegistro: String, criadoEm: String): Boolean {
        val db = writableDatabase

        val valores = ContentValues().apply {
            put("quantidade_ml", quantidadeMl)
            put("data_registro", dataRegistro)
            put("criado_em", criadoEm)
        }

        val resultado = db.insert("registros_hidratacao", null, valores)

        return resultado != -1L
    }

    fun buscarTotalDoDia(dataRegistro: String): Int {
        /*
        Soma acumulada do dia usando SUM.
        Esse é o principal requisito da atividade.
        */

        val db = readableDatabase

        val cursor = db.rawQuery(
            """
                SELECT SUM(quantidade_ml)
                FROM registros_hidratacao
                WHERE data_registro = ?
            """.trimIndent(),
            arrayOf(dataRegistro)
        )

        var total = 0

        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            total = cursor.getInt(0)
        }

        cursor.close()

        return total
    }

    fun buscarRegistrosDoDia(dataRegistro: String): List<String> {
        /*
        Busca os registros individuais do dia selecionado.
        Exemplo:
        14:30 - 200 ml
        16:10 - 500 ml
        */

        val lista = mutableListOf<String>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            """
                SELECT quantidade_ml, criado_em
                FROM registros_hidratacao
                WHERE data_registro = ?
                ORDER BY id DESC
            """.trimIndent(),
            arrayOf(dataRegistro)
        )

        while (cursor.moveToNext()) {
            val quantidade = cursor.getInt(0)
            val criadoEm = cursor.getString(1)

            val horario = if (criadoEm.length >= 16) {
                criadoEm.substring(11, 16)
            } else {
                criadoEm
            }

            lista.add("$horario - $quantidade ml")
        }

        cursor.close()

        return lista
    }

    fun buscarHistoricoPorDia(): List<String> {
        /*
        Agrupa os registros por dia e soma o total de cada dia usando SUM.
        */

        val lista = mutableListOf<String>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            """
                SELECT data_registro, SUM(quantidade_ml) AS total_dia
                FROM registros_hidratacao
                GROUP BY data_registro
                ORDER BY data_registro DESC
            """.trimIndent(),
            null
        )

        while (cursor.moveToNext()) {
            val data = cursor.getString(0)
            val total = cursor.getInt(1)

            lista.add("$data - $total ml")
        }

        cursor.close()

        return lista
    }

    fun excluirUltimoRegistroDoDia(dataRegistro: String): Boolean {
        /*
        Exclui apenas o último registro lançado no dia selecionado.
        Isso ajuda a corrigir erros de lançamento.
        */

        val db = writableDatabase

        val cursor = db.rawQuery(
            """
                SELECT id
                FROM registros_hidratacao
                WHERE data_registro = ?
                ORDER BY id DESC
                LIMIT 1
            """.trimIndent(),
            arrayOf(dataRegistro)
        )

        if (!cursor.moveToFirst()) {
            cursor.close()
            return false
        }

        val id = cursor.getInt(0)
        cursor.close()

        val linhasAfetadas = db.delete(
            "registros_hidratacao",
            "id = ?",
            arrayOf(id.toString())
        )

        return linhasAfetadas > 0
    }

    fun buscarTotalGeral(): Int {
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT SUM(quantidade_ml) FROM registros_hidratacao",
            null
        )

        var total = 0

        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            total = cursor.getInt(0)
        }

        cursor.close()

        return total
    }

    fun buscarQuantidadeDiasRegistrados(): Int {
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT COUNT(DISTINCT data_registro) FROM registros_hidratacao",
            null
        )

        var total = 0

        if (cursor.moveToFirst()) {
            total = cursor.getInt(0)
        }

        cursor.close()

        return total
    }

    fun buscarMediaPorDia(): Int {
        /*
        Calcula a média diária com base nos totais somados por dia.
        */

        val db = readableDatabase

        val cursor = db.rawQuery(
            """
                SELECT AVG(total_dia)
                FROM (
                    SELECT SUM(quantidade_ml) AS total_dia
                    FROM registros_hidratacao
                    GROUP BY data_registro
                )
            """.trimIndent(),
            null
        )

        var media = 0

        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            media = cursor.getDouble(0).toInt()
        }

        cursor.close()

        return media
    }
}