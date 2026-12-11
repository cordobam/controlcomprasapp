package com.example.controlcomprasapp.data.local.datasource

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import com.example.controlcomprasapp.data.local.db.DbHelper
import com.example.controlcomprasapp.domain.model.GastoFijo
import com.example.controlcomprasapp.domain.model.GastoMensual
import com.example.controlcomprasapp.domain.model.Ingreso
import java.time.LocalDate

class GastoDataSource(context: Context) {
    private val dbHelper = DbHelper(context)

    fun obtenerGastosFijos(): List<GastoFijo> {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM gastos_fijos ORDER BY nombre", null)
        val lista = mutableListOf<GastoFijo>()
        while (cursor.moveToNext()) {
            val diaIdx = cursor.getColumnIndexOrThrow("dia_vencimiento")
            lista.add(
                GastoFijo(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                    nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                    monto = cursor.getDouble(cursor.getColumnIndexOrThrow("monto")),
                    diaVencimiento = if (cursor.isNull(diaIdx)) null else cursor.getInt(diaIdx)
                )
            )
        }
        cursor.close()
        return lista
    }

    fun insertarGastoFijo(nombre: String, monto: Double, diaVencimiento: Int? = null) {
        val db = dbHelper.writableDatabase
        db.execSQL(
            "INSERT INTO gastos_fijos (nombre, monto, dia_vencimiento) VALUES (?, ?, ?)",
            arrayOf(nombre, monto, diaVencimiento)
        )
    }

    fun actualizarMontoGastoFijo(id: Long, monto: Double) {
        val db = dbHelper.writableDatabase
        db.execSQL(
            "UPDATE gastos_fijos SET monto = ? WHERE id = ?",
            arrayOf(monto, id)
        )
    }

    fun eliminarGastoFijo(id: Long) {
        val db = dbHelper.writableDatabase
        db.execSQL("DELETE FROM gastos_fijos WHERE id = ?", arrayOf(id))
        db.execSQL("DELETE FROM gastos_mensuales WHERE id_gasto_fijo = ?", arrayOf(id))
    }

