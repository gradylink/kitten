import link.grady.kitten.*

fun main() {
    val gen = Generator()

    gen.sprite("Example Sprite", listOf("example.png")) {
        val score = variable("score", 0)

        onGreenFlag {
            score.show()
            score.value += 1
        }
    }

    gen.toSB3("example.sb3")
}