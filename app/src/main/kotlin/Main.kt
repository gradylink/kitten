import link.grady.kitten.*

fun main() {
    val gen = Generator()

    gen.sprite("Example Sprite", listOf("example.png")) {
        val score = variable("score", 0)

        onGreenFlag {
            score.show()
            score.value += 50
            x += 5
            x -= score.value

            size *= 2
            y = 200
            y /= 50
        }
    }

    gen.toSB3("example.sb3")
}