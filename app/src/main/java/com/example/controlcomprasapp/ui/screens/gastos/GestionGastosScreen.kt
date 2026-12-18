package com.example.controlcomprasapp.ui.screens.gastos

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.controlcomprasapp.domain.model.GastoMensual
import com.example.controlcomprasapp.domain.model.Ingreso
import com.example.controlcomprasapp.viewmodel.GastoViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.time.format.TextStyle as MonthTextStyle

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun GestionGastosScreen(viewModel: GastoViewModel) {
    val backgroundDark = Color(0xFF111318)
    val surfaceDark = Color(0xFF1A1D24)
    val borderDark = Color(0xFF2A2D35)
    val accentBlue = Color(0xFF4A9EFF)
    val accentGreen = Color(0xFF3DBA6E)
    val accentRed = Color(0xFFEF4444)
    val textGray = Color(0xFF888888)
    val textLight = Color(0xFFF0F0F0)

    LaunchedEffect(Unit) {
        viewModel.cargarMes(
            LocalDate.now().monthValue,
            LocalDate.now().year
        )
    }

    var expandedMes by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }
    val esMesPasado = LocalDate.of(
        viewModel.anioSeleccionado, viewModel.mesSeleccionado, 1
    ).isBefore(LocalDate.now().withDayOfMonth(1))
    val tabs = listOf(
        "Fijos (${viewModel.gastosDelMes.count { it.esFijo }})",
        "Excepcionales",
        "Ingresos"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundDark)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Gestion de gastos",
                color = textLight,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Box {
                val mesLabel = LocalDate.of(
                    viewModel.anioSeleccionado,
                    viewModel.mesSeleccionado, 1
                ).month.getDisplayName(MonthTextStyle.FULL, Locale("es", "ES"))
                    .replaceFirstChar { it.uppercase() }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(surfaceDark)
                        .border(0.5.dp, borderDark, RoundedCornerShape(8.dp))
                        .clickable { expandedMes = true }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        "$mesLabel ${viewModel.anioSeleccionado}",
                        color = textGray,
                        fontSize = 13.sp
                    )
                }

                DropdownMenu(
                    expanded = expandedMes,
                    onDismissRequest = { expandedMes = false }
                ) {
                    val current = LocalDate.now()
                    for (i in 0 until 5) {
                        val date = current.minusMonths(i.toLong())
                        val label = date.month.getDisplayName(MonthTextStyle.FULL, Locale("es", "ES"))
                            .replaceFirstChar { it.uppercase() } + " ${date.year}"
                        DropdownMenuItem(
                            text = { Text(label) },
                            onClick = {
                                viewModel.cargarMes(date.monthValue, date.year)
                                expandedMes = false
                            }
                        )
                    }
                }
            }
        }

        val totalGastos = viewModel.gastosDelMes.sumOf { it.monto }
        val totalIngresos = viewModel.ingresosDelMes.sumOf { it.monto }
        val saldo = viewModel.saldo

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(surfaceDark)
                .border(1.dp, borderDark, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Ingresos", color = textGray, fontSize = 12.sp)
                    Text("$${String.format("%.2f", totalIngresos)}", color = accentGreen, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Gastos", color = textGray, fontSize = 12.sp)
                    Text("$${String.format("%.2f", totalGastos)}", color = accentRed, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
                HorizontalDivider(color = borderDark)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Te va quedando", color = textLight, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "$${String.format("%.2f", saldo)}",
                        color = if (saldo >= 0) accentGreen else accentRed,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(surfaceDark)
                .border(0.5.dp, borderDark, RoundedCornerShape(12.dp))
                .padding(4.dp)
        ) {
            tabs.forEachIndexed { index, label ->
                val isActive = selectedTab == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isActive) Color(0xFF1C2A3A) else Color.Transparent)
                        .clickable { selectedTab = index }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        label,
                        color = if (isActive) accentBlue else Color(0xFF666666),
                        fontSize = 11.sp,
                        fontWeight = if (isActive) FontWeight.Medium else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> TabGastosFijos(
                    gastos = viewModel.gastosDelMes.filter { it.esFijo },
                    esMesPasado = esMesPasado,
                    onTogglePagado = { viewModel.togglePagado(it) },
                    onActualizarMonto = { id, monto -> viewModel.actualizarMontoGastoMensual(id, monto) },
                    onActualizarMontoPagado = { id, monto -> viewModel.actualizarMontoPagadoGasto(id, monto) },
                    onActualizarVencimiento = { id, fecha -> viewModel.actualizarFechaVencimientoGasto(id, fecha) },
                    onEliminar = { viewModel.eliminarGasto(it) },
                    onAgregar = { nombre, monto, dia -> viewModel.agregarGastoFijo(nombre, monto, dia) },
                    onCopiarDelMesAnterior = { viewModel.copiarGastosFijosDelMesAnterior() },
                    surfaceDark = surfaceDark,
                    borderDark = borderDark,
                    accentBlue = accentBlue,
                    accentGreen = accentGreen
                )
                1 -> TabGastosExcepcionales(
                    gastos = viewModel.gastosDelMes.filter { !it.esFijo },
                    esMesPasado = esMesPasado,
                    onTogglePagado = { viewModel.togglePagado(it) },
                    onActualizarMonto = { id, monto -> viewModel.actualizarMontoGastoMensual(id, monto) },
                    onActualizarMontoPagado = { id, monto -> viewModel.actualizarMontoPagadoGasto(id, monto) },
                    onActualizarVencimiento = { id, fecha -> viewModel.actualizarFechaVencimientoGasto(id, fecha) },
                    onEliminar = { viewModel.eliminarGasto(it) },
                    onAgregar = { nombre, monto, fecha -> viewModel.agregarGastoExcepcional(nombre, monto, fecha) },
                    surfaceDark = surfaceDark,
                    borderDark = borderDark,
                    accentBlue = accentBlue,
                    accentGreen = accentGreen
                )
                2 -> TabIngresos(
                    ingresos = viewModel.ingresosDelMes,
                    esMesPasado = esMesPasado,
                    onEliminar = { viewModel.eliminarIngreso(it) },
                    onAgregar = { nombre, monto -> viewModel.agregarIngreso(nombre, monto) },
                    surfaceDark = surfaceDark,
                    borderDark = borderDark,
                    accentBlue = accentBlue,
                    accentGreen = accentGreen
                )
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TabGastosFijos(
    gastos: List<GastoMensual>,
    esMesPasado: Boolean,
    onTogglePagado: (GastoMensual) -> Unit,
    onActualizarMonto: (Long, Double) -> Unit,
    onActualizarMontoPagado: (Long, Double) -> Unit,
    onActualizarVencimiento: (Long, String?) -> Unit,
    onEliminar: (GastoMensual) -> Unit,
    onAgregar: (String, Double, Int?) -> Unit,
    onCopiarDelMesAnterior: () -> Int,
    surfaceDark: Color,
    borderDark: Color,
    accentBlue: Color,
    accentGreen: Color
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var gastoEnEdicion by remember { mutableStateOf<GastoMensual?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(gastos, key = { it.id }) { gasto ->
            GastoRow(
                gasto = gasto,
                esMesPasado = esMesPasado,
                onClick = { gastoEnEdicion = gasto },
                onEliminar = onEliminar,
                surfaceDark = surfaceDark,
                borderDark = borderDark,
                accentBlue = accentBlue,
                accentGreen = accentGreen
            )
        }

        if (gastos.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Sin gastos fijos cargados", color = Color(0xFF555555), fontSize = 14.sp)
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            if (!esMesPasado) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(surfaceDark)
                        .border(0.5.dp, borderDark, RoundedCornerShape(10.dp))
                        .clickable { onCopiarDelMesAnterior() }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("Copiar fijos del mes anterior", color = accentBlue, fontSize = 14.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(surfaceDark)
                    .border(0.5.dp, borderDark, RoundedCornerShape(10.dp))
                    .clickable(enabled = !esMesPasado) { showAddDialog = true }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Outlined.Add, null, tint = if (esMesPasado) Color(0xFF333333) else accentBlue, modifier = Modifier.size(18.dp))
                Text(
                    " Agregar gasto fijo",
                    color = if (esMesPasado) Color(0xFF333333) else accentBlue,
                    fontSize = 14.sp
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showAddDialog) {
        AgregarGastoDialog(
            titulo = "Nuevo gasto fijo",
            esFijo = true,
            accentBlue = accentBlue,
            onConfirmFijo = { nombre, monto, dia ->
                onAgregar(nombre, monto, dia)
                showAddDialog = false
            },
            onConfirmExcepcional = { _, _, _ -> },
            onDismiss = { showAddDialog = false }
        )
    }

    val gastoActual = gastoEnEdicion?.let { idBuscado -> gastos.find { it.id == idBuscado.id } ?: idBuscado }
    if (gastoActual != null) {
        EditorGastoSheet(
            gasto = gastoActual,
            esMesPasado = esMesPasado,
            esFijo = true,
            accentBlue = accentBlue,
            accentGreen = accentGreen,
            onGuardar = { monto, montoPagado, fecha ->
                onActualizarMonto(gastoActual.id, monto)
                onActualizarMontoPagado(gastoActual.id, montoPagado)
                onActualizarVencimiento(gastoActual.id, fecha)
                gastoEnEdicion = null
            },
            onTogglePagado = { onTogglePagado(gastoActual) },
            onEliminar = {
                onEliminar(gastoActual)
                gastoEnEdicion = null
            },
            onDismiss = { gastoEnEdicion = null }
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TabGastosExcepcionales(
    gastos: List<GastoMensual>,
    esMesPasado: Boolean,
    onTogglePagado: (GastoMensual) -> Unit,
    onActualizarMonto: (Long, Double) -> Unit,
    onActualizarMontoPagado: (Long, Double) -> Unit,
    onActualizarVencimiento: (Long, String?) -> Unit,
    onEliminar: (GastoMensual) -> Unit,
    onAgregar: (String, Double, String?) -> Unit,
    surfaceDark: Color,
    borderDark: Color,
    accentBlue: Color,
    accentGreen: Color
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var gastoEnEdicion by remember { mutableStateOf<GastoMensual?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(gastos, key = { it.id }) { gasto ->
            GastoRow(
                gasto = gasto,
                esMesPasado = esMesPasado,
                onClick = { gastoEnEdicion = gasto },
                onEliminar = onEliminar,
                surfaceDark = surfaceDark,
                borderDark = borderDark,
                accentBlue = accentBlue,
                accentGreen = accentGreen
            )
        }

        if (gastos.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Sin gastos excepcionales", color = Color(0xFF555555), fontSize = 14.sp)
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(surfaceDark)
                    .border(0.5.dp, borderDark, RoundedCornerShape(10.dp))
                    .clickable(enabled = !esMesPasado) { showAddDialog = true }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Outlined.Add, null, tint = if (esMesPasado) Color(0xFF333333) else accentBlue, modifier = Modifier.size(18.dp))
                Text(
                    " Agregar gasto excepcional",
                    color = if (esMesPasado) Color(0xFF333333) else accentBlue,
                    fontSize = 14.sp
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showAddDialog) {
        AgregarGastoDialog(
            titulo = "Nuevo gasto excepcional",
            esFijo = false,
            accentBlue = accentBlue,
            onConfirmFijo = { _, _, _ -> },
            onConfirmExcepcional = { nombre, monto, fecha ->
                onAgregar(nombre, monto, fecha)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }

    val gastoActual = gastoEnEdicion?.let { idBuscado -> gastos.find { it.id == idBuscado.id } ?: idBuscado }
    if (gastoActual != null) {
        EditorGastoSheet(
            gasto = gastoActual,
            esMesPasado = esMesPasado,
            esFijo = false,
            accentBlue = accentBlue,
            accentGreen = accentGreen,
            onGuardar = { monto, montoPagado, fecha ->
                onActualizarMonto(gastoActual.id, monto)
                onActualizarMontoPagado(gastoActual.id, montoPagado)
                onActualizarVencimiento(gastoActual.id, fecha)
                gastoEnEdicion = null
            },
            onTogglePagado = { onTogglePagado(gastoActual) },
            onEliminar = {
                onEliminar(gastoActual)
                gastoEnEdicion = null
            },
            onDismiss = { gastoEnEdicion = null }
        )
    }
}

@Composable
private fun TabIngresos(
    ingresos: List<Ingreso>,
    esMesPasado: Boolean,
    onEliminar: (Ingreso) -> Unit,
    onAgregar: (String, Double) -> Unit,
    surfaceDark: Color,
    borderDark: Color,
    accentBlue: Color,
    accentGreen: Color
) {
    var showAddDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(ingresos) { ingreso ->
            IngresoRow(
                ingreso = ingreso,
                esMesPasado = esMesPasado,
                onEliminar = onEliminar,
                surfaceDark = surfaceDark,
                borderDark = borderDark,
                accentGreen = accentGreen
            )
        }

        if (ingresos.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Sin ingresos cargados", color = Color(0xFF555555), fontSize = 14.sp)
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(surfaceDark)
                    .border(0.5.dp, borderDark, RoundedCornerShape(10.dp))
                    .clickable(enabled = !esMesPasado) { showAddDialog = true }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Outlined.Add, null, tint = if (esMesPasado) Color(0xFF333333) else accentBlue, modifier = Modifier.size(18.dp))
                Text(
                    " Agregar ingreso",
                    color = if (esMesPasado) Color(0xFF333333) else accentBlue,
                    fontSize = 14.sp
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showAddDialog) {
        AgregarIngresoDialog(
            onConfirm = { nombre, monto ->
                onAgregar(nombre, monto)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun GastoRow(
    gasto: GastoMensual,
    esMesPasado: Boolean,
    onClick: () -> Unit,
    onEliminar: (GastoMensual) -> Unit,
    surfaceDark: Color,
    borderDark: Color,
    accentBlue: Color,
    accentGreen: Color
) {
    val accentOrange = Color(0xFFF0A030)
    val vencido = estaVencido(gasto.fechaVencimiento, gasto.pagado)
    val estado = when {
        gasto.pagado -> "Pagado"
        gasto.montoPagado > 0.0 -> "Parcial"
        else -> "Pendiente"
    }
    val colorEstado = when {
        gasto.pagado -> accentGreen
        gasto.montoPagado > 0.0 -> accentOrange
        else -> Color(0xFF888888)
    }
    val progreso = if (gasto.monto > 0) (gasto.montoPagado / gasto.monto).toFloat().coerceIn(0f, 1f) else 0f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(surfaceDark)
            .border(0.5.dp, borderDark, RoundedCornerShape(14.dp))
            .clickable(enabled = !esMesPasado) { onClick() }
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    gasto.nombre,
                    color = Color(0xFFF0F0F0),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    textoVencimiento(gasto.fechaVencimiento, gasto.pagado),
                    color = when {
                        gasto.pagado -> accentGreen
                        vencido -> Color(0xFFEF4444)
                        else -> Color(0xFF999999)
                    },
                    fontSize = 12.sp
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "$${String.format("%.2f", gasto.monto)}",
                    color = Color(0xFFF0F0F0),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                EstadoChip(texto = estado, color = colorEstado)
            }
        }

        Spacer(Modifier.height(12.dp))

        LinearProgressIndicator(
            progress = { progreso },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
            color = colorEstado,
            trackColor = Color(0xFF2A2D35),
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Pagado $${String.format("%.2f", gasto.montoPagado)} / $${String.format("%.2f", gasto.monto)}",
                color = if (gasto.montoPagado > 0.0 || gasto.pagado) colorEstado else Color(0xFF888888),
                fontSize = 13.sp
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!esMesPasado) {
                    Text("Editar", color = accentBlue, fontSize = 12.sp)
                    Icon(Icons.Outlined.ChevronRight, null, tint = accentBlue, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Icon(
                    Icons.Outlined.Delete,
                    contentDescription = "Eliminar",
                    tint = if (esMesPasado) Color(0xFF333333) else Color(0xFF666666),
                    modifier = Modifier
                        .size(20.dp)
                        .clickable(enabled = !esMesPasado) { onEliminar(gasto) }
                )
            }
        }
    }
}

@Composable
private fun EstadoChip(texto: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(texto, color = color, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}
@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditorGastoSheet(
    gasto: GastoMensual,
    esMesPasado: Boolean,
    esFijo: Boolean,
    accentBlue: Color,
    accentGreen: Color,
    onGuardar: (Double, Double, String?) -> Unit,
    onTogglePagado: () -> Unit,
    onEliminar: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var montoText by remember(gasto.id, gasto.monto) { mutableStateOf(formatearMontoInput(gasto.monto)) }
    var montoPagadoText by remember(gasto.id, gasto.montoPagado) { mutableStateOf(formatearMontoInput(gasto.montoPagado)) }
    var fechaVencimiento by remember(gasto.id, gasto.fechaVencimiento) { mutableStateOf(gasto.fechaVencimiento) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDiaPicker by remember { mutableStateOf(false) }

    val montoActual = montoText.toDoubleOrNull() ?: gasto.monto
    val accentOrange = Color(0xFFF0A030)
    val estado = when {
        gasto.pagado -> "Pagado"
        (montoPagadoText.toDoubleOrNull() ?: 0.0) > 0.0 && (montoPagadoText.toDoubleOrNull() ?: 0.0) < montoActual -> "Parcial"
        (montoPagadoText.toDoubleOrNull() ?: 0.0) >= montoActual && montoActual > 0 -> "Pagado"
        else -> "Pendiente"
    }
    val colorEstado = when (estado) {
        "Pagado" -> accentGreen
        "Parcial" -> accentOrange
        else -> Color(0xFF888888)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF1A1D24)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(gasto.nombre, color = Color(0xFFF0F0F0), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    EstadoChip(texto = estado, color = colorEstado)
                }
                if (!esMesPasado) {
                    TextButton(onClick = onTogglePagado) {
                        Text(
                            if (gasto.pagado) "Marcar pendiente" else "Marcar pago total",
                            color = if (gasto.pagado) accentOrange else accentGreen,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            HorizontalDivider(color = Color(0xFF2A2D35))

            Text("Monto total", color = Color(0xFF999999), fontSize = 13.sp)
            OutlinedTextField(
                value = montoText,
                onValueChange = { montoText = it },
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(color = Color(0xFFF0F0F0), fontSize = 18.sp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                enabled = !esMesPasado,
                prefix = { Text("$ ", color = Color(0xFF888888), fontSize = 18.sp) },
                colors = outlinedColors(accentBlue)
            )

            Text("Monto pagado", color = Color(0xFF999999), fontSize = 13.sp)
            OutlinedTextField(
                value = montoPagadoText,
                onValueChange = { montoPagadoText = it },
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(color = Color(0xFFF0F0F0), fontSize = 18.sp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                enabled = !esMesPasado,
                prefix = { Text("$ ", color = Color(0xFF888888), fontSize = 18.sp) },
                colors = outlinedColors(accentBlue)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0, 25, 50, 100).forEach { pct ->
                    val label = if (pct == 0) "$0" else "$pct%"
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF2A2D35))
                            .clickable(enabled = !esMesPasado) {
                                val base = montoText.toDoubleOrNull() ?: gasto.monto
                                val valor = base * pct / 100.0
                                montoPagadoText = formatearMontoInput(valor)
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(label, color = Color(0xFFCCCCCC), fontSize = 13.sp)
                    }
                }
            }

            Text("Vencimiento", color = Color(0xFF999999), fontSize = 13.sp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF2A2D35))
                    .clickable(enabled = !esMesPasado) {
                        if (esFijo) showDiaPicker = true else showDatePicker = true
                    }
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        formatearFechaLarga(fechaVencimiento),
                        color = if (fechaVencimiento == null) Color(0xFF777777) else Color(0xFFF0F0F0),
                        fontSize = 15.sp
                    )
                    if (esFijo) {
                        Text("Toca para elegir el dia del mes", color = Color(0xFF666666), fontSize = 11.sp)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (fechaVencimiento != null && !esMesPasado) {
                        Text(
                            "Quitar",
                            color = Color(0xFFEF4444),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(end = 10.dp).clickable { fechaVencimiento = null }
                        )
                    }
                    Icon(Icons.Outlined.CalendarMonth, null, tint = accentBlue, modifier = Modifier.size(20.dp))
                }
            }

            Spacer(Modifier.height(4.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!esMesPasado) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF3A1E1E))
                            .clickable { onEliminar() }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Eliminar", color = Color(0xFFEF8888), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (esMesPasado) Color(0xFF2A2D35) else accentBlue)
                        .clickable(enabled = !esMesPasado) {
                            val monto = montoText.toDoubleOrNull() ?: gasto.monto
                            val pagado = (montoPagadoText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                            onGuardar(monto, pagado, fechaVencimiento)
                        }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Guardar", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (showDatePicker) {
        val initial = isoToMillisUtc(fechaVencimiento) ?: isoToMillisUtc(LocalDate.now().toString())
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initial)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { fechaVencimiento = millisUtcToIso(it) }
                    showDatePicker = false
                }) { Text("Aceptar", color = accentBlue) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar", color = Color(0xFF888888)) }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showDiaPicker) {
        val diaActual = fechaVencimiento?.let { runCatching { LocalDate.parse(it).dayOfMonth }.getOrNull() }
        AlertDialog(
            onDismissRequest = { showDiaPicker = false },
            containerColor = Color(0xFF1A1D24),
            title = { Text("Dia de vencimiento", color = Color.White, fontSize = 16.sp) },
            text = {
                LazyColumn(modifier = Modifier.height(320.dp)) {
                    items((1..31).toList()) { dia ->
                        val selected = dia == diaActual
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) Color(0xFF1C2A3A) else Color.Transparent)
                                .clickable {
                                    val base = runCatching { LocalDate.parse(fechaVencimiento ?: "") }.getOrElse {
                                        LocalDate.of(gasto.anio, gasto.mes, 1)
                                    }
                                    val diaSeguro = dia.coerceAtMost(base.lengthOfMonth())
                                    fechaVencimiento = LocalDate.of(base.year, base.monthValue, diaSeguro).toString()
                                    showDiaPicker = false
                                }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Dia $dia",
                                color = if (selected) accentBlue else Color(0xFFCCCCCC),
                                fontSize = 15.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showDiaPicker = false }) { Text("Cerrar", color = Color(0xFF888888)) }
            }
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AgregarGastoDialog(
    titulo: String,
    esFijo: Boolean,
    accentBlue: Color,
    onConfirmFijo: (String, Double, Int?) -> Unit,
    onConfirmExcepcional: (String, Double, String?) -> Unit,
    onDismiss: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var monto by remember { mutableStateOf("") }
    var fechaVencimiento by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDiaPicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1A1D24),
        shape = RoundedCornerShape(16.dp),
        title = { Text(titulo, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Nombre", color = Color(0xFF999999), fontSize = 13.sp)
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(color = Color(0xFFF0F0F0), fontSize = 15.sp),
                    placeholder = { Text("Ej: Alquiler", color = Color(0xFF555555)) },
                    singleLine = true,
                    colors = outlinedColors(accentBlue)
                )
                Text("Monto", color = Color(0xFF999999), fontSize = 13.sp)
                OutlinedTextField(
                    value = monto,
                    onValueChange = { monto = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(color = Color(0xFFF0F0F0), fontSize = 15.sp),
                    placeholder = { Text("Ej: 50000", color = Color(0xFF555555)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    prefix = { Text("$ ", color = Color(0xFF888888)) },
                    colors = outlinedColors(accentBlue)
                )
                Text(if (esFijo) "Dia de vencimiento (opcional)" else "Fecha de vencimiento (opcional)", color = Color(0xFF999999), fontSize = 13.sp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF2A2D35))
                        .clickable { if (esFijo) showDiaPicker = true else showDatePicker = true }
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        if (esFijo) (fechaVencimiento?.let { "Dia ${runCatching { LocalDate.parse(it).dayOfMonth }.getOrDefault("")}" } ?: "Sin dia definido")
                        else formatearFechaLarga(fechaVencimiento),
                        color = if (fechaVencimiento == null) Color(0xFF777777) else Color(0xFFF0F0F0),
                        fontSize = 15.sp
                    )
                    Icon(Icons.Outlined.CalendarMonth, null, tint = accentBlue, modifier = Modifier.size(20.dp))
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val montoVal = monto.toDoubleOrNull() ?: 0.0
                    if (nombre.isNotBlank() && montoVal > 0) {
                        if (esFijo) {
                            val dia = fechaVencimiento?.let { runCatching { LocalDate.parse(it).dayOfMonth }.getOrNull() }
                            onConfirmFijo(nombre, montoVal, dia)
                        } else {
                            onConfirmExcepcional(nombre, montoVal, fechaVencimiento)
                        }
                    }
                }
            ) { Text("Agregar", color = accentBlue, fontSize = 14.sp) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = Color(0xFF888888)) }
        }
    )

    if (showDatePicker) {
        val initial = isoToMillisUtc(fechaVencimiento) ?: isoToMillisUtc(LocalDate.now().toString())
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initial)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { fechaVencimiento = millisUtcToIso(it) }
                    showDatePicker = false
                }) { Text("Aceptar", color = accentBlue) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar", color = Color(0xFF888888)) }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showDiaPicker) {
        val diaActual = fechaVencimiento?.let { runCatching { LocalDate.parse(it).dayOfMonth }.getOrNull() }
        AlertDialog(
            onDismissRequest = { showDiaPicker = false },
            containerColor = Color(0xFF1A1D24),
            title = { Text("Dia de vencimiento", color = Color.White, fontSize = 16.sp) },
            text = {
                LazyColumn(modifier = Modifier.height(320.dp)) {
                    items((1..31).toList()) { dia ->
                        val selected = dia == diaActual
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) Color(0xFF1C2A3A) else Color.Transparent)
                                .clickable {
                                    val now = LocalDate.now()
                                    val base = LocalDate.of(now.year, now.monthValue, 1)
                                    val diaSeguro = dia.coerceAtMost(base.lengthOfMonth())
                                    fechaVencimiento = LocalDate.of(base.year, base.monthValue, diaSeguro).toString()
                                    showDiaPicker = false
                                }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Dia $dia", color = if (selected) accentBlue else Color(0xFFCCCCCC), fontSize = 15.sp)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showDiaPicker = false }) { Text("Cerrar", color = Color(0xFF888888)) } }
        )
    }
}

@Composable
private fun AgregarIngresoDialog(
    onConfirm: (String, Double) -> Unit,
    onDismiss: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var monto by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1A1D24),
        shape = RoundedCornerShape(16.dp),
        title = { Text("Nuevo ingreso", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Nombre", color = Color(0xFF999999), fontSize = 13.sp)
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(color = Color(0xFFF0F0F0), fontSize = 15.sp),
                    placeholder = { Text("Ej: Sueldo", color = Color(0xFF555555)) },
                    singleLine = true,
                    colors = outlinedColors(Color(0xFF4A9EFF))
                )
                Text("Monto", color = Color(0xFF999999), fontSize = 13.sp)
                OutlinedTextField(
                    value = monto,
                    onValueChange = { monto = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(color = Color(0xFFF0F0F0), fontSize = 15.sp),
                    placeholder = { Text("Ej: 50000", color = Color(0xFF555555)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    prefix = { Text("$ ", color = Color(0xFF888888)) },
                    colors = outlinedColors(Color(0xFF4A9EFF))
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val montoVal = monto.toDoubleOrNull() ?: 0.0
                if (nombre.isNotBlank() && montoVal > 0) onConfirm(nombre, montoVal)
            }) { Text("Agregar", color = Color(0xFF4A9EFF), fontSize = 14.sp) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar", color = Color(0xFF888888)) } }
    )
}

@Composable
private fun IngresoRow(
    ingreso: Ingreso,
    esMesPasado: Boolean,
    onEliminar: (Ingreso) -> Unit,
    surfaceDark: Color,
    borderDark: Color,
    accentGreen: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(surfaceDark)
            .border(0.5.dp, borderDark, RoundedCornerShape(14.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            ingreso.nombre,
            color = Color(0xFFF0F0F0),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Text(
            "$${String.format("%.2f", ingreso.monto)}",
            color = accentGreen,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.width(12.dp))
        Icon(
            Icons.Outlined.Delete,
            contentDescription = "Eliminar",
            tint = if (esMesPasado) Color(0xFF333333) else Color(0xFF666666),
            modifier = Modifier.size(20.dp).clickable(enabled = !esMesPasado) { onEliminar(ingreso) }
        )
    }
}

@Composable
private fun outlinedColors(accent: Color) = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color(0xFFF0F0F0),
    unfocusedTextColor = Color(0xFFF0F0F0),
    focusedBorderColor = accent,
    unfocusedBorderColor = Color(0xFF3A3D45),
    focusedContainerColor = Color(0xFF2A2D35),
    unfocusedContainerColor = Color(0xFF2A2D35),
    cursorColor = accent,
    focusedLabelColor = accent
)

private fun formatearMontoInput(valor: Double): String {
    return if (valor == 0.0) "" else if (valor % 1.0 == 0.0) String.format("%.0f", valor) else String.format("%.2f", valor)
}

@RequiresApi(Build.VERSION_CODES.O)
private fun formatearFechaLarga(iso: String?): String {
    if (iso.isNullOrBlank()) return "Sin vencimiento"
    return runCatching {
        LocalDate.parse(iso).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    }.getOrElse { iso }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun textoVencimiento(iso: String?, pagado: Boolean): String {
    if (iso.isNullOrBlank()) return "Sin vencimiento"
    val fecha = runCatching { LocalDate.parse(iso).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) }.getOrElse { iso }
    val vencido = estaVencido(iso, pagado)
    return when {
        pagado -> "Vence $fecha"
        vencido -> "Vencido $fecha"
        else -> "Vence $fecha"
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun estaVencido(iso: String?, pagado: Boolean): Boolean {
    if (pagado || iso.isNullOrBlank()) return false
    return runCatching { LocalDate.parse(iso).isBefore(LocalDate.now()) }.getOrDefault(false)
}

@RequiresApi(Build.VERSION_CODES.O)
private fun isoToMillisUtc(iso: String?): Long? {
    if (iso.isNullOrBlank()) return null
    return runCatching { LocalDate.parse(iso).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli() }.getOrNull()
}

@RequiresApi(Build.VERSION_CODES.O)
private fun millisUtcToIso(millis: Long): String {
    return Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()
}
