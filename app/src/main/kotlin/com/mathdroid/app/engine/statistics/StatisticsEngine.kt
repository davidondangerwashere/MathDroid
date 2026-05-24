package com.mathdroid.app.engine.statistics

import kotlin.math.*

data class StatResult(
    val operation: String,
    val result: String,
    val details: Map<String, String> = emptyMap()
)

class StatisticsEngine {

    // ======================================================
    // DESCRIPTIVE STATISTICS
    // ======================================================

    fun describe(data: List<Double>): StatResult {
        if (data.isEmpty()) return StatResult("describe", "Error: empty dataset")
        val sorted = data.sorted()
        val n = data.size
        val mean = data.sum() / n
        val variance = data.sumOf { (it - mean).pow(2) } / n
        val stdDev = sqrt(variance)
        val sampleStdDev = if (n > 1) sqrt(data.sumOf { (it - mean).pow(2) } / (n - 1)) else 0.0
        val median = computeMedian(sorted)
        val q1 = computeMedian(sorted.subList(0, n / 2))
        val q3 = computeMedian(sorted.subList((n + 1) / 2, n))
        val iqr = q3 - q1
        val mode = computeMode(data)

        return StatResult(
            operation = "Descriptive Statistics",
            result = "n=${n}, mean=${fmt(mean)}, median=${fmt(median)}, σ=${fmt(stdDev)}",
            details = mapOf(
                "Count (n)" to n.toString(),
                "Sum" to fmt(data.sum()),
                "Mean (μ)" to fmt(mean),
                "Median" to fmt(median),
                "Mode" to mode.joinToString(", ") { fmt(it) },
                "Min" to fmt(sorted.first()),
                "Max" to fmt(sorted.last()),
                "Range" to fmt(sorted.last() - sorted.first()),
                "Variance (σ²)" to fmt(variance),
                "Std Dev (σ)" to fmt(stdDev),
                "Sample Std Dev (s)" to fmt(sampleStdDev),
                "Q1" to fmt(q1),
                "Q3" to fmt(q3),
                "IQR" to fmt(iqr),
                "Skewness" to fmt(computeSkewness(data, mean, stdDev)),
                "Kurtosis" to fmt(computeKurtosis(data, mean, stdDev))
            )
        )
    }

    // ======================================================
    // PROBABILITY DISTRIBUTIONS
    // ======================================================

    fun normalPdf(x: Double, mean: Double = 0.0, stdDev: Double = 1.0): Double {
        val z = (x - mean) / stdDev
        return exp(-0.5 * z * z) / (stdDev * sqrt(2 * PI))
    }

    fun normalCdf(x: Double, mean: Double = 0.0, stdDev: Double = 1.0): Double {
        val z = (x - mean) / stdDev
        return 0.5 * (1 + erf(z / sqrt(2.0)))
    }

    fun binomialPmf(k: Int, n: Int, p: Double): Double {
        if (k < 0 || k > n || p < 0 || p > 1) return 0.0
        return binomialCoeff(n, k) * p.pow(k) * (1 - p).pow(n - k)
    }

    fun poissonPmf(k: Int, lambda: Double): Double {
        if (k < 0 || lambda < 0) return 0.0
        return exp(-lambda) * lambda.pow(k) / factorial(k)
    }

    fun tDistributionCdf(t: Double, df: Int): Double {
        val x = df.toDouble() / (df + t * t)
        return 1.0 - 0.5 * incompleteBeta(x, df / 2.0, 0.5)
    }

    // ======================================================
    // HYPOTHESIS TESTING
    // ======================================================

    fun zTest(sample: List<Double>, populationMean: Double, populationStdDev: Double): StatResult {
        val n = sample.size
        if (n < 1) return StatResult("Z-Test", "Error: insufficient data")
        val sampleMean = sample.sum() / n
        val se = populationStdDev / sqrt(n.toDouble())
        val z = (sampleMean - populationMean) / se
        val pValue = 2 * (1 - normalCdf(abs(z)))
        return StatResult(
            operation = "One-Sample Z-Test",
            result = "Z = ${fmt(z)}, p-value = ${fmt(pValue)}",
            details = mapOf(
                "Sample Mean" to fmt(sampleMean),
                "Population Mean" to fmt(populationMean),
                "Z-Statistic" to fmt(z),
                "P-value (two-tailed)" to fmt(pValue),
                "Significance (α=0.05)" to if (pValue < 0.05) "REJECT H₀" else "FAIL TO REJECT H₀"
            )
        )
    }

