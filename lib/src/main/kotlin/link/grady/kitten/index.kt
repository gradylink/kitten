package link.grady.kitten

import java.util.UUID
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.add
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.DigestInputStream
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.math.cos

fun genId(): String = UUID.randomUUID().toString()

enum class RotationStyle(val value: String) {
    ALL_AROUND("all around"),
    DONT_ROTATE("don't rotate"),
    LEFT_RIGHT("left-right")
}

@Serializable
sealed class ScratchInput {
    @Serializable
    data class String(val value: kotlin.String) : ScratchInput()

    @Serializable
    data class Number(val value: kotlin.Number) : ScratchInput()

    @Serializable
    data class Block(val block: InternalBlock) : ScratchInput()

    @Serializable
    data class Broadcast(val broadcastName: kotlin.String, val broadcastId: kotlin.String) : ScratchInput()
}

fun Any.toScratchInput(): ScratchInput {
    return when (this) {
        is ScratchInput -> this
        is InternalBlock -> ScratchInput.Block(this)
        is Variable -> ScratchInput.Block(this.toBlock())
        is Number -> ScratchInput.Number(this)
        is Boolean -> if (this) ScratchInput.Block(InternalBlock(opcode = "operator_not")) else ScratchInput.Block(InternalBlock(opcode = "operator_not", inputs = mutableMapOf("OPERAND" to InternalBlock(opcode = "operator_not").toScratchInput())))
        else -> ScratchInput.String(this.toString())
    }
}

val booleanBlocks = listOf(
    "operator_not",
    "operator_equals",
    "operator_and",
    "operator_lt",
    "operator_or",
    "operator_gt",
    "operator_contains",
    "sensing_keypressed",
    "sensing_touchingobject",
    "sensing_touchingcolor",
    "sensing_coloristouchingcolor",
    "data_listcontainsitem"
)

fun Any.toBooleanScratchInput(): ScratchInput {
    return when (this) {
        is ScratchInput -> this
        is InternalBlock -> {
            if (booleanBlocks.contains(opcode)) ScratchInput.Block(this)
            else ScratchInput.Block(InternalBlock(gen = gen, opcode = "operator_and", inputs = mutableMapOf(
                "OPERAND1" to InternalBlock(gen = gen, opcode = "operator_not", inputs = mutableMapOf(
                    "OPERAND" to InternalBlock(gen = gen, opcode = "operator_equals", inputs = mutableMapOf(
                        "OPERAND1" to this.toScratchInput(),
                        "OPERAND2" to "".toScratchInput()
                    )).toBooleanScratchInput()
                )).toBooleanScratchInput(),
                "OPERAND2" to InternalBlock(gen = gen, opcode = "operator_gt", inputs = mutableMapOf(
                    "OPERAND1" to this.toScratchInput(),
                    "OPERAND2" to 0.toScratchInput()
                )).toBooleanScratchInput()
            )))
        }
        is Variable -> this.toBlock().toBooleanScratchInput()
        is Number -> InternalBlock(opcode = "operator_gt", inputs = mutableMapOf(
            "OPERAND1" to this.toScratchInput(),
            "OPERAND2" to 0.toScratchInput()
        )).toBooleanScratchInput()
        is Boolean -> if (this) ScratchInput.Block(InternalBlock(opcode = "operator_not")) else ScratchInput.Block(InternalBlock(opcode = "operator_not", inputs = mutableMapOf("OPERAND" to InternalBlock(opcode = "operator_not").toScratchInput())))
        else -> InternalBlock(opcode = "operator_not", inputs = mutableMapOf(
            "OPERAND" to InternalBlock(opcode = "operator_equals", inputs = mutableMapOf(
                "OPERAND1" to this.toString().toScratchInput(),
                "OPERAND2" to "".toScratchInput()
            )).toBooleanScratchInput()
        )).toBooleanScratchInput()
    }
}

@Serializable
data class InternalBlock(
    val gen: Generator? = null,
    val id: String = genId(),
    val opcode: String,
    val inputs: MutableMap<String, ScratchInput> = mutableMapOf(),
    val fields: MutableMap<String, List<String>> = mutableMapOf(),
    var next: InternalBlock? = null,
    var substack: InternalBlock? = null,
    var substack2: InternalBlock? = null
)

