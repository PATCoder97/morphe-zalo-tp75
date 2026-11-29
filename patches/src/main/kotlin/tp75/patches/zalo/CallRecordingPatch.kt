/* TP75 adaptation of Zensetting zen.19 call lifecycle/logo hooks, GPLv3; see THIRD-PARTY-NOTICES.md. */
package tp75.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CALL_RECORDER = "Ltp75/extension/zalo/call/CallRecorder;"
private const val CALL_RECORDING_UI = "Ltp75/extension/zalo/call/CallRecordingUi;"

private const val IN_CALL_ACTIVITY = "Lzm/voip/ui/incall/ZmInCallActivity;"
private const val CALL_CALLBACK_BASE = "Lcom/vng/zing/vn/zrtc/CallCallback;"

private object InCallLogoFingerprint : Fingerprint(
    definingClass = IN_CALL_ACTIVITY,
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
    filters = listOf(fieldAccess(opcode = Opcode.SGET, name = "call_waterMaskZalo")),
)
// ZaloVoipCallback (extends CallCallback) overrides; names are JNI callbacks so they are not obfuscated.
private object CallStateFingerprint : Fingerprint(
    name = "onCallState",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("I"),
    filters = listOf(string("onCallState: ")),
)

private object MakeCallFingerprint : Fingerprint(
    name = "onMakeCall",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(),
    filters = listOf(string("onMakeCall")),
)

private object IncomingCallFingerprint : Fingerprint(
    name = "onIncomingCall",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(),
    filters = listOf(string("onIncomingCall")),
)

private object CallServiceDestroyFingerprint : Fingerprint(
    definingClass = "Lzm/voip/service/CallService;",
    name = "onDestroy",
    returnType = "V",
    parameters = listOf(),
)

@Suppress("unused")
val callRecordingPatch = bytecodePatch(
    name = "Automatic call recording",
    description = "Automatically record 1-to-1 calls when enabled in TP75 Settings; red Zalo logo and REC timer. Off until enabled.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.11.01", versionCodes = mapOf(SupportedAbi.ARM64_V8A to 261101901), minSdk = 29)),
    ))

    dependsOn(tp75SettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        check(InCallLogoFingerprint.matchAll(1..1).size == 1)
        check(CallStateFingerprint.matchAll(1..1).size == 1)
        check(MakeCallFingerprint.matchAll(1..1).size == 1)
        check(IncomingCallFingerprint.matchAll(1..1).size == 1)
        check(CallServiceDestroyFingerprint.matchAll(1..1).size == 1)

        // Lifecycle: all three callbacks must live in the same ZaloVoipCallback class.
        val callState = CallStateFingerprint.method
        val makeCall = MakeCallFingerprint.method
        val incoming = IncomingCallFingerprint.method
        check(callState.definingClass == makeCall.definingClass)
        check(callState.definingClass == incoming.definingClass)
        check(callState.definingClass == "Lvsv;") { "Unexpected call callback bridge" }
        check(mutableClassDefBy(callState.definingClass).superclass == CALL_CALLBACK_BASE)
        check(callState.implementation!!.registerCount >= 2)
        val callback = mutableClassDefBy(callState.definingClass)
        check(callback.methods.any { it.name == "d" && it.parameterTypes.isEmpty() &&
            it.returnType == callState.definingClass && (it.accessFlags and AccessFlags.STATIC.value) != 0 })
        val modelGetter = callback.methods.single { it.name == "c" && it.parameterTypes.isEmpty() }
        check(mutableClassDefBy(modelGetter.returnType).methods.any {
            it.name == "n" && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }) { "Missing connected-call check" }

        // Native recorder entry point and the obfuscated peer holder the extension reads reflectively.
        val peerJni = mutableClassDefBy("Lcom/vng/zing/vn/zrtc/PeerJNI;")
        check(peerJni.methods.any {
            it.name == "zrtc_peer_start_record_audio" &&
                it.parameterTypes.map { type -> type.toString() } == listOf("J", "Z", "Ljava/lang/String;")
        })
        val holder = mutableClassDefBy("Ldx2;")
        check(holder.fields.any { it.name == "a" && it.type == "Lsyj;" })
        check(mutableClassDefBy("Lsyj;").fields.any { it.name == "e" && it.type == "J" })

        // Direction: remember whether the call being set up is outgoing or incoming.
        makeCall.addInstructions(0, "invoke-static {}, $CALL_RECORDER->onMakeCall()V")
        incoming.addInstructions(0, "invoke-static {}, $CALL_RECORDER->onIncomingCall()V")
        // Auto-stop when the call ends (6 = ended). p1 is the state int.
        callState.addInstructions(0, "invoke-static {p1}, $CALL_RECORDER->onCallState(I)V")
        // Safety net if the end callback was missed.
        CallServiceDestroyFingerprint.method.addInstructions(0, "invoke-static {}, $CALL_RECORDER->onCallEnded()V")

        val screen = InCallLogoFingerprint.method
        val instructions = screen.implementation!!.instructions.toList()
        val logos = instructions.indices.filter { index ->
            instructions[index].opcode == Opcode.SGET &&
                (instructions[index] as? ReferenceInstruction)?.reference?.toString() ==
                    "Lvkk;->watermark_zalo:I"
        }
        check(logos.size == 2)
        logos.asReversed().forEach { index ->
            val setImage = instructions[index + 1] as FiveRegisterInstruction
            check((setImage as ReferenceInstruction).reference.toString().endsWith("->setImageResource(I)V"))
            val image = setImage.registerC
            screen.addInstructions(index + 2,
                "invoke-static/range {v$image .. v$image}, $CALL_RECORDING_UI->attach(Landroid/view/View;)V")
        }

        // The UI toggle is only shown if this optional patch was actually selected.
        val settings = mutableClassDefBy("Ltp75/extension/zalo/Tp75Settings;")
        val available = settings.methods.single { it.name == "hasCallRecording" && it.parameterTypes.isEmpty() }
        available.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}
