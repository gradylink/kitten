import link.grady.kitten.*

fun main() {
    val gen = Generator()

    val score = gen.variable("Score", 0)

    gen.stage(listOf("example.png")) {
        onClick {
            score.value -= 25
            broadcast("hi")
        }
    }

    gen.sprite("Example Sprite", listOf("example.png")) {
        onGreenFlag {
            score.show()
            setRotationStyle(RotationStyle.LEFT_RIGHT)
        }

        onKeyPress("space") {
            score.value += 50
        }

        onKeyPress("up arrow") {
            y += 10
        }

        onKeyPress("down arrow") {
            y -= 10
        }

        onBroadcast("hi") {
            repeat(2) {
                costumeNumber++
                forward(10)
            }
        }
    }

    gen.toSB3("example.sb3")
}