val Any.length: Any
    get() {
        if (this !is InternalBlock) {
            if (this is String) return this.length
            throw Exception("Cannot use .length on this type.")
        }
        return InternalBlock(gen = gen, opcode = "operator_length", inputs = mutableMapOf("STRING" to this.toScratchInput()))
    }

fun Any.contains(value: Any): Any {
    if (this !is InternalBlock) throw Exception("Cannot use .contains on this type.")
    return InternalBlock(gen = gen, opcode = "operator_contains", inputs = mutableMapOf("STRING1" to this.toScratchInput(), "STRING2" to value.toScratchInput()))
}

operator fun Any.rem(other: Any): Any {
    if (this !is InternalBlock) return when {
        this is Number && other is Number -> this.toDouble() % other.toDouble()
        this is Number && other is InternalBlock -> other % this
        else -> throw UnsupportedOperationException("Remainder not supported")
    }
    return InternalBlock(
        gen = gen,
        opcode = "operator_mod",
        inputs = mutableMapOf(
            "NUM1" to ScratchInput.Block(this),
            "NUM2" to other.toScratchInput()
        )
    )
}

operator fun Any.plus(other: Any): Any {
    if (this !is InternalBlock) return when {
        this is Number && other is Number -> this.toDouble() + other.toDouble()
        this is Number && other is InternalBlock -> other + this
        else -> throw UnsupportedOperationException("Addition not supported")
    }
    return InternalBlock(
        gen = gen,
        opcode = "operator_add",
        inputs = mutableMapOf(
            "NUM1" to ScratchInput.Block(this),
            "NUM2" to other.toScratchInput()
        )
    )
}

operator fun Any.minus(other: Any): Any {
    if (this !is InternalBlock) return when {
        this is Number && other is Number -> this.toDouble() - other.toDouble()
        this is Number && other is InternalBlock -> InternalBlock(
            gen = other.gen,
            opcode = "operator_subtract",
            inputs = mutableMapOf(
                "NUM1" to this.toScratchInput(),
                "NUM2" to other.toScratchInput()
            )
        )
        else -> throw UnsupportedOperationException("Subtraction not supported")
    }
    return InternalBlock(
        gen = gen,
        opcode = "operator_subtract",
        inputs = mutableMapOf(
            "NUM1" to ScratchInput.Block(this),
            "NUM2" to other.toScratchInput()
        )
    )
}

operator fun Any.times(other: Any): Any {
    if (this !is InternalBlock) return when {
        this is Number && other is Number -> this.toDouble() * other.toDouble()
        this is Number && other is InternalBlock -> other * this
        else -> throw UnsupportedOperationException("Multiplication not supported")
    }
    return InternalBlock(
        gen = gen,
        opcode = "operator_multiply",
        inputs = mutableMapOf(
            "NUM1" to ScratchInput.Block(this),
            "NUM2" to other.toScratchInput()
        )
    )
}

operator fun Any.div(other: Any): Any {
    if (this !is InternalBlock) return when {
        this is Number && other is Number -> this.toDouble() / other.toDouble()
        this is Number && other is InternalBlock -> InternalBlock(
            gen = other.gen,
            opcode = "operator_divide",
            inputs = mutableMapOf(
                "NUM1" to this.toScratchInput(),
                "NUM2" to other.toScratchInput()
            )
        )
        else -> throw UnsupportedOperationException("Division not supported")
    }
    return InternalBlock(
        gen = gen,
        opcode = "operator_divide",
        inputs = mutableMapOf(
            "NUM1" to ScratchInput.Block(this),
            "NUM2" to other.toScratchInput()
        )
    )
}

operator fun Any.unaryMinus(): Any {
    if (this !is InternalBlock) return when {
        this is Number -> -this.toDouble()
        else -> throw UnsupportedOperationException("Division not supported")
    }
    return InternalBlock(
        gen = gen,
        opcode = "operator_subtract",
        inputs = mutableMapOf(
            "NUM1" to "".toScratchInput(),
            "NUM2" to this.toScratchInput()
        )
    )
}

// TODO: reimplement
/* operator fun Any.inc() {
    if (this !is InternalBlock) throw Exception("Invalid type for ++.")
    return assign(plus(1))
}

operator fun Any.dec() {
    if (this !is InternalBlock) throw Exception("Invalid type for --.")
    return assign(minus(1))
} */

