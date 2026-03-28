import link.grady.kitten.*

fun main() {
    val gen = Generator()

    val score = gen.variable("Score", 0)

    val stage = gen.stage(listOf("example.png")) {
        onClick {
            score.value -= 25
            broadcast("hi")
            ifThen(score.value) {
                repeatUntil((score.value % 2).contains("a")) {}
            }
            say(pow(4, 2))
            say(currentYear)
        }
    }

    gen.sprite("Example Sprite", listOf("example.png")) {
        onGreenFlag {
            score.show()
            setRotationStyle(RotationStyle.LEFT_RIGHT)
            say(((score.value.length + 1) + 2)[1] .. "hi")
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
                costumeNumber += 1
                forward(10)
            }
        }

        onClick {
            say(stage.backdropNumber)
            ifThen(touchingColor("#FF00FF")) {}
        }
    }

    gen.toSB3("example.sb3")
}
