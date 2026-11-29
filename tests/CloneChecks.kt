/* SPDX-License-Identifier: GPL-3.0-only */
package tp75.patches.zalo

import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Document
import org.w3c.dom.Element

private fun xmlFixture(source: String): Document = DocumentBuilderFactory.newInstance().apply {
    isNamespaceAware = true
    setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
}.newDocumentBuilder().parse(ByteArrayInputStream(source.toByteArray(Charsets.UTF_8)))

internal fun checkCloneResources() {
    for (name in listOf("com.zing.zalo.tp75", "org.example.Zalo_2")) check(validClonePackage(name))
    for (name in listOf(null, "", "com.zing.zalo", "single", "com..zalo", "com.1zalo", "com.zalo-2", "com.zalo\"", "com." + "a".repeat(256))) {
        check(!validClonePackage(name))
    }
    check(validCloneName("Zalo TP75 & cá nhân"))
    for (name in listOf(null, "", "  ", "a\nb", "x".repeat(81))) check(!validCloneName(name))
    val source = """
        <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.zing.zalo">
          <permission android:name="com.zing.zalo.permission.SEND"/>
          <permission-group android:name="shared.group"/>
          <uses-permission android:name="com.zing.zalo.permission.SEND"/>
          <uses-permission android:name="android.permission.INTERNET"/>
          <queries><package android:name="com.zing.zalo"/></queries>
          <application android:name=".MainApplication" android:label="@string/app_name" android:backupAgent="BackupAgent" android:appComponentFactory="androidx.core.app.CoreComponentFactory">
            <activity android:name=".ui.Launcher" android:parentActivityName="Parent" android:taskAffinity="com.zing.zalo.chat">
              <intent-filter><category android:name="android.intent.category.LAUNCHER"/></intent-filter>
            </activity>
            <activity android:name="com.vendor.OtherActivity"/>
            <activity-alias android:name="Alias" android:targetActivity=".ui.Launcher"/>
            <service android:name="SyncService" android:permission="com.zing.zalo.permission.SEND"/>
            <provider android:name=".Provider" android:authorities="com.zing.zalo.provider;shared.provider;com.zing.zalo" android:readPermission="com.zing.zalo.permission.SEND" android:permissionGroup="shared.group"/>
          </application>
        </manifest>
    """.trimIndent()
    val document = xmlFixture(source)
    val packageName = "com.zing.zalo.tp75"
    val label = "Zalo & TP75 \"Cá nhân\""
    val identities = rewriteCloneManifest(document, packageName, label)
    fun elements(tag: String) = document.getElementsByTagName(tag).let { nodes -> (0 until nodes.length).map { nodes.item(it) as Element } }
    fun first(tag: String) = elements(tag).first()
    check(document.documentElement.getAttribute("package") == packageName)
    check(first("application").getAttribute("android:name") == "com.zing.zalo.MainApplication")
    check(first("application").getAttribute("android:backupAgent") == "com.zing.zalo.BackupAgent")
    check(first("application").getAttribute("android:appComponentFactory") == "androidx.core.app.CoreComponentFactory")
    check(first("application").getAttribute("android:label") == label)
    check(first("activity").getAttribute("android:label") == label)
    check(first("activity").getAttribute("android:parentActivityName") == "com.zing.zalo.Parent")
    check(first("activity").getAttribute("android:taskAffinity") == "$packageName.chat")
    check(elements("activity")[1].getAttribute("android:name") == "com.vendor.OtherActivity")
    check(first("activity-alias").getAttribute("android:targetActivity") == "com.zing.zalo.ui.Launcher")
    check(first("service").getAttribute("android:permission") == "$packageName.permission.SEND")
    check(first("provider").getAttribute("android:authorities") == "$packageName.provider;$packageName.shared.provider;$packageName")
    check(first("provider").getAttribute("android:readPermission") == "$packageName.permission.SEND")
    check(first("provider").getAttribute("android:permissionGroup") == "$packageName.shared.group")
    check(elements("uses-permission")[1].getAttribute("android:name") == "android.permission.INTERNET")
    check(first("package").getAttribute("android:name") == "com.zing.zalo") // External query is not a self identity.
    check(identities["content://com.zing.zalo"] == "content://$packageName")
    check(identities["shared.provider"] == "$packageName.shared.provider")
    check(!identities.containsKey("com.zing.zalo")) // Avoid global replacement of protocol/deeplink literals.
    check(runCatching { rewriteCloneManifest(document, "org.example.second", "Again") }.isFailure)
    check(runCatching { rewriteCloneManifest(xmlFixture(source), "com.zing.zalo", "Stock") }.isFailure)
    val accounts = xmlFixture("""<root xmlns:android="http://schemas.android.com/apk/res/android"><account android:accountType="com.zing.zalo"/><account android:accountType="com.other"/></root>""")
    rewriteCloneAccountType(accounts, packageName)
    val accountNodes = accounts.getElementsByTagName("account")
    check((accountNodes.item(0) as Element).getAttribute("android:accountType") == packageName)
    check((accountNodes.item(1) as Element).getAttribute("android:accountType") == "com.other")
    println("PASS clone validation, component preservation, permissions/providers/account isolation and original-package guard")
}
