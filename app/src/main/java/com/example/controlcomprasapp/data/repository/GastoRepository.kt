package com.example.controlcomprasapp.data.repository

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.controlcomprasapp.data.local.datasource.GastoDataSource
import com.example.controlcomprasapp.domain.model.GastoFijo
import com.example.controlcomprasapp.domain.model.GastoMensual
import com.example.controlcomprasapp.domain.model.Ingreso

class GastoRepository(private val dataSource: GastoDataSource) {
    fun obtenerGastosFijos(): List<GastoFijo> = dataSource.obtenerGastosFijos()

    fun insertarGastoFijo(nombre: String, monto: Double, diaVencimiento: Int? = null) =
        dataSource.insertarGastoFijo(nombre, monto, diaVencimiento)

    fun actualizarMontoGastoFijo(id: Long, monto: Double) =
        dataSource.actualizarMontoGastoFijo(id, monto)

    fun eliminarGastoFijo(id: Long) = dataSource.eliminarGastoFijo(id)

    fun obtenerGastosDelMes(mes: Int, anio: Int): List<GastoMensual> =
        dataSource.obtenerGastosDelMes(mes, anio)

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
    ) = dataSource.insertarGastoMensual(idGastoFijo, nombre, monto, mes, anio, esFijo, pagado, fechaVencimiento, montoPagado)

    fun actualizarPagadoGasto(id: Long, pagado: Boolean) =
        dataSource.actualizarPagadoGasto(id, pagado)

    fun actualizarMontoGastoMensual(id: Long, monto: Double) =
        dataSource.actualizarMontoGastoMensual(id, monto)

    fun actualizarFechaVencimientoGasto(id: Long, fechaVencimiento: String?) =
        dataSource.actualizarFechaVencimientoGasto(id, fechaVencimiento)

    fun actualizarMontoPagadoGasto(id: Long, montoPagado: Double) =
        dataSource.actualizarMontoPagadoGasto(id, montoPagado)

    fun eliminarGastoMensual(id: Long) = dataSource.eliminarGastoMensual(id)

    fun inicializarGastosFijosDelMes(mes: Int, anio: Int) =
        dataSource.inicializarGastosFijosDelMes(mes, anio)

    @RequiresApi(Build.VERSION_CODES.O)
    fun copiarGastosFijosDelMesAnterior(mes: Int, anio: Int): Int =
        dataSource.copiarGastosFijosDelMesAnterior(mes, anio)

    fun obtenerIngresosDelMes(mes: Int, anio: Int): List<Ingreso> =
        dataSource.obtenerIngresosDelMes(mes, anio)

    fun insertarIngreso(nombre: String, monto: Double, mes: Int, anio: Int) =
        dataSource.insertarIngreso(nombre, monto, mes, anio)

    fun eliminarIngreso(id: Long) = dataSource.eliminarIngreso(id)
}