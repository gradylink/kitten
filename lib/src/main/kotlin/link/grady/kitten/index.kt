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
        else -> ScratchInput.String(this.toString())
    }
}

@Serializable
data class InternalBlock(
    val gen: Generator,
    val id: String = genId(),
    val opcode: String,
    val inputs: MutableMap<String, ScratchInput> = mutableMapOf(),
    val fields: MutableMap<String, List<String>> = mutableMapOf(),
    var next: InternalBlock? = null,
    var substack: InternalBlock? = null,
    var substack2: InternalBlock? = null
) {
    operator fun plus(other: Any): Any {
        return InternalBlock(
            gen = gen,
            opcode = "operator_add",
            inputs = mutableMapOf(
                "NUM1" to ScratchInput.Block(this),
                "NUM2" to other.toScratchInput()
            )
        )
    }

    operator fun minus(other: Any): Any {
        return InternalBlock(
            gen = gen,
            opcode = "operator_subtract",
            inputs = mutableMapOf(
                "NUM1" to ScratchInput.Block(this),
                "NUM2" to other.toScratchInput()
            )
        )
    }

    operator fun times(other: Any): Any {
        return InternalBlock(
            gen = gen,
            opcode = "operator_multiply",
            inputs = mutableMapOf(
                "NUM1" to ScratchInput.Block(this),
                "NUM2" to other.toScratchInput()
            )
        )
    }

    operator fun div(other: Any): Any {
        return InternalBlock(
            gen = gen,
            opcode = "operator_divide",
            inputs = mutableMapOf(
                "NUM1" to ScratchInput.Block(this),
                "NUM2" to other.toScratchInput()
            )
        )
    }
    operator fun unaryMinus(): Any {
        return InternalBlock(
            gen = gen,
            opcode = "operator_subtract",
            inputs = mutableMapOf(
                "NUM1" to "".toScratchInput(),
                "NUM2" to this.toScratchInput()
            )
        )
    }

}

operator fun Any.plusAssign(value: Any) {
    if (this !is InternalBlock) throw Exception("Invalid type for left side of +=.")

    if (this.opcode == "looks_costumenumbername") {
        if (this.inputs["NUMBER_NAME"] == "name".toScratchInput()) throw Exception("Cannot /= on this block")

        when (value) {
            1 -> {
                val block = InternalBlock(
                    gen = gen,
                    opcode = "looks_nextcostume"
                )
                gen.appendBlock(block)
            }
            -1 -> {
                val block = InternalBlock(
                    gen = gen,
                    opcode = "looks_previouscostume"
                )
                gen.appendBlock(block)
            }
            else -> {
                val block = InternalBlock(
                    gen = gen,
                    opcode = "looks_switchcostumeto",
                    inputs = mutableMapOf("COSTUME" to (this + value).toScratchInput())
                )
                gen.appendBlock(block)
            }
        }

        return
    }

    val opcode = when(this.opcode) {
        "motion_xposition" -> "motion_changexby"
        "motion_yposition" -> "motion_changeyby"
        "data_variable" -> "data_changevariableby"
        "looks_size" -> "looks_changesizeby"
        "motion_direction" -> "motion_pointindirection"
        else -> throw Exception("Cannot += on this block")
    }
    val inputName = when(this.opcode) {
        "motion_xposition" -> "DX"
        "motion_yposition" -> "DY"
        "data_variable" -> "VALUE"
        "looks_size" -> "CHANGE"
        "motion_direction" -> "DIRECTION"
        else -> throw Exception("Cannot += on this block")
    }

    val block = InternalBlock(
        gen = gen,
        opcode = opcode,
        inputs = mutableMapOf(inputName to value.toScratchInput())
    )
    if (this.opcode == "data_variable") block.fields["VARIABLE"] = this.fields["VARIABLE"]!!
    gen.appendBlock(block)
}
operator fun Any.inc() {
    if (this !is InternalBlock) throw Exception("Invalid type for ++.")
    return plusAssign(1)
}
operator fun Any.minusAssign(value: Any) {
    if (this !is InternalBlock) throw Exception("Invalid type for left side of -=.")
    // Uhhh using || or Number here doesn't work fsr...
    when (value) {
        is InternalBlock -> plusAssign(-value)
        is Double -> plusAssign(-value)
        is Int -> plusAssign(-value)
        is Float -> plusAssign(-value)
        else -> throw Exception("Invalid type for right side of -=.")
    };
}
operator fun Any.dec() {
    if (this !is InternalBlock) throw Exception("Invalid type for ++.")
    return minusAssign(1)
}
operator fun Any.timesAssign(value: Any) {
    if (this !is InternalBlock) throw Exception("Invalid type for left side of *=.")

    if (this.opcode == "looks_costumenumbername" && this.inputs["NUMBER_NAME"] == "name".toScratchInput()) throw Exception("Cannot /= on this block")

    val opcode = when(this.opcode) {
        "motion_xposition" -> "motion_setx"
        "motion_yposition" -> "motion_sety"
        "data_variable" -> "data_setvariableto"
        "looks_size" -> "looks_setsizeto"
        "motion_direction" -> "motion_pointindirection"
        "looks_costumenumbername" -> "looks_switchcostumeto"
        else -> throw Exception("Cannot *= on this block")
    }
    val inputName = when(this.opcode) {
        "motion_xposition" -> "X"
        "motion_yposition" -> "Y"
        "data_variable" -> "VALUE"
        "looks_size" -> "SIZE"
        "motion_direction" -> "DIRECTION"
        "looks_costumenumbername" -> "COSTUME"
        else -> throw Exception("Cannot *= on this block")
    }

    val block = InternalBlock(
        gen = gen,
        opcode = opcode,
        inputs = mutableMapOf(inputName to (this * value).toScratchInput())
    )
    if (this.opcode == "data_variable") block.fields["VARIABLE"] = this.fields["VARIABLE"]!!
    gen.appendBlock(block);
}
operator fun Any.divAssign(value: Any) {
    if (this !is InternalBlock) throw Exception("Invalid type for left side of /=.")

    if (this.opcode == "looks_costumenumbername" && this.inputs["NUMBER_NAME"] == "name".toScratchInput()) throw Exception("Cannot /= on this block")

    val opcode = when(this.opcode) {
        "motion_xposition" -> "motion_setx"
        "motion_yposition" -> "motion_sety"
        "data_variable" -> "data_setvariableto"
        "looks_size" -> "looks_setsizeto"
        "motion_direction" -> "motion_pointindirection"
        "looks_costumenumbername" -> "looks_switchcostumeto"
        else -> throw Exception("Cannot /= on this block")
    }
    val inputName = when(this.opcode) {
        "motion_xposition" -> "X"
        "motion_yposition" -> "Y"
        "data_variable" -> "VALUE"
        "looks_size" -> "SIZE"
        "motion_direction" -> "DIRECTION"
        "looks_costumenumbername" -> "COSTUME"
        else -> throw Exception("Cannot /= on this block")
    }

    val block = InternalBlock(
        gen = gen,
        opcode = opcode,
        inputs = mutableMapOf(inputName to (this / value).toScratchInput())
    )
    if (this.opcode == "data_variable") block.fields["VARIABLE"] = this.fields["VARIABLE"]!!
    gen.appendBlock(block);
}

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
    var value: InternalBlock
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
                        put("blocks", JsonObject(flattenBlocks(sprite.blocks)))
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