    fun tTest(sample1: List<Double>, sample2: List<Double>? = null, hypothesizedMean: Double = 0.0): StatResult {
        if (sample2 == null) {
            val n = sample1.size
            if (n < 2) return StatResult("T-Test", "Error: need at least 2 samples")
            val mean = sample1.sum() / n
            val s = sqrt(sample1.sumOf { (it - mean).pow(2) } / (n - 1))
            val t = (mean - hypothesizedMean) / (s / sqrt(n.toDouble()))
            val df = n - 1
            val pValue = 2 * (1 - tDistributionCdf(abs(t), df))
            return StatResult(
                operation = "One-Sample T-Test",
                result = "t(${df}) = ${fmt(t)}, p = ${fmt(pValue)}",
                details = mapOf(
                    "Sample Mean" to fmt(mean),
                    "Std Dev" to fmt(s),
                    "T-Statistic" to fmt(t),
                    "Degrees of Freedom" to df.toString(),
                    "P-value (two-tailed)" to fmt(pValue),
                    "Decision (α=0.05)" to if (pValue < 0.05) "REJECT H₀" else "FAIL TO REJECT H₀"
                )
            )
        } else {
            val n1 = sample1.size; val n2 = sample2.size
            val mean1 = sample1.sum() / n1; val mean2 = sample2.sum() / n2
            val s1 = sqrt(sample1.sumOf { (it - mean1).pow(2) } / (n1 - 1))
            val s2 = sqrt(sample2.sumOf { (it - mean2).pow(2) } / (n2 - 1))
            val se = sqrt(s1 * s1 / n1 + s2 * s2 / n2)
            val t = (mean1 - mean2) / se
            val dfNum = (s1 * s1 / n1 + s2 * s2 / n2).pow(2)
            val dfDen = (s1 * s1 / n1).pow(2) / (n1 - 1) + (s2 * s2 / n2).pow(2) / (n2 - 1)
            val df = (dfNum / dfDen).toInt()
            val pValue = 2 * (1 - tDistributionCdf(abs(t), df))
            return StatResult(
                operation = "Two-Sample Welch T-Test",
                result = "t(${df}) = ${fmt(t)}, p = ${fmt(pValue)}",
                details = mapOf(
                    "Mean 1" to fmt(mean1), "Mean 2" to fmt(mean2),
                    "Std Dev 1" to fmt(s1), "Std Dev 2" to fmt(s2),
                    "T-Statistic" to fmt(t),
                    "Degrees of Freedom" to df.toString(),
                    "P-value" to fmt(pValue)
                )
            )
        }
    }

    // ======================================================
    // REGRESSION
    // ======================================================

    fun linearRegression(x: List<Double>, y: List<Double>): StatResult {
        if (x.size != y.size || x.size < 2) {
            return StatResult("Linear Regression", "Error: need equal-length datasets with n≥2")
        }
        val n = x.size.toDouble()
        val sumX = x.sum(); val sumY = y.sum()
        val sumXY = x.zip(y).sumOf { (xi, yi) -> xi * yi }
        val sumX2 = x.sumOf { it * it }
        val meanX = sumX / n; val meanY = sumY / n

        val slope = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX)
        val intercept = meanY - slope * meanX

        val yPred = x.map { slope * it + intercept }
        val ssRes = y.zip(yPred).sumOf { (yi, yhat) -> (yi - yhat).pow(2) }
        val ssTot = y.sumOf { (it - meanY).pow(2) }
        val r2 = if (ssTot != 0.0) 1 - ssRes / ssTot else 1.0
        val r = if (slope >= 0) sqrt(r2) else -sqrt(r2)

