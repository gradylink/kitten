package link.grady.kitten

import kotlin.math.exp
import kotlin.math.pow
import kotlin.random.Random

fun SpriteContext.randBetween(min: Any, max: Any): Any {
    if (min is Number && max is Number) return Random.nextDouble(min.toDouble(), max.toDouble())
    return InternalBlock(gen = gen, opcode = "operator_random", inputs = mutableMapOf("FROM" to min.toScratchInput(), "TO" to max.toScratchInput()))
}

fun SpriteContext.round(value: Any): Any {
    if (value is Number) return kotlin.math.round(value.toDouble())
    return InternalBlock(gen = gen, opcode = "operator_round", inputs = mutableMapOf("NUM" to value.toScratchInput()))
}

fun SpriteContext.abs(value: Any): Any {
    if (value is Number) return kotlin.math.abs(value.toDouble())
    return InternalBlock(gen = gen, opcode = "operator_mathop", fields = mutableMapOf("OPERATOR" to listOf("abs")), inputs = mutableMapOf("NUM" to value.toScratchInput()))
}

fun SpriteContext.floor(value: Any): Any {
    if (value is Number) return kotlin.math.floor(value.toDouble())
    return InternalBlock(gen = gen, opcode = "operator_mathop", fields = mutableMapOf("OPERATOR" to listOf("floor")), inputs = mutableMapOf("NUM" to value.toScratchInput()))
}

fun SpriteContext.ceil(value: Any): Any {
    if (value is Number) return kotlin.math.ceil(value.toDouble())
    return InternalBlock(gen = gen, opcode = "operator_mathop", fields = mutableMapOf("OPERATOR" to listOf("ceiling")), inputs = mutableMapOf("NUM" to value.toScratchInput()))
}

fun SpriteContext.sqrt(value: Any): Any {
    if (value is Number) return kotlin.math.sqrt(value.toDouble())
    return InternalBlock(gen = gen, opcode = "operator_mathop", fields = mutableMapOf("OPERATOR" to listOf("sqrt")), inputs = mutableMapOf("NUM" to value.toScratchInput()))
}

// TODO: Constant fold trig functions
fun SpriteContext.sin(value: Any): Any {
    return InternalBlock(gen = gen, opcode = "operator_mathop", fields = mutableMapOf("OPERATOR" to listOf("sin")), inputs = mutableMapOf("NUM" to value.toScratchInput()))
}

fun SpriteContext.cos(value: Any): Any {
    return InternalBlock(gen = gen, opcode = "operator_mathop", fields = mutableMapOf("OPERATOR" to listOf("cos")), inputs = mutableMapOf("NUM" to value.toScratchInput()))
}

fun SpriteContext.tan(value: Any): Any {
    return InternalBlock(gen = gen, opcode = "operator_mathop", fields = mutableMapOf("OPERATOR" to listOf("tan")), inputs = mutableMapOf("NUM" to value.toScratchInput()))
}

fun SpriteContext.asin(value: Any): Any {
    return InternalBlock(gen = gen, opcode = "operator_mathop", fields = mutableMapOf("OPERATOR" to listOf("asin")), inputs = mutableMapOf("NUM" to value.toScratchInput()))
}

fun SpriteContext.acos(value: Any): Any {
    return InternalBlock(gen = gen, opcode = "operator_mathop", fields = mutableMapOf("OPERATOR" to listOf("acos")), inputs = mutableMapOf("NUM" to value.toScratchInput()))
}

fun SpriteContext.atan(value: Any): Any {
    return InternalBlock(gen = gen, opcode = "operator_mathop", fields = mutableMapOf("OPERATOR" to listOf("atan")), inputs = mutableMapOf("NUM" to value.toScratchInput()))
}

fun SpriteContext.ln(value: Any): Any {
    if (value is Number) return kotlin.math.ln(value.toDouble())
    return InternalBlock(gen = gen, opcode = "operator_mathop", fields = mutableMapOf("OPERATOR" to listOf("ln")), inputs = mutableMapOf("NUM" to value.toScratchInput()))
}

fun SpriteContext.exp(value: Any): Any {
    if (value is Number) return kotlin.math.exp(value.toDouble())
    return InternalBlock(gen = gen, opcode = "operator_mathop", fields = mutableMapOf("OPERATOR" to listOf("e ^")), inputs = mutableMapOf("NUM" to value.toScratchInput()))
}

fun SpriteContext.log(value: Any, base: Any): Any {
    if (value is Number && base is Number) return kotlin.math.log(value.toDouble(), base.toDouble())
    return ln(value) / ln (base)
}

fun SpriteContext.log10(value: Any): Any {
    if (value is Number) return kotlin.math.log10(value.toDouble())
    return InternalBlock(gen = gen, opcode = "operator_mathop", fields = mutableMapOf("OPERATOR" to listOf("log")), inputs = mutableMapOf("NUM" to value.toScratchInput()))
}

fun SpriteContext.log2(value: Any): Any {
    if (value is Number) return kotlin.math.log2(value.toDouble())
    return log(value, 2)
}

fun SpriteContext.pow(base: Any, exponent: Any): Any {
    if (base is Number && exponent is Number) return base.toDouble().pow(exponent.toDouble())
    return exp(ln(abs(base)) * exponent) * (1 - 2 * floor(exponent) % 2) * !((base lt 0) and (base % 1 gt 0))
}