operator fun Any.get(index: Any): Any {
    if (index !is InternalBlock && index !is Number) return this[index]
    var scratchIndex: ScratchInput = ScratchInput.Number(0)
    if (index is InternalBlock) scratchIndex = (index + 1).toScratchInput()
    if (index is Int) scratchIndex = (index + 1.0).toScratchInput()
    if (index is Float) scratchIndex = (index + 1.0).toScratchInput()
    if (index is Double) scratchIndex = (index + 1.0).toScratchInput()
    return InternalBlock(
        gen = (this as InternalBlock).gen,
        opcode = "operator_letter_of",
        inputs = mutableMapOf("LETTER" to scratchIndex, "STRING" to this.toScratchInput())
    )
}

operator fun Any.rangeTo(other: Any): Any {
    if (this !is InternalBlock) return when {
        this is Number && other is Number -> this.toDouble() .. other.toDouble()
        else -> throw UnsupportedOperationException("Range not supported")
    }
    return InternalBlock(
        gen = gen,
        opcode = "operator_join",
        inputs = mutableMapOf("STRING1" to this.toScratchInput(), "STRING2" to other.toScratchInput())
    )
}

operator fun Any.not(): Any {
    if (this !is InternalBlock) return when {
        this is Boolean -> !this
        else -> throw UnsupportedOperationException("Not not supported")
    }
    return InternalBlock(
        gen = gen,
        opcode = "operator_not",
        inputs = mutableMapOf("OPERAND" to this.toBooleanScratchInput())
    )
}

infix fun Any.and(other: Any): Any {
    if (this is InternalBlock) return InternalBlock(
        gen = gen,
        opcode = "operator_and",
        inputs = mutableMapOf("OPERAND1" to this.toBooleanScratchInput(), "OPERAND2" to other.toBooleanScratchInput())
    )
    if (other is InternalBlock) return InternalBlock(
        gen = other.gen,
        opcode = "operator_and",
        inputs = mutableMapOf("OPERAND1" to this.toBooleanScratchInput(), "OPERAND2" to other.toBooleanScratchInput())
    )
    if (this !is Boolean || other !is Boolean) return false
    return this && other
}

infix fun Any.or(other: Any): Any {
    if (this is InternalBlock) return InternalBlock(
        gen = gen,
        opcode = "operator_or",
        inputs = mutableMapOf("OPERAND1" to this.toBooleanScratchInput(), "OPERAND2" to other.toBooleanScratchInput())
    )
    if (other is InternalBlock) return InternalBlock(
        gen = other.gen,
        opcode = "operator_or",
        inputs = mutableMapOf("OPERAND1" to this.toBooleanScratchInput(), "OPERAND2" to other.toBooleanScratchInput())
    )
    if (this !is Boolean || other !is Boolean) return false
    return this || other
}

infix fun Any.equals(other: Any): Any {
    if (this is InternalBlock) return InternalBlock(
        gen = gen,
        opcode = "operator_equals",
        inputs = mutableMapOf("OPERAND1" to this.toScratchInput(), "OPERAND2" to other.toScratchInput())
    )
    if (other is InternalBlock) return InternalBlock(
        gen = other.gen,
        opcode = "operator_equals",
        inputs = mutableMapOf("OPERAND1" to this.toScratchInput(), "OPERAND2" to other.toScratchInput())
    )
    return this == other
}

infix fun Any.greaterThan(other: Any): Any {
    if (this is InternalBlock) return InternalBlock(
        gen = gen,
        opcode = "operator_gt",
        inputs = mutableMapOf("OPERAND1" to this.toScratchInput(), "OPERAND2" to other.toScratchInput())
    )
    if (other is InternalBlock) return InternalBlock(
        gen = other.gen,
        opcode = "operator_gt",
        inputs = mutableMapOf("OPERAND1" to this.toScratchInput(), "OPERAND2" to other.toScratchInput())
    )
    if (this !is Comparable<*>) return false
    return try {
        (this as Comparable<Any>) > other
    } catch (e: ClassCastException) {
        false
    }
}
infix fun Any.gt(other: Any) = greaterThan(other)

infix fun Any.lessThan(other: Any): Any {
    if (this is InternalBlock) return InternalBlock(
        gen = gen,
        opcode = "operator_lt",
        inputs = mutableMapOf("OPERAND1" to this.toScratchInput(), "OPERAND2" to other.toScratchInput())
    )
    if (other is InternalBlock) return InternalBlock(
        gen = other.gen,
        opcode = "operator_lt",
        inputs = mutableMapOf("OPERAND1" to this.toScratchInput(), "OPERAND2" to other.toScratchInput())
    )
    if (this !is Comparable<*>) return false
    return try {
        (this as Comparable<Any>) < other
    } catch (e: ClassCastException) {
        false
    }
}
infix fun Any.lt(other: Any) = lessThan(other)

