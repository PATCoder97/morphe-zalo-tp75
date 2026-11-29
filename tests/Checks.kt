/* SPDX-License-Identifier: GPL-3.0-only */
package tp75.patches.zalo

import app.morphe.patcher.patch.loadPatchesFromJar
import java.io.File
import java.util.zip.ZipFile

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
    check(findSignerFailureOffset(fixture()) == 72)
    rejects(ByteArray(16))
    rejects(fixture().apply { this[18] = 0x28 }) // ARMv7 must not match.
    rejects(fixture().apply { this[5] = 2 }) // Wrong byte order.
    rejects(fixture().apply { writeWord(this, 72, 0) }) // Changed instruction sequence.
    rejects(fixture().apply { copyInto(this, 96, 64, 80) }) // Ambiguous patterns.

    val file = File(args.single())
    val patches = loadPatchesFromJar(setOf(file)).byPatchesFile.values.flatten()
    check(patches.map { it.name }.toSet() == setOf("TP75 Settings", "Automatic call recording"))
    val patch = patches.single { it.name == "TP75 Settings" }
    val recording = patches.single { it.name == "Automatic call recording" }
    check(recording.dependencies.single() === patch)
    check(patch.dependencies.size == 1 && patch.dependencies.single().name == null)
    check(patch.compatibility!!.single().packageName == "com.zing.zalo")
    ZipFile(file).use { zip ->
        for (name in listOf("classes.dex", "extensions/extension.mpe")) {
            val bytes = zip.getInputStream(zip.getEntry(name)).readBytes()
            check(bytes.copyOfRange(0, 4).contentEquals("dex\n".toByteArray()))
        }
    }
    println("PASS native pattern rejection cases, two visible TP75 patches, dependency, compatibility and DEX packaging")
}
