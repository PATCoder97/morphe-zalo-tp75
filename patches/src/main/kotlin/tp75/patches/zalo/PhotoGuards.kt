/* SPDX-License-Identifier: GPL-3.0-only */
package tp75.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val PHOTO_ENABLED = "Ltp75/extension/zalo/NezumiOptions;->isOriginalPhotosEnabled()Z"

internal fun guardOriginalPhotos(method: MutableMethod, enabledBody: String) {
    check(AccessFlags.STATIC.isSet(method.accessFlags))
    check(method.parameterTypes.isEmpty() && method.implementation!!.registerCount >= 1)
    val original = method.implementation!!.instructions.first()
    method.addInstructionsWithLabels(0, """
        invoke-static {}, $PHOTO_ENABLED
        move-result v0
        if-eqz v0, :tp75_photo_original
        $enabledBody
    """.trimIndent(), ExternalLabel("tp75_photo_original", original))
}

internal fun injectOriginalPhotoFallback(method: MutableMethod, index: Int, original: FieldReference) {
    val code = method.implementation!!.instructions.toList()
    val instruction = code[index]
    check(instruction.opcode == Opcode.SGET_OBJECT && index + 1 < code.size)
    val hd = (instruction as ReferenceInstruction).reference as FieldReference
    check(hd.name == "CHAT_PHOTO_HD" && original.name == "CHAT_PHOTO_ORIGINAL")
    check(hd.type == original.type && hd.definingClass == original.definingClass)
    val register = (instruction as OneRegisterInstruction).registerA
    // Replace at the original location so existing jumps also execute the toggle gate.
    method.replaceInstruction(index, "invoke-static {}, $PHOTO_ENABLED")
    method.addInstructionsWithLabels(index + 1, """
        move-result v$register
        if-eqz v$register, :tp75_photo_hd
        sget-object v$register, $original
        goto :tp75_photo_continue
        :tp75_photo_hd
        sget-object v$register, $hd
    """.trimIndent(), ExternalLabel("tp75_photo_continue", code[index + 1]))
}
