package link.grady.kitten

var SpriteContext.size: Any
    get() = InternalBlock(
        gen = gen,
        opcode = "looks_size"
    )
    set(newVal) {
        if (newVal is Unit) return
        gen.appendBlock(
            InternalBlock(
                gen = gen,
                opcode = "looks_setsizeto",
                inputs = mutableMapOf("SIZE" to newVal.toScratchInput())
            )
        )
    }
var SpriteContext.costumeName: Any
    get() = InternalBlock(
        gen = gen,
        opcode = "looks_costumenumbername",
        fields = mutableMapOf("NUMBER_NAME" to listOf("name"))
    )
    set(newVal) {
        if (newVal is Unit) return
        gen.appendBlock(InternalBlock(
            gen = gen,
            opcode = "looks_switchcostumeto",
            inputs = mutableMapOf("COSTUME" to newVal.toScratchInput())
        ))
    }
var SpriteContext.costumeNumber: Any
    get() = InternalBlock(
        gen = gen,
        opcode = "looks_costumenumbername",
        fields = mutableMapOf("NUMBER_NAME" to listOf("number"))
    )
    set(newVal) {
        if (newVal is Unit) return
        gen.appendBlock(InternalBlock(
            gen = gen,
            opcode = "looks_switchcostumeto",
            inputs = mutableMapOf("COSTUME" to newVal.toScratchInput())
        ))
    }

enum class SpriteEffect(val value: String) {
    COLOR("COLOR"),
    FISHEYE("FISHEYE"),
    WHIRL("WHIRL"),
    PIXELATE("PIXELATE"),
    MOSAIC("MOSAIC"),
    BRIGHTNESS("BRIGHTNESS"),
    GHOST("GHOST")
}

fun SpriteContext.say(message: Any, secs: Any? = null) {
    val block = InternalBlock(gen = gen, opcode = (if (secs != null) "looks_sayforsecs" else "looks_say"), inputs = mutableMapOf("MESSAGE" to message.toScratchInput()))
    if (secs != null) block.inputs["SECS"] = secs.toScratchInput()
    gen.appendBlock(block)
}

fun SpriteContext.sayForSecs(message: Any, secs: Any) {
    say(message, secs)
}

fun SpriteContext.think(message: Any, secs: Any? = null) {
    val block = InternalBlock(gen = gen, opcode = (if (secs != null) "looks_thinkforsecs" else "looks_think"), inputs = mutableMapOf("MESSAGE" to message.toScratchInput()))
    if (secs != null) block.inputs["SECS"] = secs.toScratchInput()
    gen.appendBlock(block)
}

fun SpriteContext.thinkForSecs(message: Any, secs: Any) {
    think(message, secs)
}

fun SpriteContext.changeEffect(effect: SpriteEffect, amount: Any) {
    val block = InternalBlock(gen = gen, opcode = "looks_changeeffectby", fields = mutableMapOf("EFFECT" to listOf(effect.value)), inputs = mutableMapOf("CHANGE" to amount.toScratchInput()))
    gen.appendBlock(block)
}

fun SpriteContext.setEffect(effect: SpriteEffect, value: Any) {
    val block = InternalBlock(gen = gen, opcode = "looks_seteffectto", fields = mutableMapOf("EFFECT" to listOf(effect.value)), inputs = mutableMapOf("VALUE" to value.toScratchInput()))
    gen.appendBlock(block)
}

fun SpriteContext.clearEffects() {
    val block = InternalBlock(gen = gen, opcode = "looks_cleargraphiceffects")
    gen.appendBlock(block)
}

fun SpriteContext.show() {
    val block = InternalBlock(gen = gen, opcode = "looks_show")
    gen.appendBlock(block)
}

fun SpriteContext.hide() {
    val block = InternalBlock(gen = gen, opcode = "looks_hide")
    gen.appendBlock(block)
}

fun SpriteContext.toFront() {
    val block = InternalBlock(gen = gen, opcode = "looks_gotofrontback", fields = mutableMapOf("FRONT_BACK" to listOf("front")))
    gen.appendBlock(block)
}

fun SpriteContext.toBack() {
    val block = InternalBlock(gen = gen, opcode = "looks_gotofrontback", fields = mutableMapOf("FRONT_BACK" to listOf("back")))
    gen.appendBlock(block)
}

fun SpriteContext.forward(layers: Any) {
    val block = InternalBlock(gen = gen, opcode = "looks_goforwardbackwardlayers", fields = mutableMapOf("FORWARD_BACKWARD" to listOf("forward")), inputs = mutableMapOf("NUM" to layers.toScratchInput()))
    gen.appendBlock(block)
}

fun SpriteContext.backward(layers: Any) {
    val block = InternalBlock(gen = gen, opcode = "looks_goforwardbackwardlayers", fields = mutableMapOf("FORWARD_BACKWARD" to listOf("backward")), inputs = mutableMapOf("NUM" to layers.toScratchInput()))
    gen.appendBlock(block)
}
