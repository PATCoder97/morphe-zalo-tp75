/* GPL-3.0-only. BaseSettingView placeholder pattern adapted from Zeldris v1.14.0.
 * TP75 ABI checks against signed Zalo 26.11.01; see THIRD-PARTY-NOTICES.md.
 */
package tp75.patches.zalo

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

internal const val NATIVE_SETTINGS_BASE = "Lcom/zing/zalo/ui/settings/BaseSettingView;"
internal const val TP75_SETTINGS_VIEW = "Ltp75/extension/zalo/Tp75SettingsView;"

context(ctx: BytecodePatchContext)
internal fun installNativeSettingsScreen() {
    val base = ctx.mutableClassDefBy(NATIVE_SETTINGS_BASE)
    val expected = mapOf("Q6" to "[Lmny;", "R6" to "I", "T6" to "V", "X6" to "V")
    expected.forEach { (name, result) ->
        check(base.methods.any { it.name == name && it.parameterTypes.isEmpty() && it.returnType == result
            && AccessFlags.ABSTRACT.isSet(it.accessFlags) }) { "Native settings ABI changed: $name" }
    }
    check(base.methods.any { it.name == "V6" && it.returnType == "Landroid/view/View;"
        && it.parameterTypes == listOf("Landroid/view/LayoutInflater;", "Landroid/widget/LinearLayout;", "Landroid/os/Bundle;") })
    check(base.methods.any { it.name == "H5" && it.parameterTypes == listOf("Landroid/view/View;", "Landroid/os/Bundle;")
        && !AccessFlags.FINAL.isSet(it.accessFlags) })
    val row = ctx.mutableClassDefBy("Lcom/zing/zalo/ui/settings/widget/ListItemSetting;")
    check(row.methods.any { it.name == "onFinishInflate" && it.parameterTypes.isEmpty() })
    check(row.methods.any { it.name == "setSwitch" && it.parameterTypes == listOf("Z") })
    check(row.methods.any { it.name == "setCheckedChangeListener"
        && it.parameterTypes == listOf("Landroid/widget/CompoundButton\$OnCheckedChangeListener;") })
    rewriteNativeSettingsView(ctx.mutableClassDefBy(TP75_SETTINGS_VIEW))
}

/** Only this placeholder changes; BaseSettingView itself is never modified. */
internal fun rewriteNativeSettingsView(screen: MutableClass) {
    check(screen.superclass == "Ljava/lang/Object;") { "Unexpected TP75 placeholder superclass" }
    val constructor = screen.methods.single { it.name == "<init>" && it.parameterTypes.isEmpty() }
    val constructorIndex = constructor.implementation!!.instructions.withIndex().single {
        (it.value as? ReferenceInstruction)?.reference?.toString() == "Ljava/lang/Object;-><init>()V"
    }.index
    val options = screen.methods.single { it.name == "Q6" && it.parameterTypes.isEmpty() && it.returnType == "[Ljava/lang/Object;" }
    check(options.implementation!!.registerCount >= 2)
    val ready = screen.methods.single { it.name == "H5" && it.parameterTypes == listOf("Landroid/view/View;", "Landroid/os/Bundle;") }
    check(ready.implementation!!.registerCount in 3..16)
    screen.setSuperClass(NATIVE_SETTINGS_BASE)
    constructor.replaceInstruction(constructorIndex, "invoke-direct {p0}, $NATIVE_SETTINGS_BASE-><init>()V")
    options.returnType = "[Lmny;"
    val oldOptionsSize = options.implementation!!.instructions.size
    options.addInstructions(0, "const/4 v0, 0x0\nnew-array v0, v0, [Lmny;\nreturn-object v0")
    options.removeInstructions(3, oldOptionsSize)
    ready.addInstructions(0, "invoke-super {p0, p1, p2}, $NATIVE_SETTINGS_BASE->H5(Landroid/view/View;Landroid/os/Bundle;)V")
}
