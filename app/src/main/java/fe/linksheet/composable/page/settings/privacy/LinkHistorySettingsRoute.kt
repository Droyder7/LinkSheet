package fe.linksheet.composable.page.settings.privacy

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import app.linksheet.compose.list.item.PreferenceSwitchListItem
import app.linksheet.compose.page.SaneScaffoldSettingsPage
import fe.android.compose.icon.iconPainter
import fe.android.compose.text.StringResourceContent.Companion.textContent
import fe.composekit.component.list.item.RouteNavItem
import fe.composekit.component.list.item.RouteNavigateListItem
import fe.composekit.component.list.item.type.SliderListItem
import fe.composekit.preference.collectAsStateWithLifecycle
import fe.linksheet.R
import fe.linksheet.module.viewmodel.LinkHistoryViewModel
import fe.linksheet.navigation.raindropSettingsRoute
import org.koin.androidx.compose.koinViewModel

@Composable
fun LinkHistorySettingsRoute(
    onBackPressed: () -> Unit,
    navigate: (String) -> Unit,
    viewModel: LinkHistoryViewModel = koinViewModel(),
) {
    SaneScaffoldSettingsPage(
        headline = stringResource(id = R.string.settings_link_history__title_link_history),
        onBackPressed = onBackPressed,
    ) {
        group(4) {
            item(key = R.string.include_history) { padding, shape ->
                PreferenceSwitchListItem(
                    statePreference = viewModel.recordLinkHistory,
                    shape = shape,
                    padding = padding,
                    headlineContent = textContent(R.string.include_history),
                    supportingContent = textContent(R.string.settings_link_history__subtitle_record_links),
                )
            }

            item(key = R.string.settings_link_history__title_record_private_browsing) { padding, shape ->
                PreferenceSwitchListItem(
                    statePreference = viewModel.recordPrivateBrowsing,
                    shape = shape,
                    padding = padding,
                    headlineContent = textContent(R.string.settings_link_history__title_record_private_browsing),
                    supportingContent = textContent(R.string.settings_link_history__subtitle_record_private_browsing),
                )
            }

            item(key = R.string.settings_link_history__title_max_entries) { padding, shape ->
                val maxEntries by viewModel.maxHistoryEntries.collectAsStateWithLifecycle()

                SliderListItem(
                    shape = shape,
                    padding = padding,
                    valueRange = 100f..5000f,
                    value = maxEntries.toFloat(),
                    onValueChange = { viewModel.maxHistoryEntries(it.toInt()) },
                    valueFormatter = { it.toInt().toString() },
                    headlineContent = textContent(R.string.settings_link_history__title_max_entries),
                    supportingContent = textContent(R.string.settings_link_history__subtitle_max_entries),
                )
            }

            item(key = R.string.settings_raindrop__title) { padding, shape ->
                RouteNavigateListItem(
                    data = RouteNavItem(
                        raindropSettingsRoute,
                        Icons.Outlined.BookmarkBorder.iconPainter,
                        textContent(R.string.settings_raindrop__title),
                        textContent(R.string.settings_raindrop__text),
                    ),
                    padding = padding,
                    shape = shape,
                    navigate = navigate
                )
            }
        }
    }
}