@Serializable
data class InternalSprite(
    val name: String,
    val isStage: Boolean,
    var costumes: List<String>,
    val blocks: MutableList<InternalBlock> = mutableListOf(),
    val variables: MutableMap<String, Variable> = mutableMapOf(),
    val broadcasts: MutableMap<String, String> = mutableMapOf(),
    val options: SpriteOptions
)

@Serializable
data class SpriteOptions(
    val costume: Int = 0,
    val x: Double = 0.0,
    val y: Double = 0.0,
    val size: Int = 100,
    val direction: Int = 90,
    val visible: Boolean = true,
    val draggable: Boolean = false,
    val rotationStyle: RotationStyle = RotationStyle.ALL_AROUND,
    val layer: Int = 1
)

data class Sprite(
    val name: String,
    val isStage: Boolean
    // I think I'm going to use this for the sensing of block
)

class Variable (
    val gen: Generator,
    val name: String,
    val defaultValue: Any,
    val id: String = genId()
) {
    var value: Any
        get() = this.toBlock()
        set(newVal) {
            gen.setVariable(this, newVal)
        }

    fun show() {
        gen.showVariable(this)
    }

    fun hide() {
        gen.hideVariable(this)
    }

    fun toBlock() = InternalBlock(
        gen = gen,
        opcode = "data_variable",
        fields = mutableMapOf("VARIABLE" to listOf(name, id))
    )
}

class SpriteContext(val gen: Generator, val sprite: Sprite) {
    fun variable(name: String, defaultValue: Any): Variable {
        return gen.variable(name, defaultValue)
    }
}

class Generator {
    private val sprites = mutableListOf(
        InternalSprite(
            name = "Stage",
            isStage = true,
            costumes = mutableListOf(),
            options = SpriteOptions()
        )
    )
    private var currentSprite: InternalSprite? = null
    private var currentStack = mutableListOf<InternalBlock>()
    private val globalVariables = mutableMapOf<String, Variable>()

    fun stage(costumes: List<String>, cb: SpriteContext.() -> Unit): Sprite {
        this.currentSprite = sprites.first { it.isStage }
        this.currentSprite?.costumes = costumes.toMutableList()
        this.currentStack = this.currentSprite!!.blocks;
        val context = SpriteContext(this, Sprite("Stage", true))
        context.cb()

        return Sprite("Stage", true)
    }

    fun sprite(name: String, costumes: List<String>, options: SpriteOptions = SpriteOptions(), cb: SpriteContext.() -> Unit): Sprite {
        // TODO: Check if in existing sprite
        val sprite = InternalSprite(name = name, isStage = false, costumes = costumes, options = options)
        sprites.add(sprite)

        this.currentSprite = sprite
        currentStack = sprite.blocks

        val context = SpriteContext(this, Sprite(name, false))
        context.cb()

        return Sprite(name, false)
    }

    fun variable(name: String, defaultValue: Any): Variable {
        val v = Variable(this, name, defaultValue)

        if (currentSprite != null) {
            currentSprite!!.variables[v.id] = v
        } else {
            globalVariables[v.id] = v
        }

        return v
    }

    fun setVariable(v: Variable, value: Any) {
        appendBlock(InternalBlock(
            gen = this,
            opcode = "data_setvariableto",
            fields = mutableMapOf("VARIABLE" to listOf(v.name, v.id)),
            inputs = mutableMapOf("VALUE" to value.toScratchInput())
        ))
    }

    fun showVariable(v: Variable) {
        appendBlock(InternalBlock(
            gen = this,
            opcode = "data_showvariable",
            fields = mutableMapOf("VARIABLE" to listOf(v.name, v.id))
        ))
    }

    fun hideVariable(v: Variable) {
        appendBlock(InternalBlock(
            gen = this,
            opcode = "data_hidevariable",
            fields = mutableMapOf("VARIABLE" to listOf(v.name, v.id))
        ))
    }

