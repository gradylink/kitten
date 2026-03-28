package link.grady.kitten

fun SpriteContext.touching(target: Any): Any {
    val block = InternalBlock(gen = gen, opcode = "sensing_touchingobject")
    when (target) {
        is ScratchSprite -> {
            block.inputs["TOUCHINGOBJECTMENU"] = target.name.toScratchInput()
        }
        is InternalBlock -> {
            block.inputs["TOUCHINGOBJECTMENU"] = target.toScratchInput()
        }
        is String -> {
            if (target != "mouse" && target != "edge") throw Exception("Invalid String target for goTo.")
            block.inputs["TOUCHINGOBJECTMENU"] = ("_" + target + "_").toScratchInput()
        }
        else -> {
            throw Exception("Invalid type for touching target.")
        }
    }
    return block
}

fun SpriteContext.touchingColor(color: Any): Any {
    return InternalBlock(
        gen = gen,
        opcode = "sensing_touchingcolor",
        inputs = mutableMapOf("COLOR" to color.toColorScratchInput())
    )
}

fun SpriteContext.colorTouchingColor(color1: Any, color2: Any): Any {
    return InternalBlock(
        gen = gen,
        opcode = "sensing_coloristouchingcolor",
        inputs = mutableMapOf("COLOR" to color1.toColorScratchInput(), "COLOR2" to color2.toColorScratchInput())
    )
}

fun SpriteContext.distanceTo(target: Any): Any {
    val block = InternalBlock(gen = gen, opcode = "sensing_distanceto")
    when (target) {
        is ScratchSprite -> {
            block.inputs["DISTANCETOMENU"] = target.name.toScratchInput()
        }
        is InternalBlock -> {
            block.inputs["DISTANCETOMENU"] = target.toScratchInput()
        }
        is String -> {
            if (target != "mouse") throw Exception("Invalid String target for goTo.")
            block.inputs["DISTANCETOMENU"] = ("_" + target + "_").toScratchInput()
        }
        else -> {
            throw Exception("Invalid type for distanceTo target.")
        }
    }
    return block
}

fun SpriteContext.ask(message: Any) {
    val block = InternalBlock(gen = gen, opcode = "sensing_askandwait", inputs = mutableMapOf("QUESTION" to message.toScratchInput()))
    gen.appendBlock(block)
}

val SpriteContext.answer: Any
    get() = InternalBlock(gen = gen, opcode = "sensing_answer")

fun SpriteContext.keyPressed(key: Any): Any {
    return InternalBlock(gen = gen, opcode = "sensing_keypressed", inputs = mutableMapOf("KEY_OPTION" to key.toScratchInput()))
}

class Mouse(val gen: Generator) {
    val x: Any
        get() = InternalBlock(gen = gen, opcode = "sensing_mousex")
    val y: Any
        get() = InternalBlock(gen = gen, opcode = "sensing_mousey")
    val pressed: Any
        get() = InternalBlock(gen = gen, opcode = "sensing_mousedown")
}
val SpriteContext.mouse: Mouse
    get() = Mouse(gen)

fun SpriteContext.setDraggable(draggable: Boolean) {
    val block = InternalBlock(gen = gen, opcode = "sensing_setdragmode", fields = mutableMapOf("DRAG_MODE" to listOf(if (draggable) "draggable" else "not_draggable")))
    gen.appendBlock(block)
}

val SpriteContext.loudness: Any
    get() = InternalBlock(gen = gen, opcode = "sensing_loudness")

val SpriteContext.timer: Any
    get() = InternalBlock(gen = gen, opcode = "sensing_timer")

val SpriteContext.currentYear: Any
    get() = InternalBlock(gen = gen, opcode = "sensing_current", fields = mutableMapOf("CURRENTMENU" to listOf("YEAR")))

val SpriteContext.currentMonth: Any
    get() = InternalBlock(gen = gen, opcode = "sensing_current", fields = mutableMapOf("CURRENTMENU" to listOf("MONTH")))

val SpriteContext.currentDate: Any
    get() = InternalBlock(gen = gen, opcode = "sensing_current", fields = mutableMapOf("CURRENTMENU" to listOf("DATE")))

val SpriteContext.currentWeekday: Any
    get() = InternalBlock(gen = gen, opcode = "sensing_current", fields = mutableMapOf("CURRENTMENU" to listOf("DAYOFWEEK")))

val SpriteContext.currentHour: Any
    get() = InternalBlock(gen = gen, opcode = "sensing_current", fields = mutableMapOf("CURRENTMENU" to listOf("HOUR")))

val SpriteContext.currentMinute: Any
    get() = InternalBlock(gen = gen, opcode = "sensing_current", fields = mutableMapOf("CURRENTMENU" to listOf("MINUTE")))

val SpriteContext.currentSecond: Any
    get() = InternalBlock(gen = gen, opcode = "sensing_current", fields = mutableMapOf("CURRENTMENU" to listOf("SECOND")))

val SpriteContext.daysSince2000: Any
    get() = InternalBlock(gen = gen, opcode = "sensing_dayssince2000")

val SpriteContext.online: Any
    get() = InternalBlock(gen = gen, opcode = "sensing_online")

val SpriteContext.username: Any
    get() = InternalBlock(gen = gen, opcode = "sensing_username")