    fun obtenerGastosDelMes(mes: Int, anio: Int): List<GastoMensual> {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM gastos_mensuales WHERE mes = ? AND anio = ? ORDER BY es_fijo DESC, nombre",
            arrayOf(mes.toString(), anio.toString())
        )
        val lista = mutableListOf<GastoMensual>()
        while (cursor.moveToNext()) {
            val idFijoIdx = cursor.getColumnIndexOrThrow("id_gasto_fijo")
            val fechaVencIdx = cursor.getColumnIndexOrThrow("fecha_vencimiento")
            val montoPagadoIdx = cursor.getColumnIndexOrThrow("monto_pagado")
            val monto = cursor.getDouble(cursor.getColumnIndexOrThrow("monto"))
            val montoPagado = cursor.getDouble(montoPagadoIdx)
            val pagadoCol = cursor.getInt(cursor.getColumnIndexOrThrow("pagado")) == 1
            lista.add(
                GastoMensual(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                    idGastoFijo = if (cursor.isNull(idFijoIdx)) null else cursor.getLong(idFijoIdx),
                    nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                    monto = monto,
                    mes = cursor.getInt(cursor.getColumnIndexOrThrow("mes")),
                    anio = cursor.getInt(cursor.getColumnIndexOrThrow("anio")),
                    esFijo = cursor.getInt(cursor.getColumnIndexOrThrow("es_fijo")) == 1,
                    pagado = pagadoCol || (monto > 0 && montoPagado >= monto),
                    fechaVencimiento = if (cursor.isNull(fechaVencIdx)) null else cursor.getString(fechaVencIdx),
                    montoPagado = montoPagado
                )
            )
        }
        cursor.close()
        return lista
    }

    fun insertarGastoMensual(
        idGastoFijo: Long?,
        nombre: String,
        monto: Double,
        mes: Int,
        anio: Int,
        esFijo: Boolean,
        pagado: Boolean,
        fechaVencimiento: String? = null,
        montoPagado: Double = 0.0
    ) {
        val db = dbHelper.writableDatabase
        val pagadoReal = pagado || (monto > 0 && montoPagado >= monto)
        val montoPagadoReal = if (pagado && montoPagado <= 0.0) monto else montoPagado
        db.execSQL(
            """INSERT INTO gastos_mensuales 
               (id_gasto_fijo, nombre, monto, mes, anio, es_fijo, pagado, fecha_vencimiento, monto_pagado) 
               VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""",
            arrayOf(idGastoFijo, nombre, monto, mes, anio, if (esFijo) 1 else 0, if (pagadoReal) 1 else 0, fechaVencimiento, montoPagadoReal)
        )
    }

    fun actualizarPagadoGasto(id: Long, pagado: Boolean) {
        val db = dbHelper.writableDatabase
        val cursor = db.rawQuery("SELECT monto FROM gastos_mensuales WHERE id = ?", arrayOf(id.toString()))
        val monto = if (cursor.moveToFirst()) cursor.getDouble(0) else 0.0
        cursor.close()
        val montoPagado = if (pagado) monto else 0.0
        db.execSQL(
            "UPDATE gastos_mensuales SET pagado = ?, monto_pagado = ? WHERE id = ?",
            arrayOf(if (pagado) 1 else 0, montoPagado, id)
        )
    }

    fun actualizarMontoGastoMensual(id: Long, monto: Double) {
        val db = dbHelper.writableDatabase
        val cursor = db.rawQuery("SELECT monto_pagado FROM gastos_mensuales WHERE id = ?", arrayOf(id.toString()))
        val montoPagado = if (cursor.moveToFirst()) cursor.getDouble(0) else 0.0
        cursor.close()
        val pagado = monto > 0 && montoPagado >= monto
        db.execSQL(
            "UPDATE gastos_mensuales SET monto = ?, pagado = ? WHERE id = ?",
            arrayOf(monto, if (pagado) 1 else 0, id)
        )
    }

    fun actualizarFechaVencimientoGasto(id: Long, fechaVencimiento: String?) {
        val db = dbHelper.writableDatabase
        db.execSQL(
            "UPDATE gastos_mensuales SET fecha_vencimiento = ? WHERE id = ?",
            arrayOf(fechaVencimiento, id)
        )
    }

    fun actualizarMontoPagadoGasto(id: Long, montoPagado: Double) {
        val db = dbHelper.writableDatabase
        val cursor = db.rawQuery("SELECT monto FROM gastos_mensuales WHERE id = ?", arrayOf(id.toString()))
        val monto = if (cursor.moveToFirst()) cursor.getDouble(0) else 0.0
        cursor.close()
        val pagado = monto > 0 && montoPagado >= monto
        db.execSQL(
            "UPDATE gastos_mensuales SET monto_pagado = ?, pagado = ? WHERE id = ?",
            arrayOf(montoPagado, if (pagado) 1 else 0, id)
        )
    }

    fun eliminarGastoMensual(id: Long) {
        val db = dbHelper.writableDatabase
        db.execSQL("DELETE FROM gastos_mensuales WHERE id = ?", arrayOf(id))
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun inicializarGastosFijosDelMes(mes: Int, anio: Int) {
        val db = dbHelper.writableDatabase
        val gastosFijos = obtenerGastosFijos()
        for (gf in gastosFijos) {
            val cursor = db.rawQuery(
                """SELECT id FROM gastos_mensuales 
                   WHERE id_gasto_fijo = ? AND mes = ? AND anio = ?""",
                arrayOf(gf.id.toString(), mes.toString(), anio.toString())
            )
            val existe = cursor.moveToFirst()
            cursor.close()
            if (!existe) {
                val fechaVencimiento = calcularFechaVencimiento(mes, anio, gf.diaVencimiento)
                db.execSQL(
                    """INSERT INTO gastos_mensuales 
                       (id_gasto_fijo, nombre, monto, mes, anio, es_fijo, pagado, fecha_vencimiento, monto_pagado) 
                       VALUES (?, ?, ?, ?, ?, 1, 0, ?, 0)""",
                    arrayOf(gf.id, gf.nombre, gf.monto, mes, anio, fechaVencimiento)
                )
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun copiarGastosFijosDelMesAnterior(mes: Int, anio: Int): Int {
        val db = dbHelper.writableDatabase
        val mesAnterior = LocalDate.of(anio, mes, 1).minusMonths(1)
        val mesAnt = mesAnterior.monthValue
        val anioAnt = mesAnterior.year
        val cursor = db.rawQuery(
            """SELECT * FROM gastos_mensuales 
               WHERE es_fijo = 1 AND mes = ? AND anio = ?""",
            arrayOf(mesAnt.toString(), anioAnt.toString())
        )
        var insertados = 0
        while (cursor.moveToNext()) {
            val idGastoFijo = cursor.getLong(cursor.getColumnIndexOrThrow("id_gasto_fijo"))
            val existeCursor = db.rawQuery(
                """SELECT id FROM gastos_mensuales 
                   WHERE id_gasto_fijo = ? AND mes = ? AND anio = ?""",
                arrayOf(idGastoFijo.toString(), mes.toString(), anio.toString())
            )
            val existe = existeCursor.moveToFirst()
            existeCursor.close()
            if (!existe) {
                val diaVenc = obtenerDiaVencimientoFijo(idGastoFijo)
                val fechaVencimiento = calcularFechaVencimiento(mes, anio, diaVenc)
                db.execSQL(
                    """INSERT INTO gastos_mensuales 
                       (id_gasto_fijo, nombre, monto, mes, anio, es_fijo, pagado, fecha_vencimiento, monto_pagado) 
                       VALUES (?, ?, ?, ?, ?, 1, 0, ?, 0)""",
                    arrayOf(
                        idGastoFijo,
                        cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                        cursor.getDouble(cursor.getColumnIndexOrThrow("monto")),
                        mes,
                        anio,
                        fechaVencimiento
                    )
                )
                insertados++
            }
        }
        cursor.close()
        return insertados
    }

    private fun obtenerDiaVencimientoFijo(idGastoFijo: Long): Int? {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT dia_vencimiento FROM gastos_fijos WHERE id = ?", arrayOf(idGastoFijo.toString()))
        val dia = if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getInt(0) else null
        cursor.close()
        return dia
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun calcularFechaVencimiento(mes: Int, anio: Int, diaVencimiento: Int?): String? {
        if (diaVencimiento == null) return null
        val primero = LocalDate.of(anio, mes, 1)
        val dia = diaVencimiento.coerceIn(1, primero.lengthOfMonth())
        return LocalDate.of(anio, mes, dia).toString()
    }

    fun obtenerIngresosDelMes(mes: Int, anio: Int): List<Ingreso> {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM ingresos WHERE mes = ? AND anio = ? ORDER BY nombre",
            arrayOf(mes.toString(), anio.toString())
        )
        val lista = mutableListOf<Ingreso>()
        while (cursor.moveToNext()) {
            lista.add(
                Ingreso(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                    nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                    monto = cursor.getDouble(cursor.getColumnIndexOrThrow("monto")),
                    mes = cursor.getInt(cursor.getColumnIndexOrThrow("mes")),
                    anio = cursor.getInt(cursor.getColumnIndexOrThrow("anio"))
                )
            )
        }
        cursor.close()
        return lista
    }

    fun insertarIngreso(nombre: String, monto: Double, mes: Int, anio: Int) {
        val db = dbHelper.writableDatabase
        db.execSQL(
            "INSERT INTO ingresos (nombre, monto, mes, anio) VALUES (?, ?, ?, ?)",
            arrayOf(nombre, monto, mes, anio)
        )
    }

    fun eliminarIngreso(id: Long) {
        val db = dbHelper.writableDatabase
        db.execSQL("DELETE FROM ingresos WHERE id = ?", arrayOf(id))
    }
}