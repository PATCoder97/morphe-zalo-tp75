/* SPDX-License-Identifier: GPL-3.0-only */
package tp75.patches.zalo

import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import java.io.ByteArrayInputStream
import java.io.File
import java.util.zip.ZipFile

internal fun checkNativeSettings(file: File) {
    val bytes = ZipFile(file).use { zip -> zip.getInputStream(zip.getEntry("extensions/extension.mpe")).readBytes() }
    val dex = DexBackedDexFile.fromInputStream(Opcodes.forApi(29), ByteArrayInputStream(bytes))
    val view = MutableClass(dex.classes.single { it.type == TP75_SETTINGS_VIEW })
    rewriteNativeSettingsView(view)
    check(view.superclass == NATIVE_SETTINGS_BASE)
    val constructor = view.methods.single { it.name == "<init>" }
    check(constructor.implementation!!.instructions.any {
        (it as? ReferenceInstruction)?.reference.toString() == "$NATIVE_SETTINGS_BASE-><init>()V"
    })
    val options = view.methods.single { it.name == "Q6" }
    check(options.returnType == "[Lmny;")
    check(options.implementation!!.instructions.map { it.opcode } == listOf(Opcode.CONST_4, Opcode.NEW_ARRAY, Opcode.RETURN_OBJECT))
    val ready = view.methods.single { it.name == "H5" }.implementation!!.instructions.toList()
    check(ready.first().opcode == Opcode.INVOKE_SUPER)
    check((ready.first() as ReferenceInstruction).reference.toString() == "$NATIVE_SETTINGS_BASE->H5(Landroid/view/View;Landroid/os/Bundle;)V")
    check(ready.any { (it as? ReferenceInstruction)?.reference.toString() == "Ltp75/extension/zalo/Tp75SettingsPage;->onReady(Landroid/view/View;)V" })
    check(runCatching { rewriteNativeSettingsView(view) }.isFailure) // No second superclass/lifecycle mutation.
    val wrong = MutableClass(dex.classes.single { it.type == TP75_SETTINGS_VIEW })
    wrong.setSuperClass("Landroid/app/Activity;")
    check(runCatching { rewriteNativeSettingsView(wrong) }.isFailure)
    check(dex.classes.none { it.type.contains("ZaloToggle") })
    println("PASS actual extension native screen rewrite: superclass/constructor/options/super lifecycle and changed-ABI rejection")
}
