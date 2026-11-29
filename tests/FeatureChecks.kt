/* SPDX-License-Identifier: GPL-3.0-only */
package tp75.patches.zalo

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.*
import com.android.tools.smali.dexlib2.immutable.instruction.*
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference

private fun methodFixture(instructions: List<Instruction>, parameters: List<String> = emptyList(), static: Boolean = true) =
    MutableMethod(ImmutableMethod("Ltest;", "fixture", parameters.map { ImmutableMethodParameter(it, emptySet(), null) },
        "V", AccessFlags.PUBLIC.value or (if (static) AccessFlags.STATIC.value else 0), emptySet(), emptySet(),
        ImmutableMethodImplementation(8, instructions, emptyList(), emptyList())))

private data class Execution(val reachedOriginal: Boolean, val value: Int?, val callbacks: Int, val registers: IntArray)

/** Executes the injected instructions, stopping at the original body; no host/Android code is emulated. */
private fun executeGate(method: MutableMethod, original: Int, initial: IntArray = IntArray(8), replies: Map<String, Int>): Execution {
    val registers = initial.copyOf()
    val code = method.implementation!!.instructions.toList()
    var pc = 0
    var result = 0
    var callbacks = 0
    repeat(100) {
        if (pc == original) return Execution(true, null, callbacks, registers)
        val instruction = code[pc]
        fun target() = (instruction as BuilderOffsetInstruction).target.location.index
        fun register() = (instruction as OneRegisterInstruction).registerA
        when (instruction.opcode) {
            Opcode.NOP -> pc++
            Opcode.INVOKE_STATIC -> {
                val name = ((instruction as ReferenceInstruction).reference as MethodReference).name
                result = replies[name] ?: error("Unexpected invocation $name")
                pc++
            }
            Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_OBJECT -> { registers[register()] = result; pc++ }
            Opcode.IF_EQZ -> pc = if (registers[register()] == 0) target() else pc + 1
            Opcode.IF_NEZ -> pc = if (registers[register()] != 0) target() else pc + 1
            Opcode.IF_EQ, Opcode.IF_NE -> {
                val pair = instruction as TwoRegisterInstruction
                val equal = registers[pair.registerA] == registers[pair.registerB]
                pc = if (equal == (instruction.opcode == Opcode.IF_EQ)) target() else pc + 1
            }
            Opcode.CONST_4, Opcode.CONST_16 -> { registers[register()] = (instruction as NarrowLiteralInstruction).narrowLiteral; pc++ }
            Opcode.SGET_OBJECT -> {
                registers[register()] = ((instruction as ReferenceInstruction).reference as FieldReference).name.hashCode()
                pc++
            }
            Opcode.NEW_INSTANCE -> { registers[register()] = 1; pc++ }
            Opcode.INVOKE_DIRECT -> pc++ // JSONObject's constructor has no branch in the prologue.
            Opcode.INVOKE_VIRTUAL -> { callbacks++; pc++ }
            Opcode.GOTO -> pc = target()
            Opcode.RETURN_VOID -> return Execution(false, null, callbacks, registers)
            Opcode.RETURN, Opcode.RETURN_OBJECT -> return Execution(false, registers[register()], callbacks, registers)
            else -> error("Unsupported gate opcode ${instruction.opcode}")
        }
    }
    error("Gate did not terminate")
}

internal fun checkNewFeatures() {
    val seen = methodFixture(listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
        listOf("Ljava/util/List;", "Z", "I", "I", "Lcallback;"), static = false)
    injectSeenGuard(seen, "Lcallback;", "done")
    val originalSeen = seen.implementation!!.instructions.size - 1
    for (isSeen in 0..1) for (hide in 0..1) for (bypass in 0..1) for (command in listOf(107, 203, 99)) for (callback in 0..1) {
        val initial = IntArray(8).apply { this[4] = isSeen; this[5] = command; this[7] = callback }
        val result = executeGate(seen, originalSeen, initial, mapOf("isSeenBypass" to bypass,
            "getAppContext" to 1, "isReadReceiptsHidden" to hide))
        val privateSeen = isSeen == 1 && hide == 1 && bypass == 0
        val suppressed = privateSeen && command in listOf(107, 203)
        check(result.reachedOriginal != suppressed)
        check(result.callbacks == if (suppressed) callback else 0)
        if (!suppressed) check(result.registers[4] == if (privateSeen) 0 else isSeen)
    }

    val predicate = methodFixture(listOf(ImmutableInstruction11n(Opcode.CONST_4, 0, 0), ImmutableInstruction11x(Opcode.RETURN, 0)))
    guardOriginalPhotos(predicate, "const/4 v0, 0x1\nreturn v0")
    val oldPredicate = predicate.implementation!!.instructions.size - 2
    check(executeGate(predicate, oldPredicate, replies = mapOf("isOriginalPhotosEnabled" to 0)).reachedOriginal)
    check(executeGate(predicate, oldPredicate, replies = mapOf("isOriginalPhotosEnabled" to 1)).value == 1)

    val hd = ImmutableFieldReference("Lquality;", "CHAT_PHOTO_HD", "Lquality;")
    val full = ImmutableFieldReference("Lquality;", "CHAT_PHOTO_ORIGINAL", "Lquality;")
    val fallback = methodFixture(listOf(ImmutableInstruction10t(Opcode.GOTO, 1),
        ImmutableInstruction21c(Opcode.SGET_OBJECT, 7, hd), ImmutableInstruction11x(Opcode.RETURN_OBJECT, 7)))
    injectOriginalPhotoFallback(fallback, 1, full)
    val fallbackCode = fallback.implementation!!.instructions.toList()
    check((fallbackCode[0] as BuilderOffsetInstruction).target.location.index == 1)
    check(fallbackCode[1].opcode == Opcode.INVOKE_STATIC)
    for (enabled in 0..1) {
        val result = executeGate(fallback, -1, replies = mapOf("isOriginalPhotosEnabled" to enabled))
        check(result.value == (if (enabled == 1) full.name else hd.name).hashCode())
    }
    check(runCatching { injectOriginalPhotoFallback(methodFixture(listOf(ImmutableInstruction10x(Opcode.RETURN_VOID))), 0, full) }.isFailure)

    val external = methodFixture(listOf(ImmutableInstruction10x(Opcode.NOP), ImmutableInstruction10x(Opcode.RETURN_VOID)))
    external.insertExternalOpen(1, "", 1, 2, 3, "return-void")
    val externalOriginal = external.implementation!!.instructions.size - 1
    check(executeGate(external, externalOriginal, replies = mapOf("openExternally" to 0)).reachedOriginal)
    check(!executeGate(external, externalOriginal, replies = mapOf("openExternally" to 1)).reachedOriginal)
    val targeted = methodFixture(listOf(ImmutableInstruction10t(Opcode.GOTO, 1), ImmutableInstruction10x(Opcode.RETURN_VOID)))
    check(runCatching { targeted.insertExternalOpen(1, "", 1, 2, 3, "return-void") }.isFailure)
    println("PASS seen/delivery/callback/bypass matrix, photo switch/fallback jump, external fallthrough/branch rejection")
}
