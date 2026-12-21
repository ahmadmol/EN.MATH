package com.ahmadmol.enmath.core.math.number

import java.math.BigInteger

/** Integer helpers for exact radicals and factorisation. All work is bounded. */
object IntegerMath {
    private const val TRIAL_LIMIT = 100_000L

    /** Exact integer k-th root of [n] >= 0, or null when [n] is not a perfect k-th power. */
    fun exactRoot(n: BigInteger, k: Int): BigInteger? {
        require(k >= 1)
        if (n.signum() < 0) return null
        if (k == 1 || n.signum() == 0 || n == BigInteger.ONE) return n
        val r = floorRoot(n, k)
        return if (r.pow(k) == n) r else null
    }

    /** floor(n^(1/k)) for n >= 0, by Newton iteration. */
    fun floorRoot(n: BigInteger, k: Int): BigInteger {
        if (n.signum() == 0) return BigInteger.ZERO
        if (k == 2) return n.sqrt()
        val kk = BigInteger.valueOf(k.toLong())
        var x = BigInteger.ONE.shiftLeft(n.bitLength() / k + 1)
        while (true) {
            val y = ((kk - BigInteger.ONE) * x + n / x.pow(k - 1)) / kk
            if (y >= x) break
            x = y
        }
        while (x.pow(k) > n) x -= BigInteger.ONE
        while ((x + BigInteger.ONE).pow(k) <= n) x += BigInteger.ONE
        return x
    }

    /**
     * Splits n > 0 into (outside, inside) with n = outside^k * inside, extracting every k-th power of a prime
     * below the trial limit. For the numbers students type this is a full simplification.
     */
    fun extractPower(n: BigInteger, k: Int): Pair<BigInteger, BigInteger> {
        require(n.signum() > 0 && k >= 2)
        exactRoot(n, k)?.let { return it to BigInteger.ONE }
        var rest = n
        var outside = BigInteger.ONE
        var p = 2L
        while (p <= TRIAL_LIMIT && BigInteger.valueOf(p).pow(k) <= rest) {
            val bp = BigInteger.valueOf(p)
            val pk = bp.pow(k)
            while (rest.mod(pk).signum() == 0) {
                rest /= pk
                outside *= bp
            }
            p += if (p == 2L) 1 else 2
        }
        exactRoot(rest, k)?.let { return outside * it to BigInteger.ONE }
        return outside to rest
    }

    /** Prime factorisation for |n| <= trial limit squared; null when the number is too large to factor here. */
    fun factor(n: BigInteger): Map<BigInteger, Int>? {
        var rest = n.abs()
        if (rest.signum() == 0) return null
        val out = linkedMapOf<BigInteger, Int>()
        var p = 2L
        while (p <= TRIAL_LIMIT && BigInteger.valueOf(p) * BigInteger.valueOf(p) <= rest) {
            val bp = BigInteger.valueOf(p)
            while (rest.mod(bp).signum() == 0) {
                rest /= bp
                out[bp] = (out[bp] ?: 0) + 1
            }
            p += if (p == 2L) 1 else 2
        }
        if (rest > BigInteger.ONE) {
            if (rest.bitLength() > 34 && !rest.isProbablePrime(40)) return null
            out[rest] = (out[rest] ?: 0) + 1
        }
        return out
    }

    /** Positive divisors of |n| (n != 0), ascending; null when |n| cannot be factored or has too many divisors. */
    fun divisors(n: BigInteger, limit: Int = 4096): List<BigInteger>? {
        val f = factor(n) ?: return null
        var ds = listOf(BigInteger.ONE)
        for ((p, e) in f) {
            val next = ArrayList<BigInteger>()
            for (d in ds) {
                var pk = BigInteger.ONE
                repeat(e + 1) {
                    next += d * pk
                    pk *= p
                }
            }
            if (next.size > limit) return null
            ds = next
        }
        return ds.sorted()
    }

    fun factorial(n: Int): BigInteger {
        require(n in 0..1000) { "Factorial out of range" }
        var r = BigInteger.ONE
        for (i in 2..n) r *= BigInteger.valueOf(i.toLong())
        return r
    }

    fun binomial(n: Int, k: Int): BigInteger {
        require(n in 0..1000)
        if (k < 0 || k > n) return BigInteger.ZERO
        val kk = minOf(k, n - k)
        var r = BigInteger.ONE
        for (i in 0 until kk) {
            r = r * BigInteger.valueOf((n - i).toLong()) / BigInteger.valueOf((i + 1).toLong())
        }
        return r
    }

    fun lcm(a: BigInteger, b: BigInteger): BigInteger = if (a.signum() == 0 ||
        b.signum() == 0
    ) {
        BigInteger.ZERO
    } else {
        (a / a.gcd(b) * b).abs()
    }
}