    fun getBroadcastId(name: String): String {
        if (!currentSprite!!.broadcasts.containsKey(name)) {
            currentSprite!!.broadcasts[name] = genId()
        }
        return currentSprite!!.broadcasts[name]!!;
    }

    fun appendBlock(block: InternalBlock, topLevel: Boolean = false) {
        if (currentStack.isNotEmpty() && !topLevel) {
            currentStack.last().next = block
        }
        currentStack.add(block)
    }

    fun captureStack(cb: () -> Unit): InternalBlock? {
        val previousStack = currentStack
        val newStack = mutableListOf<InternalBlock>()
        currentStack = newStack

        cb()

        currentStack = previousStack
        return newStack.firstOrNull()
    }

    private data class OptimizationRule(
        val getterOpcode: String,
        val setterOpcode: String,
        val changerOpcode: String,
        val setterInput: String,
        val changerInput: String
    )
    private val optimizationRules = listOf(
        OptimizationRule("data_variable", "data_setvariableto", "data_changevariableby", "VALUE", "VALUE"),
        OptimizationRule("motion_xposition", "motion_setx", "motion_changexby", "X", "DX"),
        OptimizationRule("motion_yposition", "motion_sety", "motion_changeyby", "Y", "DY"),
        OptimizationRule("looks_size", "looks_setsizeto", "looks_changesizeby", "SIZE", "CHANGE")
    )

    private fun preprocessBlock(block: InternalBlock?): InternalBlock? {
        if (block == null) return null

        block.next = preprocessBlock(block.next)
        block.substack = preprocessBlock(block.substack)
        block.substack2 = preprocessBlock(block.substack2)

        block.inputs.forEach { (key, input) ->
            if (input is ScratchInput.Block) {
                block.inputs[key] = ScratchInput.Block(preprocessBlock(input.block)!!)
            }
        }

        for (rule in optimizationRules) {
            if (block.opcode != rule.setterOpcode) continue

            val setterValue = block.inputs[rule.setterInput]

            if (setterValue !is ScratchInput.Block || setterValue.block.opcode != "operator_add") continue;

            val addBlock = setterValue.block
            val num1 = addBlock.inputs["NUM1"]
            val num2 = addBlock.inputs["NUM2"]

            if (num1 !is ScratchInput.Block || num1.block.opcode != rule.getterOpcode) continue;

            if (rule.getterOpcode == "data_variable") {
                val varInAdd = num1.block.fields["VARIABLE"]?.get(0)
                val varInSet = block.fields["VARIABLE"]?.get(0)
                if (varInAdd != varInSet) continue
            }

            return InternalBlock(
                gen = block.gen,
                opcode = rule.changerOpcode,
                fields = block.fields.toMutableMap(),
                inputs = mutableMapOf(rule.changerInput to (num2 ?: "".toScratchInput())),
                next = block.next
            )
        }

        return block
    }

    fun preprocessAll(rootBlocks: MutableList<InternalBlock>): List<InternalBlock> {
        return rootBlocks.mapNotNull { preprocessBlock(it) }
    }

    private fun flattenBlocks(rootBlocks: List<InternalBlock>): Map<String, JsonElement> {
        val flatMap = mutableMapOf<String, JsonElement>()

        fun walk(block: InternalBlock, parentId: String? = null, isTopLevel: Boolean = false) {
            val id = block.id

            flatMap[id] = JsonObject(buildMap {
                put("opcode", JsonPrimitive(block.opcode))
                put("next", JsonPrimitive(block.next?.id))
                put("parent", JsonPrimitive(parentId))

                val scratchInputs = block.inputs.mapValues { (_, input) ->
                    when (input) {
                        is ScratchInput.String -> {
                            JsonArray(listOf(
                                JsonPrimitive(1),
                                JsonArray(listOf(JsonPrimitive(10), JsonPrimitive(input.value)))
                            ))
                        }

                        is ScratchInput.Number -> {
                            JsonArray(listOf(
                                JsonPrimitive(1),
                                JsonArray(listOf(JsonPrimitive(4), JsonPrimitive(input.value)))
                            ))
                        }

                        is ScratchInput.Broadcast -> {
                            JsonArray(listOf(
                                JsonPrimitive(1),
                                JsonArray(listOf(JsonPrimitive(11), JsonPrimitive(input.broadcastName), JsonPrimitive(input.broadcastId)))
                            ))
                        }

                        is ScratchInput.Block -> {
                            walk(input.block, id)
                            JsonArray(listOf(
                                JsonPrimitive(3),
                                JsonPrimitive(input.block.id),
                                JsonArray(listOf(JsonPrimitive(10), JsonPrimitive("")))
                            ))
                        }
                    }
                }.toMutableMap()

                block.substack?.let {
                    walk(it, id)
                    scratchInputs["SUBSTACK"] = JsonArray(listOf(
                        JsonPrimitive(2),
                        JsonPrimitive(it.id)
                    ))
                }

                block.substack2?.let {
                    walk(it, id)
                    scratchInputs["SUBSTACK2"] = JsonArray(listOf(
                        JsonPrimitive(2),
                        JsonPrimitive(it.id)
                    ))
                }

                put("inputs", JsonObject(scratchInputs))

                put("fields", JsonObject(block.fields.mapValues { JsonArray(it.value.map { f -> JsonPrimitive(f) }) }))
                put("shadow", JsonPrimitive(false))
                put("topLevel", JsonPrimitive(isTopLevel))
            })

            block.next?.let {
                walk(it, parentId, false)
            }
        }

        rootBlocks.forEach { walk(it, null, true) }
        return flatMap
    }

