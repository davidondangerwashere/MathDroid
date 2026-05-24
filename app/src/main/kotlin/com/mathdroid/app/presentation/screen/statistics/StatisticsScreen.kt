package com.mathdroid.app.presentation.screen.statistics

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.mathdroid.app.engine.statistics.StatisticsEngine

enum class StatOperation(val label: String) {
    DESCRIBE("Describe"),
    REGRESSION("Linear Regression"),
    Z_TEST("Z-Test"),
    T_TEST("T-Test"),
    NORMAL_PDF("Normal PDF"),
    BINOMIAL("Binomial PMF"),
    FOURIER("DFT")
}

@Composable
fun StatisticsScreen() {
    val engine = remember { StatisticsEngine() }
    var dataset1Input by remember { mutableStateOf("1, 2, 3, 4, 5, 6, 7, 8, 9, 10") }
    var dataset2Input by remember { mutableStateOf("") }
    var selectedOp by remember { mutableStateOf(StatOperation.DESCRIBE) }
    var result by remember { mutableStateOf<com.mathdroid.app.engine.statistics.StatResult?>(null) }
    var paramInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Statistics & Analysis", style = MaterialTheme.typography.headlineSmall,
                 color = MaterialTheme.colorScheme.primary)
        }

        // Operation selector
        item {
            Text("Operation:", style = MaterialTheme.typography.labelLarge,
                 color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            StatOperation.entries.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(bottom = 6.dp)) {
                    row.forEach { op ->
                        FilterChip(
                            selected = selectedOp == op,
                            onClick = { selectedOp = op },
                            label = { Text(op.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }

        // Dataset 1 input
        item {
            OutlinedTextField(
                value = dataset1Input,
                onValueChange = { dataset1Input = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Dataset 1 (comma-separated)") },
                placeholder = { Text("1, 2, 3, 4, 5") },
                minLines = 2,
                shape = RoundedCornerShape(12.dp),
                textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace)
            )
        }

        // Dataset 2 input (for two-sample operations)
        item {
            AnimatedVisibility(selectedOp == StatOperation.REGRESSION || selectedOp == StatOperation.T_TEST) {
                OutlinedTextField(
                    value = dataset2Input,
                    onValueChange = { dataset2Input = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Dataset 2 / Y values") },
                    placeholder = { Text("2, 4, 6, 8, 10") },
                    shape = RoundedCornerShape(12.dp),
                    textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace)
                )
            }
        }

        // Extra parameters
        item {
            AnimatedVisibility(selectedOp in setOf(
                StatOperation.Z_TEST, StatOperation.NORMAL_PDF, StatOperation.BINOMIAL)) {
                OutlinedTextField(
                    value = paramInput,
                    onValueChange = { paramInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text(when (selectedOp) {
                            StatOperation.Z_TEST -> "Population mean, std dev (e.g. 5, 2)"
                            StatOperation.NORMAL_PDF -> "x, mean, std dev"
                            StatOperation.BINOMIAL -> "k, n, p"
                            else -> "Parameters"
                        })
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        // Compute button
        item {
            Button(
                onClick = {
                    val data1 = parseDoubles(dataset1Input)
                    val data2 = parseDoubles(dataset2Input)
                    val params = parseDoubles(paramInput)
                    result = when (selectedOp) {
                        StatOperation.DESCRIBE -> engine.describe(data1)
                        StatOperation.REGRESSION -> engine.linearRegression(data1, data2)
                        StatOperation.Z_TEST -> {
                            val mu = params.getOrElse(0) { 0.0 }
                            val sigma = params.getOrElse(1) { 1.0 }
                            engine.zTest(data1, mu, sigma)
                        }
                        StatOperation.T_TEST -> engine.tTest(data1, data2.ifEmpty { null })
                        StatOperation.NORMAL_PDF -> {
                            val x = params.getOrElse(0) { 0.0 }
                            val mu = params.getOrElse(1) { 0.0 }
                            val sigma = params.getOrElse(2) { 1.0 }
                            com.mathdroid.app.engine.statistics.StatResult(
                                "Normal PDF",
                                "f(${x}) = ${engine.normalPdf(x, mu, sigma)}",
                                mapOf(
                                    "PDF value" to engine.normalPdf(x, mu, sigma).toString(),
                                    "CDF value" to engine.normalCdf(x, mu, sigma).toString()
                                )
                            )
                        }
                        StatOperation.BINOMIAL -> {
                            val k = params.getOrElse(0) { 0.0 }.toInt()
                            val n = params.getOrElse(1) { 10.0 }.toInt()
                            val p = params.getOrElse(2) { 0.5 }
                            com.mathdroid.app.engine.statistics.StatResult(
                                "Binomial PMF",
                                "P(X=${k}) = ${engine.binomialPmf(k, n, p)}"
                            )
                        }
                        StatOperation.FOURIER -> {
                            val spectrum = engine.fft(data1)
                            com.mathdroid.app.engine.statistics.StatResult(
                                "DFT",
                                "Computed ${spectrum.size} frequency components",
                                spectrum.take(10).mapIndexed { i, c ->
                                    "f[$i]" to "|${String.format("%.4f", c.magnitude())}|"
                                }.toMap()
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Analytics, null)
                Spacer(Modifier.width(8.dp))
                Text("Compute")
            }
        }

        // Result display
        result?.let { r ->
            item {
                StatResultCard(result = r)
            }
        }
    }
}

@Composable
private fun StatResultCard(result: com.mathdroid.app.engine.statistics.StatResult) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(result.operation, style = MaterialTheme.typography.titleMedium,
                 color = MaterialTheme.colorScheme.primary)
            HorizontalDivider()
            Text(result.result, style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = FontFamily.Monospace),
                 color = MaterialTheme.colorScheme.onSurface)

            if (result.details.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text("Details:", style = MaterialTheme.typography.labelMedium,
                     color = MaterialTheme.colorScheme.secondary)
                result.details.forEach { (k, v) ->
                    Row(modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(k, style = MaterialTheme.typography.bodySmall,
                             color = MaterialTheme.colorScheme.onSurfaceVariant,
                             modifier = Modifier.weight(1f))
                        Text(v, style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace),
                             color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

private fun parseDoubles(input: String): List<Double> {
    return input.split(",", "\n", " ", ";")
        .mapNotNull { it.trim().toDoubleOrNull() }
}