        return StatResult(
            operation = "Linear Regression",
            result = "y = ${fmt(slope)}x + ${fmt(intercept)} (R² = ${fmt(r2)})",
            details = mapOf(
                "Slope (m)" to fmt(slope),
                "Intercept (b)" to fmt(intercept),
                "Equation" to "y = ${fmt(slope)}x + ${fmt(intercept)}",
                "R (correlation)" to fmt(r),
                "R² (coefficient)" to fmt(r2),
                "Interpretation" to when {
                    abs(r) > 0.9 -> "Very strong correlation"
                    abs(r) > 0.7 -> "Strong correlation"
                    abs(r) > 0.5 -> "Moderate correlation"
                    abs(r) > 0.3 -> "Weak correlation"
                    else -> "Very weak/no correlation"
                }
            )
        )
    }

    fun polynomialRegression(x: List<Double>, y: List<Double>, degree: Int): StatResult {
        if (x.size != y.size || x.size <= degree) {
            return StatResult("Polynomial Regression", "Error: insufficient data for degree $degree")
        }
        val n = x.size
        val d = degree + 1

        val X = Array(n) { i -> DoubleArray(d) { j -> x[i].pow(j.toDouble()) } }
        val Xt = transpose(X, n, d)
        val XtX = multiplyMatrices(Xt, X, d, n, d)
        val XtY = DoubleArray(d) { i -> Xt[i].zip(y.toDoubleArray().toList()).sumOf { (a, b) -> a * b } }

        val coeffs = gaussianElimination(XtX, XtY)
        val equation = coeffs.mapIndexed { i, c ->
            when (i) {
                0 -> fmt(c)
                1 -> " + ${fmt(c)}x"
                else -> " + ${fmt(c)}x^$i"
            }
        }.joinToString("")

        return StatResult(
            operation = "Polynomial Regression (degree $degree)",
            result = "y = $equation",
            details = mapOf(
                "Equation" to "y = $equation",
                "Coefficients" to coeffs.mapIndexed { i, c -> "a$i = ${fmt(c)}" }.joinToString(", ")
            )
        )
    }

    // ======================================================
    // COMBINATORICS
    // ======================================================

    fun combinations(n: Int, r: Int): Long = binomialCoeff(n, r)
    fun permutations(n: Int, r: Int): Long {
        if (r > n) return 0
        var result = 1L
        for (i in 0 until r) result *= (n - i)
        return result
    }

    // ======================================================
    // NUMERICAL METHODS
    // ======================================================

    fun newtonRaphson(
        f: (Double) -> Double,
        fPrime: (Double) -> Double,
        x0: Double,
        tolerance: Double = 1e-10,
        maxIterations: Int = 100
    ): Pair<Double, List<String>> {
        val steps = mutableListOf<String>()
        var x = x0
        for (i in 0 until maxIterations) {
            val fx = f(x)
            val fpx = fPrime(x)
            if (abs(fpx) < 1e-15) break
            val xNew = x - fx / fpx
            steps.add("Step ${i+1}: x = ${fmt(x)}, f(x) = ${fmt(fx)}, x_new = ${fmt(xNew)}")
            if (abs(xNew - x) < tolerance) {
                x = xNew
                break
            }
            x = xNew
        }
        return Pair(x, steps)
    }

    fun rungeKutta4(
        f: (Double, Double) -> Double,
        x0: Double, y0: Double,
        xEnd: Double, h: Double
    ): List<Pair<Double, Double>> {
        val points = mutableListOf(Pair(x0, y0))
        var x = x0; var y = y0
        while (x < xEnd) {
            val k1 = h * f(x, y)
            val k2 = h * f(x + h/2, y + k1/2)
            val k3 = h * f(x + h/2, y + k2/2)
            val k4 = h * f(x + h, y + k3)
            y += (k1 + 2*k2 + 2*k3 + k4) / 6
            x += h
            points.add(Pair(x, y))
        }
        return points
    }

    fun trapezoidalIntegration(f: (Double) -> Double, a: Double, b: Double, n: Int = 1000): Double {
        val h = (b - a) / n
        var sum = (f(a) + f(b)) / 2
        for (i in 1 until n) sum += f(a + i * h)
        return h * sum
    }

    fun simpsonIntegration(f: (Double) -> Double, a: Double, b: Double, n: Int = 1000): Double {
        val steps = if (n % 2 == 0) n else n + 1
        val h = (b - a) / steps
        var sum = f(a) + f(b)
        for (i in 1 until steps) {
            sum += f(a + i * h) * if (i % 2 == 0) 2 else 4
        }
        return h * sum / 3
    }

    // ======================================================
    // FOURIER TRANSFORM (Discrete)
    // ======================================================

    data class Complex(val real: Double, val imag: Double) {
        operator fun plus(other: Complex) = Complex(real + other.real, imag + other.imag)
        operator fun minus(other: Complex) = Complex(real - other.real, imag - other.imag)
        operator fun times(other: Complex) = Complex(
            real * other.real - imag * other.imag,
            real * other.imag + imag * other.real
        )
        fun magnitude() = sqrt(real * real + imag * imag)
        fun phase() = atan2(imag, real)
        override fun toString() = if (imag >= 0) "${fmtStatic(real)} + ${fmtStatic(imag)}i"
                                  else "${fmtStatic(real)} - ${fmtStatic(-imag)}i"
    }

    fun dft(signal: List<Double>): List<Complex> {
        val n = signal.size
        return List(n) { k ->
            var real = 0.0; var imag = 0.0
            for (t in 0 until n) {
                val angle = -2 * PI * k * t / n
                real += signal[t] * cos(angle)
                imag += signal[t] * sin(angle)
            }
            Complex(real / n, imag / n)
        }
    }

    fun fft(signal: List<Double>): List<Complex> {
        val n = signal.size
        if (n == 1) return listOf(Complex(signal[0], 0.0))
        if (n % 2 != 0) return dft(signal)

        val even = fft(signal.filterIndexed { i, _ -> i % 2 == 0 })
        val odd = fft(signal.filterIndexed { i, _ -> i % 2 == 1 })

        return List(n) { k ->
            val angle = -2 * PI * k / n
            val twiddle = Complex(cos(angle), sin(angle)) * odd[k % (n / 2)]
            if (k < n / 2) even[k] + twiddle else even[k - n / 2] - twiddle
        }
    }

    // ======================================================
    // PRIVATE HELPERS
    // ======================================================

    private fun computeMedian(sorted: List<Double>): Double {
        val n = sorted.size
        return if (n == 0) 0.0
        else if (n % 2 == 0) (sorted[n/2 - 1] + sorted[n/2]) / 2.0
        else sorted[n/2]
    }

    private fun computeMode(data: List<Double>): List<Double> {
        val freq = data.groupingBy { it }.eachCount()
        val maxFreq = freq.values.maxOrNull() ?: return emptyList()
        return freq.filter { it.value == maxFreq }.keys.sorted()
    }

    private fun computeSkewness(data: List<Double>, mean: Double, stdDev: Double): Double {
        if (stdDev == 0.0) return 0.0
        val n = data.size
        if (n <= 2) return 0.0
        return data.sumOf { ((it - mean) / stdDev).pow(3) } * n / ((n - 1) * (n - 2).toDouble())
    }

    private fun computeKurtosis(data: List<Double>, mean: Double, stdDev: Double): Double {
        if (stdDev == 0.0) return 0.0
        val n = data.size
        return data.sumOf { ((it - mean) / stdDev).pow(4) } / n - 3
    }

    private fun erf(x: Double): Double {
        val t = 1.0 / (1.0 + 0.3275911 * abs(x))
        val poly = t * (0.254829592 + t * (-0.284496736 + t * (1.421413741 +
                   t * (-1.453152027 + t * 1.061405429))))
        val result = 1.0 - poly * exp(-x * x)
        return if (x >= 0) result else -result
    }

    private fun incompleteBeta(x: Double, a: Double, b: Double): Double {
        if (x < 0 || x > 1) return 0.0
        if (x == 0.0) return 0.0
        if (x == 1.0) return 1.0
        val lbeta = lgamma(a) + lgamma(b) - lgamma(a + b)
        val front = exp(ln(x) * a + ln(1 - x) * b - lbeta) / a
        return front * betaCF(x, a, b)
    }

    private fun betaCF(x: Double, a: Double, b: Double): Double {
        val maxIter = 200; val eps = 3.0e-7
        var c = 1.0; var d = 1.0 - (a + b) * x / (a + 1); if (abs(d) < 1e-30) d = 1e-30
        d = 1.0 / d; var h = d
        for (m in 1..maxIter) {
            val m2 = 2 * m
            var aa = m * (b - m) * x / ((a + m2 - 1) * (a + m2))
            d = 1.0 + aa * d; if (abs(d) < 1e-30) d = 1e-30
            c = 1.0 + aa / c; if (abs(c) < 1e-30) c = 1e-30
            d = 1.0 / d; h *= d * c
            aa = -(a + m) * (a + b + m) * x / ((a + m2) * (a + m2 + 1))
            d = 1.0 + aa * d; if (abs(d) < 1e-30) d = 1e-30
            c = 1.0 + aa / c; if (abs(c) < 1e-30) c = 1e-30
            d = 1.0 / d
            val del = d * c; h *= del
            if (abs(del - 1.0) < eps) break
        }
        return h
    }

    private fun lgamma(x: Double): Double {
        val c = doubleArrayOf(76.18009172947146, -86.50532032941677, 24.01409824083091,
                              -1.231739572450155, 0.1208650973866179e-2, -0.5395239384953e-5)
        var y = x; var tmp = x + 5.5; tmp -= (x + 0.5) * ln(tmp)
        var ser = 1.000000000190015
        for (j in c.indices) { y += 1.0; ser += c[j] / y }
        return -tmp + ln(2.5066282746310005 * ser / x)
    }

    private fun factorial(n: Int): Double {
        if (n <= 1) return 1.0
        return (2..n).fold(1.0) { acc, i -> acc * i }
    }

    private fun binomialCoeff(n: Int, k: Int): Long {
        if (k == 0 || k == n) return 1L
        var result = 1L
        for (i in 0 until minOf(k, n - k)) {
            result = result * (n - i) / (i + 1)
        }
        return result
    }

    private fun transpose(m: Array<DoubleArray>, rows: Int, cols: Int): Array<DoubleArray> =
        Array(cols) { j -> DoubleArray(rows) { i -> m[i][j] } }

    private fun multiplyMatrices(a: Array<DoubleArray>, b: Array<DoubleArray>,
                                 aRows: Int, aCols: Int, bCols: Int): Array<DoubleArray> =
        Array(aRows) { i ->
            DoubleArray(bCols) { j -> (0 until aCols).sumOf { k -> a[i][k] * b[k][j] } }
        }

    private fun gaussianElimination(a: Array<DoubleArray>, b: DoubleArray): DoubleArray {
        val n = b.size
        val aug = Array(n) { i -> DoubleArray(n + 1) { j -> if (j < n) a[i][j] else b[i] } }
        for (col in 0 until n) {
            var pivot = col
            for (row in col+1 until n) if (abs(aug[row][col]) > abs(aug[pivot][col])) pivot = row
            val tmp = aug[col]; aug[col] = aug[pivot]; aug[pivot] = tmp
            if (abs(aug[col][col]) < 1e-12) continue
            for (row in col+1 until n) {
                val f = aug[row][col] / aug[col][col]
                for (j in col..n) aug[row][j] -= f * aug[col][j]
            }
        }
        val x = DoubleArray(n)
        for (i in n-1 downTo 0) {
            x[i] = aug[i][n]
            for (j in i+1 until n) x[i] -= aug[i][j] * x[j]
            x[i] /= aug[i][i]
        }
        return x
    }

    private fun DoubleArray.toList(): List<Double> = this.map { it }

    private fun fmt(v: Double): String = fmtStatic(v)

    companion object {
        fun fmtStatic(v: Double): String {
            if (v == v.toLong().toDouble() && v.toLong() in -1_000_000L..1_000_000L)
                return v.toLong().toString()
            return String.format("%.6f", v).trimEnd('0').trimEnd('.')
        }
    }
}
