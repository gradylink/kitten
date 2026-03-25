package link.grady.kitten

fun SpriteContext.onGreenFlag(cb: () -> Unit) {
    val hat = InternalBlock(gen = gen, opcode = "event_whenflagclicked")
    hat.next = gen.captureStack(cb)
    gen.appendBlock(hat, true)
}

fun SpriteContext.onKeyPress(key: String, cb: () -> Unit) {
    val hat = InternalBlock(gen = gen, opcode = "event_whenkeypressed", fields = mutableMapOf("KEY_OPTION" to listOf(key)))
    hat.next = gen.captureStack(cb)
    gen.appendBlock(hat, true)
}

fun SpriteContext.onClick(cb: () -> Unit) {
    val opcode = if(isStage) "event_whenstageclicked" else "event_whenthisspriteclicked"
    val hat = InternalBlock(gen = gen, opcode = opcode)
    hat.next = gen.captureStack(cb)
    gen.appendBlock(hat, true)
}

fun SpriteContext.onBackdropSwitchTo(backdrop: String, cb: () -> Unit) {
    val hat = InternalBlock(gen = gen, opcode = "event_whenbackdropswitchesto", fields = mutableMapOf("BACKDROP" to listOf(backdrop)))
    hat.next = gen.captureStack(cb)
    gen.appendBlock(hat, true)
}

fun SpriteContext.onLoudnessGreaterThan(loudness: Double, cb: () -> Unit) {
    val hat = InternalBlock(gen = gen, opcode = "event_whengreaterthan", fields = mutableMapOf("WHENGREATERTHANMENU" to listOf("loudness")), inputs = mutableMapOf("VALUE" to loudness.toScratchInput()))
    hat.next = gen.captureStack(cb)
    gen.appendBlock(hat, true)
}

fun SpriteContext.onTimerGreaterThan(amount: Double, cb: () -> Unit) {
    val hat = InternalBlock(gen = gen, opcode = "event_whengreaterthan", fields = mutableMapOf("WHENGREATERTHANMENU" to listOf("timer")), inputs = mutableMapOf("VALUE" to amount.toScratchInput()))
    hat.next = gen.captureStack(cb)
    gen.appendBlock(hat, true)
}

fun SpriteContext.onBroadcast(broadcast: String, cb: () -> Unit) {
    val hat = InternalBlock(gen = gen, opcode = "event_whenbroadcastreceived", fields = mutableMapOf("BROADCAST_OPTION" to listOf(broadcast, gen.getBroadcastId(broadcast))))
    hat.next = gen.captureStack(cb)
    gen.appendBlock(hat, true)
}

fun SpriteContext.broadcast(broadcast: String, wait: Boolean = false) {
    val block = InternalBlock(gen = gen, opcode = (if (wait) "event_broadcastandwait" else "event_broadcast"), inputs = mutableMapOf("BROADCAST_INPUT" to ScratchInput.Broadcast(broadcast, gen.getBroadcastId(broadcast))))
    gen.appendBlock(block)
}

fun SpriteContext.broadcastAndWait(broadcast: String) {
    this.broadcast(broadcast, true)
}