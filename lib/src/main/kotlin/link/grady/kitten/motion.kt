package link.grady.kitten

fun SpriteContext.moveSteps(steps: Double) {
    val block = InternalBlock(gen = gen, opcode = "motion_movesteps", inputs = mutableMapOf("STEPS" to steps.toScratchInput()))
    gen.appendBlock(block)
}

fun SpriteContext.goTo(target: Any) {
    val block = InternalBlock(gen = gen, opcode = "motion_goto")
    when (target) {
        is Sprite -> {
            block.inputs["TO"] = target.name.toScratchInput()
        }
        is String -> {
            if (target != "mouse" && target != "random") throw Exception("Invalid String target for goTo.")
            block.inputs["TO"] = ("_" + target + "_").toScratchInput()
        }
        else -> {
            throw Exception("Invalid type for goTo target.")
        }
    }
    gen.appendBlock(block)
}

fun SpriteContext.glideTo(secs: Double, target: Any) {
    val block = InternalBlock(gen = gen, opcode = "motion_glideto", inputs = mutableMapOf("SECS" to secs.toScratchInput()))
    when (target) {
        is Sprite -> {
            block.inputs["TO"] = target.name.toScratchInput()
        }
        is String -> {
            if (target != "mouse" && target != "random") throw Exception("Invalid String target for goTo.")
            block.inputs["TO"] = ("_" + target + "_").toScratchInput()
        }
        else -> {
            throw Exception("Invalid type for goTo target.")
        }
    }
    gen.appendBlock(block)
}

fun SpriteContext.glideToXY(secs: Double, x: Double, y: Double) {
    val block = InternalBlock(gen = gen, opcode = "motion_glidesecstoxy", inputs = mutableMapOf(
        "SECS" to secs.toScratchInput(),
        "X" to x.toScratchInput(),
        "Y" to y.toScratchInput()
    ))
    gen.appendBlock(block)
}

fun SpriteContext.pointTowards(target: Any) {
    val block = InternalBlock(gen = gen, opcode = "motion_pointtowards")
    when (target) {
        is Sprite -> {
            block.inputs["TOWARDS"] = target.name.toScratchInput()
        }
        is String -> {
            if (target != "mouse" && target != "random") throw Exception("Invalid String target for goTo.")
            block.inputs["TORWARDS"] = ("_" + target + "_").toScratchInput()
        }
        else -> {
            throw Exception("Invalid type for goTo target.")
        }
    }
    gen.appendBlock(block)
}

fun SpriteContext.ifOnEdgeBounce() {
    val block = InternalBlock(gen = gen, opcode = "motion_ifonedgebounce")
    gen.appendBlock(block)
}

fun SpriteContext.setRotationStyle(rotationStyle: RotationStyle) {
    val block = InternalBlock(gen = gen, opcode = "motion_setrotationstyle", fields = mutableMapOf("STYLE" to listOf(rotationStyle.value)))
    gen.appendBlock(block)
}