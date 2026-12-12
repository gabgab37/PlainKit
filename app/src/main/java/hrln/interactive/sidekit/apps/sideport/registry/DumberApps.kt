package hrln.interactive.sidekit.apps.sideport.registry

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import hrln.interactive.sidekit.navigation.SubApp

/**
 * On Dumber OS (the Qin F21 Pro's ROM) the home opens the ROM's own apps through Sideport instead
 * of Sidekit's duplicates. Camera and gallery open Original: a viewfinder and a photo grid don't
 * project. Recipes for the projected ones are in `assets/sideport/recipes/dumber-os.json`.
 */
object DumberApps {
    private class Port(val packageName: String, val mode: PortMode)

    private val ports = mapOf(
        SubApp.Sidemessage to Port("com.android.messaging", PortMode.Projected),
        SubApp.Phonebook to Port("com.android.dialer", PortMode.Projected),
        SubApp.Clock to Port("com.android.deskclock", PortMode.Projected),
        SubApp.Camera to Port("org.lineageos.aperture", PortMode.Original),
        SubApp.Photos to Port("org.lineageos.glimpse", PortMode.Original)
    )

    /** System apps of Dumber OS; Key Navigator is missing from some builds, the updater is not. */
    private val markers = listOf("eu.dumbdroid.updater", "com.dumbermini.keynavigator", "eu.dumbdroid.bankidkeys")

    fun active(context: Context): Boolean =
        Build.MANUFACTURER.equals("dumber", ignoreCase = true) || markers.any { context.packageManager.isInstalled(it) }

    /** Packages already reachable through a Plainkit icon on this phone, so never listed twice. */
    fun replacedPackages(context: Context): Set<String> =
        if (active(context)) ports.values.mapTo(HashSet()) { it.packageName } else emptySet()

    /** The ported app to open for [app], added to Sideport on first use; null opens Sidekit's own. */
    fun replacement(context: Context, app: SubApp): PortedApp? {
        val port = ports[app] ?: return null
        val pm = context.packageManager
        if (!active(context)) return null
        val launch = pm.getLaunchIntentForPackage(port.packageName) ?: return null
        val apps = PortedApps.get(context)
        apps.get(port.packageName)?.let { return it }
        val label = pm.resolveActivity(launch, 0)?.loadLabel(pm)?.toString() ?: app.label(context)
        apps.add(port.packageName, label)
        apps.setMode(port.packageName, port.mode)
        return apps.get(port.packageName)
    }

    private fun PackageManager.isInstalled(packageName: String) =
        runCatching { getPackageInfo(packageName, 0) }.isSuccess
}