    private fun md5sum(path: String): String {
        val md = MessageDigest.getInstance("MD5")

        FileInputStream(path).use { fis ->
            DigestInputStream(fis, md).use { dis ->
                val buffer = ByteArray(8192)
                while (dis.read(buffer) != -1) {}
            }
        }

        return md.digest().joinToString("") { "%02x".format(it) }
    }

    fun toJson(): String {
        val json = buildJsonObject {
            putJsonArray("targets") {
                sprites.forEach { sprite ->
                    addJsonObject {
                        put("isStage", sprite.isStage)
                        put("name", sprite.name)
                        put("variables", buildJsonObject {
                            sprite.variables.forEach { (id, v) ->
                                putJsonArray(id) {
                                    add(v.name)
                                    add(v.defaultValue.toString())
                                }
                            }
                        })
                        putJsonObject("lists") {}
                        put("blocks", JsonObject(flattenBlocks(preprocessAll(sprite.blocks))))
                        putJsonArray("costumes") {
                            sprite.costumes.forEach { costume ->
                                addJsonObject {
                                    val file = File(costume)
                                    val assetId = md5sum(costume)

                                    put("name", file.nameWithoutExtension)
                                    put("dataFormat", file.extension)
                                    put("assetId", assetId)
                                    put("md5ext", assetId + "." + file.extension)
                                }
                            }
                        }
                        putJsonArray("sounds") {}
                        putJsonObject("broadcasts") {
                            sprite.broadcasts.forEach { (name, id) -> put(id, name) }
                        }
                        putJsonObject("comments") {}
                        put("currentCostume", sprite.options.costume)
                        put("volume", 100)

                        if (!sprite.isStage) {
                            put("visible", sprite.options.visible)
                            put("x", sprite.options.x)
                            put("y", sprite.options.y)
                            put("size", sprite.options.size)
                            put("direction", sprite.options.direction)
                            put("draggable", sprite.options.draggable)
                            put("rotationStyle", sprite.options.rotationStyle.value)
                            put("layerOrder", sprite.options.layer)
                        } else {
                            // TODO: make customizable
                            put("tempo", 60)
                            put("videoTransparency", 50)
                            put("videoState", "on")
                            put("textToSpeechLanguage", JsonNull)
                            put("layerOrder", 0)
                        }
                    }
                }
            }
            put("meta", buildJsonObject { put("semver", "3.0.0") })
        }

        val format = Json { prettyPrint = true }
        return format.encodeToString(json)
    }

    fun toSB3(path: String) {
        ZipOutputStream(FileOutputStream(File(path))).use { zip ->
            zip.putNextEntry(ZipEntry("project.json"))
            zip.write(toJson().toByteArray())
            zip.closeEntry()

            val doneCostumes = mutableSetOf<String>()
            sprites.forEach { sprite ->
                sprite.costumes.forEach { costume ->
                    val file = File(costume)
                    val assetId = md5sum(costume)

                    if (doneCostumes.contains(assetId)) return

                    zip.putNextEntry(ZipEntry(assetId + "." + file.extension))
                    file.inputStream().copyTo(zip)
                    zip.closeEntry()

                    doneCostumes.add(assetId)
                }
            }
        }
    }
}
