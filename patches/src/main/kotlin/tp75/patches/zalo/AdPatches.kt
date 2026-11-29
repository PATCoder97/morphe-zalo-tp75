/* GPLv3; 26.11.01 video holder / notification fingerprints adapted from Zeldris v1.14.0.
 * Runtime switches and preserved notification-channel assignment added by TP75. See NOTICE.
 */
package tp75.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.*
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

context(ctx: BytecodePatchContext)
internal fun enableSettingsFeature(name: String) {
    val method = ctx.mutableClassDefBy("Ltp75/extension/zalo/Tp75Settings;").methods.single {
        it.name == name && it.parameterTypes.isEmpty() && it.returnType == "Z"
    }
    check(method.implementation!!.registerCount >= 1)
    method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
}

internal val adCompatibility = Compatibility(
    name = "Zalo", packageName = "com.zing.zalo", apkFileType = ApkFileType.APKM,
    appIconColor = 0x0068FF,
    targets = listOf(AppTarget(version = "26.11.01",
        versionCodes = mapOf(SupportedAbi.ARM64_V8A to 261101901), minSdk = 29)),
)

private object VideoSectionBind : Fingerprint(
    definingClass = "Lfaq;", name = "a0", returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL), parameters = listOf("Lyv9;", "I"),
    filters = listOf(fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "Lyv9;",
        name = "v1", type = "Lcom/zing/zalo/social/presentation/timeline/components/ads/FeedItemZInstantAds;")),
)

@Suppress("unused")
val hideSuggestedVideosPatch = bytecodePatch(
    name = "Hide suggested Zalo Video", description = "Hide suggested-video feed sections when enabled in TP75 Settings; keep normal video posts.",
    default = true,
) {
    compatibleWith(adCompatibility)
    dependsOn(tp75SettingsPatch)
    extendWith("extensions/extension.mpe")
    execute {
        val holder = classDefBy("Lyv9;")
        check(holder.superclass == "Landroidx/recyclerview/widget/o;")
        check(holder.fields.count { it.name == "u1" && AccessFlags.PUBLIC.isSet(it.accessFlags) &&
            it.type == "Lcom/zing/zalo/social/presentation/timeline/components/section_zalo_video/FeedItemVideoChannel;" } == 1)
        val method = VideoSectionBind.matchAll(1..1).single().method
        check(method.implementation!!.registerCount == 28)
        // v2 is overwritten before use in the original bind (upstream 26.11.01 ABI).
        method.addInstructionsWithLabels(0, """
            invoke-static/range {p1 .. p1}, Ltp75/extension/zalo/ads/AdHooks;->hideSuggestedVideo(Ljava/lang/Object;)Z
            move-result v2
            if-eqz v2, :tp75_original_video_bind
            return-void
            :tp75_original_video_bind
            nop
        """.trimIndent())
        enableSettingsFeature("hasSuggestedVideos")
    }
}

private class PromoArm(channel: String) : Fingerprint(
    definingClass = "Lkbu;", name = "k0", returnType = "V", parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC),
    filters = listOf(string("EXTRA_KEY_TYPE"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = "Lpbu;", name = channel, type = "Lpbu;")),
)
private val storyArm = PromoArm("SOCIAL_STORY")
private val videoArm = PromoArm("ZALO_VIDEO")

/** The channel destination is safe scratch BEFORE sget; original sget must run when switch is off. */
internal fun promoArmRegister(instructions: List<Instruction>, index: Int): Int {
    check(index in instructions.indices && index + 1 < instructions.size)
    val field = instructions[index]
    val reference = ((field as? ReferenceInstruction)?.reference as? FieldReference)
    check(field.opcode == Opcode.SGET_OBJECT && reference?.definingClass == "Lpbu;" && reference.type == "Lpbu;" &&
        reference.name in setOf("SOCIAL_STORY", "ZALO_VIDEO")) { "Unexpected promo channel assignment" }
    check(instructions[index + 1].opcode in setOf(Opcode.GOTO, Opcode.GOTO_16)) { "Promo arm post-path moved" }
    return (field as OneRegisterInstruction).registerA.also { check(it in 0..255) }
}

internal fun injectPromoGate(method: MutableMethod, index: Int) {
    val original = method.implementation!!.instructions.toList()
    val register = promoArmRegister(original, index)
    val field = (original[index] as ReferenceInstruction).reference.toString()
    // Preserve labels at the first instruction: all existing branches must pass the switch.
    method.replaceInstruction(index,
        "invoke-static {}, Ltp75/extension/zalo/ads/AdHooks;->filterPromoNotifications()Z")
    method.addInstructionsWithLabels(index + 1, """
        move-result v$register
        if-eqz v$register, :tp75_keep_channel_$index
        return-void
        :tp75_keep_channel_$index
        sget-object v$register, $field
    """.trimIndent())
}

@Suppress("unused")
val filterPromoNotificationsPatch = bytecodePatch(
    name = "Filter promo notifications", description = "Optionally filter Story/Timeline and Zalo Video notification channels; preserve message and call channels.",
    default = true,
) {
    compatibleWith(adCompatibility)
    dependsOn(tp75SettingsPatch)
    extendWith("extensions/extension.mpe")
    execute {
        val story = storyArm.matchAll(1..1).single()
        val video = videoArm.matchAll(1..1).single()
        check(story.method.definingClass == video.method.definingClass && story.method.name == video.method.name)
        val method = story.method
        val original = method.implementation!!.instructions.toList()
        val arms = listOf("SOCIAL_STORY", "ZALO_VIDEO").map { channel ->
            val indices = original.indices.filter { index ->
                val ref = (original[index] as? ReferenceInstruction)?.reference as? FieldReference
                ref?.definingClass == "Lpbu;" && ref.name == channel && ref.type == "Lpbu;"
            }
            check(indices.size == 1)
            indices.single().also { promoArmRegister(original, it) }
        }
        for (index in arms.sortedDescending()) {
            injectPromoGate(method, index)
        }
        enableSettingsFeature("hasPromoNotifications")
    }
}
