package link.grady.kitten

var SpriteContext.x: Any
    get() = InternalBlock(
        gen = gen,
        opcode = "motion_xposition"
    )
    set(newVal) {
        if (newVal is Unit) return
        gen.appendBlock(InternalBlock(
            gen = gen,
            opcode = "motion_setx",
            inputs = mutableMapOf("X" to newVal.toScratchInput())
        ))
    }
var SpriteContext.y: Any
    get() = InternalBlock(
        gen = gen,
        opcode = "motion_yposition"
    )
    set(newVal) {
        if (newVal is Unit) return
        gen.appendBlock(InternalBlock(
            gen = gen,
            opcode = "motion_sety",
            inputs = mutableMapOf("Y" to newVal.toScratchInput())
        ))
    }
var SpriteContext.direction: Any
    get() = InternalBlock(
        gen = gen,
        opcode = "motion_direction"
    )
    set(newVal) {
        if (newVal is Unit) return
        gen.appendBlock(InternalBlock(
            gen = gen,
            opcode = "motion_pointindirection",
            inputs = mutableMapOf("DIRECTION" to newVal.toScratchInput())
        ))
    }

fun SpriteContext.moveSteps(steps: Any) {
    val block = InternalBlock(gen = gen, opcode = "motion_movesteps", inputs = mutableMapOf("STEPS" to steps.toScratchInput()))
    gen.appendBlock(block)
}

fun SpriteContext.goTo(target: Any) {
    val block = InternalBlock(gen = gen, opcode = "motion_goto")
    when (target) {
        is ScratchSprite -> {
            block.inputs["TO"] = target.name.toScratchInput()
        }
        is InternalBlock -> {
            block.inputs["TO"] = target.toScratchInput()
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

fun SpriteContext.glideTo(secs: Any, target: Any) {
    val block = InternalBlock(gen = gen, opcode = "motion_glideto", inputs = mutableMapOf("SECS" to secs.toScratchInput()))
    when (target) {
        is ScratchSprite -> {
            block.inputs["TO"] = target.name.toScratchInput()
        }
        is InternalBlock -> {
            block.inputs["TO"] = target.toScratchInput()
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

fun SpriteContext.glideToXY(secs: Any, x: Any, y: Any) {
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
        is ScratchSprite -> {
            block.inputs["TOWARDS"] = target.name.toScratchInput()
        }
        is InternalBlock -> {
            block.inputs["TOWARDS"] = target.toScratchInput()
        }
        is String -> {
            if (target != "mouse" && target != "random") throw Exception("Invalid String target for goTo.")
            block.inputs["TOWARDS"] = ("_" + target + "_").toScratchInput()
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