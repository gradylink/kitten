package link.grady.kitten

fun SpriteContext.onGreenFlag(cb: () -> Unit) {
    val hat = InternalBlock(gen = gen, opcode = "event_whenflagclicked")
    hat.next = gen.captureStack(cb)
    gen.appendToCurrentStack(hat)
}