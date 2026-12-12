package hrln.interactive.sidekit.apps.settings

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import hrln.interactive.sidekit.R
import hrln.interactive.sidekit.design.action.ActionTone
import hrln.interactive.sidekit.design.action.SideAction
import hrln.interactive.sidekit.design.action.withNotice
import hrln.interactive.sidekit.apps.everyday.CompactRowHeight
import hrln.interactive.sidekit.design.components.SidekitItem
import hrln.interactive.sidekit.design.components.SidekitList
import hrln.interactive.sidekit.design.components.SidekitScaffold
import hrln.interactive.sidekit.design.components.SidekitText
import hrln.interactive.sidekit.design.theme.SidekitTheme
import hrln.interactive.sidekit.home.HomePreferences

/**
 * Picks the apps in the home's dock: OK adds an app to the next free place or takes it out.
 * Until something is picked here, the dock is the first four apps of the home order.
 */
@Composable
internal fun DockScreen(back: () -> Unit) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val home = remember(context) { HomePreferences(context) }
    val prefs = remember(context) { SidekitPreferences(context) }
    val hidden = rememberHiddenApps(prefs)
    val choices = rememberHomeChoices().filter { it.first !in hidden }
    var dock by remember { mutableStateOf(home.dockFor(choices.map { it.first })) }
    var chosen by remember { mutableStateOf(home.chosenDock != null) }
    var message by remember { mutableStateOf<String?>(null) }
    fun save(ids: List<String>?) {
        home.saveDock(ids)
        chosen = ids != null
        dock = home.dockFor(choices.map { it.first })
    }
    val actions = withNotice(
        message,
        { message = null },
        buildList {
            add(SideAction.back("back", stringResource(R.string.settings_title), back))
            if (chosen) add(SideAction("reset", stringResource(R.string.settings_reset), tone = ActionTone.Secondary) { save(null) })
        }
    )
    SidekitScaffold(stringResource(R.string.settings_dock), actions = actions) { padding ->
        SidekitList(padding) {
            item { SidekitText(stringResource(R.string.settings_dock_intro), style = SidekitTheme.typography.label.copy(fontSize = 24.sp, lineHeight = 30.sp), maxLines = Int.MAX_VALUE) }
            items(choices, key = { it.first }) { (id, label) ->
                val place = dock.indexOf(id)
                SidekitItem(
                    label,
                    Modifier.height(CompactRowHeight),
                    secondary = if (place >= 0) stringResource(R.string.settings_dock_place, place + 1) else null,
                    secondaryToEnd = true,
                    onClick = {
                        when {
                            place >= 0 -> save(dock - id)
                            dock.size >= HomePreferences.DOCK_MAX -> message = resources.getString(R.string.settings_dock_full)
                            else -> save(dock + id)
                        }
                    }
                )
            }
        }
    }
}
