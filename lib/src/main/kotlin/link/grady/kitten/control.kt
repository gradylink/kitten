package link.grady.kitten

fun SpriteContext.wait(secs: Any) {
    val block = InternalBlock(gen = gen, opcode = "control_wait", inputs = mutableMapOf("DURATION" to secs.toScratchInput()))
    gen.appendBlock(block)
}

fun SpriteContext.repeat(times: Any, cb: () -> Unit) {
    val block = InternalBlock(gen = gen, opcode = "control_repeat", inputs = mutableMapOf("TIMES" to times.toScratchInput()))
    block.substack = gen.captureStack(cb)
    gen.appendBlock(block)
}

fun SpriteContext.forever(cb: () -> Unit) {
    val block = InternalBlock(gen = gen, opcode = "control_forever")
    block.substack = gen.captureStack(cb)
    gen.appendBlock(block)
}

fun SpriteContext.ifThen(condition: Any, cb: () -> Unit) {
    val block = InternalBlock(gen = gen, opcode = "control_if", inputs = mutableMapOf("CONDITION" to condition.toBooleanScratchInput()))
    block.substack = gen.captureStack(cb)
    gen.appendBlock(block)
}

fun SpriteContext.ifThenElse(condition: Any, thenBranch: () -> Unit, elseBranch: () -> Unit) {
    val block = InternalBlock(gen = gen, opcode = "control_if_else", inputs = mutableMapOf("CONDITION" to condition.toBooleanScratchInput()))
    block.substack = gen.captureStack(thenBranch)
    block.substack2 = gen.captureStack(elseBranch)
    gen.appendBlock(block)
}

fun SpriteContext.waitUnti(condition: Any) {
    val block = InternalBlock(gen = gen, opcode = "control_wait_until", inputs = mutableMapOf("CONDITION" to condition.toBooleanScratchInput()))
    gen.appendBlock(block)
}

fun SpriteContext.repeatUntil(condition: Any, cb: () -> Unit) {
    val block = InternalBlock(gen = gen, opcode = "control_repeat_until", inputs = mutableMapOf("CONDITION" to condition.toBooleanScratchInput()))
    block.substack = gen.captureStack(cb)
    gen.appendBlock(block)
}

fun SpriteContext.stopAll() {
    val block = InternalBlock(gen = gen, opcode = "control_stop", fields = mutableMapOf("STOP_OPTION" to listOf("all")))
    gen.appendBlock(block)
}

fun SpriteContext.stopStack() {
    val block = InternalBlock(gen = gen, opcode = "control_stop", fields = mutableMapOf("STOP_OPTION" to listOf("this script")))
    gen.appendBlock(block)
}

fun SpriteContext.stopOtherStacksInSprite() {
    val block = InternalBlock(gen = gen, opcode = "control_stop", fields = mutableMapOf("STOP_OPTION" to listOf("other scripts in sprite")))
    gen.appendBlock(block)
}

fun SpriteContext.onCloneCreated(cb: () -> Unit) {
    val block = InternalBlock(gen = gen, opcode = "control_start_as_clone")
    block.next = gen.captureStack(cb)
    gen.appendBlock(block)
}

fun SpriteContext.createCloneOf(target: ScratchSprite) {
    val block = InternalBlock(gen = gen, opcode = "control_create_clone_of")
    if (target.name == this.sprite.name) {
        block.inputs["CLONE_OPTION"] = "_myself_".toScratchInput()
    } else {
        block.inputs["CLONE_OPTION"] = target.name.toScratchInput()
    }
    gen.appendBlock(block)
}

fun SpriteContext.createClone() {
    if (this.sprite !is ScratchSprite) return
    createCloneOf(sprite)
}

fun SpriteContext.deleteClone() {
    val block = InternalBlock(gen = gen, opcode = "control_delete_this_clone")
    gen.appendBlock(block)
}