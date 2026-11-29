/* SPDX-License-Identifier: GPL-3.0-only */
package tp75.patches.zalo

import app.morphe.patcher.patch.loadPatchesFromJar
import java.io.File
import java.util.zip.ZipFile
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10t
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

private fun checkTypingGuards() {
    fun fixture(registers: Int = 8) = MutableMethod(ImmutableMethod("Ltest;", "typing", emptyList(), "V",
        AccessFlags.PUBLIC.value, emptySet(), emptySet(),
        ImmutableMethodImplementation(registers, listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)), emptyList(), emptyList())))
    check(runCatching { suppressTextTyping(fixture(7), "v1") }.isFailure)
    for (statusRegister in listOf("v1", "v2")) {
        val method = fixture()
        suppressTextTyping(method, statusRegister)
        val code = method.implementation!!.instructions.toList()
        val original = code.lastIndex
        check(code[0].opcode == Opcode.IF_NEZ)
        check((code[0] as BuilderOffsetInstruction).target.location.index == original)
        check((code[3] as ReferenceInstruction).reference.toString() ==
            "Ltp75/extension/zalo/NezumiOptions;->isTypingHidden(Landroid/content/Context;)Z")
        check(code[5].opcode == Opcode.IF_EQZ)
        check((code[5] as BuilderOffsetInstruction).target.location.index == original)
        check(code[6].opcode == Opcode.RETURN_VOID && original == 7)

    }
    println("PASS typing gate: non-start signals and disabled toggle preserve original; rejects short register frame")
}

private fun checkNotificationGuards() {
    fun arm(name: String) = listOf(
        ImmutableInstruction21c(Opcode.SGET_OBJECT, 7, ImmutableFieldReference("Lpbu;", name, "Lpbu;")),
        ImmutableInstruction10t(Opcode.GOTO, 1),
    )
    check(promoArmRegister(arm("SOCIAL_STORY"), 0) == 7)
    check(promoArmRegister(arm("ZALO_VIDEO"), 0) == 7)
    check(runCatching { promoArmRegister(arm("MESSAGE"), 0) }.isFailure)
    check(runCatching { promoArmRegister(arm("CALL"), 0) }.isFailure)
    check(runCatching { promoArmRegister(listOf(arm("SOCIAL_STORY")[0], ImmutableInstruction10x(Opcode.RETURN_VOID)), 0) }.isFailure)
    check(runCatching { promoArmRegister(emptyList(), 0) }.isFailure)
    val method = MutableMethod(ImmutableMethod("Ltest;", "dispatch", emptyList(), "V",
        AccessFlags.PUBLIC.value, emptySet(), emptySet(),
        ImmutableMethodImplementation(8, listOf(ImmutableInstruction10t(Opcode.GOTO, 1),
            *arm("SOCIAL_STORY").toTypedArray(), ImmutableInstruction10x(Opcode.RETURN_VOID)), emptyList(), emptyList())))
    injectPromoGate(method, 1)
    val code = method.implementation!!.instructions.toList()
    val entry = (code[0] as BuilderOffsetInstruction).target.location.index
    check(code[entry].opcode == Opcode.INVOKE_STATIC) // An existing jump cannot bypass the toggle.
    check((code[entry] as ReferenceInstruction).reference.toString().contains("filterPromoNotifications"))
    val enabledReturn = entry + 3
    check(code[enabledReturn].opcode == Opcode.RETURN_VOID)
    val originalField = (code[entry + 2] as BuilderOffsetInstruction).target.location.index
    check(code[originalField].opcode == Opcode.SGET_OBJECT) // Disabled keeps enum assignment before post path.
    check((code[originalField] as ReferenceInstruction).reference.toString() == "Lpbu;->SOCIAL_STORY:Lpbu;")
    check(code[originalField + 1].opcode == Opcode.GOTO)
    println("PASS promo channel guard: accepts Story/Video only, rejects message/call/moved arms")
}

private fun writeWord(bytes: ByteArray, offset: Int, value: Int) {
    for (index in 0..3) bytes[offset + index] = (value ushr (index * 8)).toByte()
}

private fun fixture(): ByteArray = ByteArray(160).apply {
    byteArrayOf(0x7f, 0x45, 0x4c, 0x46).copyInto(this)
    this[4] = 2
    this[5] = 1
    this[18] = 0xb7.toByte()
    // BL; CBZ w0, +12; MOV w0,wzr; B +12. Target offsets are aligned and in bounds.
    writeWord(this, 64, 0x94000000.toInt())
    writeWord(this, 68, 0x34000060)
    writeWord(this, 72, 0x2a1f03e0)
    writeWord(this, 76, 0x14000003)
}

private fun rejects(bytes: ByteArray) {
    check(runCatching { findSignerFailureOffset(bytes) }.isFailure)
}

fun main(args: Array<String>) {
    checkCloneResources()
    checkNewFeatures()
    checkTypingGuards()
    checkNotificationGuards()
    check(findSignerFailureOffset(fixture()) == 72)
    rejects(ByteArray(16))
    rejects(fixture().apply { this[18] = 0x28 }) // ARMv7 must not match.
    rejects(fixture().apply { this[5] = 2 }) // Wrong byte order.
    rejects(fixture().apply { writeWord(this, 72, 0) }) // Changed instruction sequence.
    rejects(fixture().apply { copyInto(this, 96, 64, 80) }) // Ambiguous patterns.

    val file = File(args.single())
    checkNativeSettings(file)
    val patches = loadPatchesFromJar(setOf(file)).byPatchesFile.values.flatten()
    check(patches.map { it.name }.toSet() == setOf("Cài đặt TP75", "Tự động ghi âm cuộc gọi",
        "Ẩn quảng cáo Tin nhắn", "Ẩn quảng cáo Nhật ký", "Ẩn đề xuất Zalo Video", "Lọc thông báo Nhật ký và Video",
        "Ẩn hộp Doanh nghiệp", "Ẩn hộp Media", "Ẩn trạng thái đang soạn tin", "Gửi ảnh chất lượng gốc",
        "Mở liên kết bằng trình duyệt ngoài", "Ẩn trạng thái đã xem", "Nhân bản ứng dụng"))
    val patch = patches.single { it.name == "Cài đặt TP75" }
    val recording = patches.single { it.name == "Tự động ghi âm cuộc gọi" }
    check(recording.dependencies.single() === patch)
    val clone = patches.single { it.name == "Nhân bản ứng dụng" }
    check(clone.dependencies.size == 2 && clone.dependencies.all { it.name == null })
    check(patch.dependencies.single() in clone.dependencies)
    check(!clone.default)
    check(clone.options.map { it.key }.toSet() == setOf("packageName", "appName"))
    check(patches.filter { it !== patch && it !== clone }.all { it.dependencies.single() === patch })
    check(patch.dependencies.size == 1 && patch.dependencies.single().name == null)
    check(patch.compatibility!!.single().packageName == "com.zing.zalo")
    ZipFile(file).use { zip ->
        for (name in listOf("classes.dex", "extensions/extension.mpe")) {
            val bytes = zip.getInputStream(zip.getEntry(name)).readBytes()
            check(bytes.copyOfRange(0, 4).contentEquals("dex\n".toByteArray()))
        }
    }
    println("PASS native pattern rejection cases, thirteen visible TP75 patches, dependency, compatibility and DEX packaging")
}
