/*
 * TP75 adaptation of Nezumi's settings injection, GPL-3.0 with upstream NOTICE.
 * Upstream: Nezumi-2711/morphe-patches, commit 007fb4c92d12c748c1727fa291d5d745c1fd7a07,
 * ChatReactionPickerPatch.kt (settings fingerprint and attachment hook only).
 */
package tp75.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val SETTINGS = "Ltp75/extension/zalo/Tp75Settings;"

private object SettingsFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/settings/SettingV2View;",
    returnType = "Landroid/view/View;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/widget/LinearLayout;", "Landroid/os/Bundle;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "setting_v2_view", type = "I"),
        methodCall(definingClass = "Landroid/view/LayoutInflater;", name = "inflate"),
        fieldAccess(opcode = Opcode.SGET, name = "itemPrivacy", type = "I"),
    ),
)

@Suppress("unused")
val tp75SettingsPatch = bytecodePatch(
    name = "TP75 Settings",
    description = "Add the TP75 Settings entry to Zalo settings. No optional features yet. Zalo 26.11.01 ARM64 only.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(
            version = "26.11.01",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 261101901),
            minSdk = 29,
        )),
    ))
    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        check(SettingsFingerprint.matchAll(1..1).size == 1) { "Expected one Zalo settings entry point" }
        val method = SettingsFingerprint.method
        val instructions = method.implementation!!.instructions.toList()
        val target = "$SETTINGS->attach(Landroid/view/View;Landroid/view/View;)V"
        if (instructions.none { (it as? ReferenceInstruction)?.reference?.toString() == target }) {
            val index = instructions.indexOfFirst {
                it.opcode == Opcode.SGET &&
                    ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == "itemPrivacy"
            }
            check(index >= 0 && index + 4 < instructions.size) { "Zalo privacy row anchor is missing" }
            val lookup = method.getInstruction<FiveRegisterInstruction>(index + 1)
            check(lookup.opcode == Opcode.INVOKE_STATIC && lookup.registerCount == 2) { "Unexpected view lookup" }
            val anchor = method.getInstruction<OneRegisterInstruction>(index + 2)
            check(anchor.opcode == Opcode.MOVE_RESULT_OBJECT) { "Unexpected privacy row result" }
            check(method.getInstruction<OneRegisterInstruction>(index + 3).opcode == Opcode.CHECK_CAST)
            val branch = method.getInstruction<OneRegisterInstruction>(index + 4)
            check(branch.opcode == Opcode.IF_EQZ && branch.registerA == anchor.registerA)
            method.addInstructions(index + 5,
                "invoke-static {v${lookup.registerC}, v${anchor.registerA}}, $target")
        }
    }
}
