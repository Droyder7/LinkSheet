package fe.linksheet.composable.page.settings.privacy

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.net.toUri
import app.linksheet.compose.extension.collectOnIO
import app.linksheet.compose.extension.listHelper
import app.linksheet.compose.list.item.PreferenceSwitchListItem
import app.linksheet.compose.page.SaneScaffoldSettingsPage
import app.linksheet.compose.theme.DialogTitleStyle
import app.linksheet.compose.util.listState
import fe.android.compose.dialog.helper.confirm.ConfirmActionDialog
import fe.android.compose.dialog.helper.confirm.rememberConfirmActionDialog
import fe.android.compose.text.ComposableTextContent.Companion.content
import fe.android.compose.text.DefaultContent.Companion.text
import fe.android.compose.text.StringResourceContent.Companion.textContent
import fe.android.compose.text.TextContentWrapper
import fe.composekit.component.dialog.DialogDefaults
import fe.composekit.component.list.column.shape.ClickableShapeListItem
import fe.composekit.component.list.item.type.SliderListItem
import fe.composekit.preference.collectAsStateWithLifecycle
import fe.linksheet.R
import fe.linksheet.module.database.entity.LinkHistory
import fe.linksheet.module.viewmodel.LinkHistoryViewModel
import fe.linksheet.util.intent.StandardIntents
import fe.std.javatime.extension.unixMillisUtc
import fe.std.javatime.time.localizedString
import org.koin.androidx.compose.koinViewModel
import app.linksheet.compose.R as CommonR

@Composable
fun LinkHistorySettingsRoute(
    onBackPressed: () -> Unit,
    viewModel: LinkHistoryViewModel = koinViewModel(),
) {
    val history by viewModel.history.collectOnIO()
    val context = LocalContext.current
    val listState = remember(history) {
        listState(history)
    }

    val confirmDialog = rememberConfirmActionDialog<LinkHistoryDialogAction>()

    ConfirmActionDialog(
        state = confirmDialog,
        onConfirm = { action ->
            when (action) {
                is LinkHistoryDialogAction.ClearAll -> viewModel.clearAll()
                is LinkHistoryDialogAction.Delete -> viewModel.deleteById(action.entry.id)
            }
        },
        onDismiss = {}
    ) { action ->
        when (action) {
            is LinkHistoryDialogAction.ClearAll -> ClearLinkHistoryDialog(
                dismiss = confirmDialog::dismiss,
                confirm = confirmDialog::confirm,
            )

            is LinkHistoryDialogAction.Delete -> DeleteLinkHistoryEntryDialog(
                dismiss = confirmDialog::dismiss,
                confirm = confirmDialog::confirm,
            )
        }
    }

    SaneScaffoldSettingsPage(
        headline = stringResource(id = R.string.settings_link_history__title_link_history),
        onBackPressed = onBackPressed,
        actions = {
            if (history.isNotEmpty()) {
                IconButton(onClick = { confirmDialog.open(LinkHistoryDialogAction.ClearAll) }) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(id = R.string.settings_link_history__title_clear)
                    )
                }
            }
        }
    ) {
        group(3) {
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
        }

        divider(id = R.string.settings_link_history__text_link_history)

        listHelper(
            noItems = R.string.settings_link_history__text_no_entries,
            listState = listState,
            list = history,
            listKey = { it.id },
        ) { entry, padding, shape ->
            val appLabel = remember(entry.packageName) {
                resolveAppLabel(context, entry.packageName)
            }

            LinkHistoryListItem(
                entry = entry,
                appLabel = appLabel,
                shape = shape,
                padding = padding,
                onOpen = {
                    context.startActivity(StandardIntents.createSelfIntent(entry.url.toUri()))
                },
                onDelete = { confirmDialog.open(LinkHistoryDialogAction.Delete(entry)) }
            )
        }
    }
}

private sealed interface LinkHistoryDialogAction {
    data object ClearAll : LinkHistoryDialogAction
    data class Delete(val entry: LinkHistory) : LinkHistoryDialogAction
}

private fun resolveAppLabel(context: Context, packageName: String): String {
    return runCatching {
        val pm = context.packageManager
        pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
    }.getOrDefault(packageName)
}

@Composable
private fun LinkHistoryListItem(
    entry: LinkHistory,
    appLabel: String,
    shape: Shape,
    padding: PaddingValues,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
) {
    ClickableShapeListItem(
        shape = shape,
        padding = padding,
        role = Role.Button,
        onClick = onOpen,
        headlineContent = text(appLabel),
        supportingContent = content {
            Column {
                Text(
                    text = entry.url,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = entry.timestamp.unixMillisUtc.value.localizedString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        trailingContent = {
            FilledTonalIconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(id = R.string.generic__button_text_delete)
                )
            }
        }
    )
}

@Composable
private fun ClearLinkHistoryDialog(
    dismiss: () -> Unit,
    confirm: () -> Unit,
) {
    AlertDialog(
        icon = {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = stringResource(id = R.string.settings_link_history__title_clear)
            )
        },
        title = {
            Text(
                text = stringResource(id = R.string.settings_link_history__title_clear_confirmation),
                style = DialogTitleStyle
            )
        },
        text = {
            TextContentWrapper(
                modifier = Modifier.padding(bottom = DialogDefaults.ContentPadding),
                textContent = textContent(R.string.settings_link_history__text_clear_confirmation)
            )
        },
        onDismissRequest = dismiss,
        dismissButton = {
            TextButton(onClick = dismiss) {
                Text(text = stringResource(id = CommonR.string.generic__button_text_cancel))
            }
        },
        confirmButton = {
            TextButton(onClick = confirm) {
                Text(text = stringResource(id = R.string.clear))
            }
        }
    )
}

@Composable
private fun DeleteLinkHistoryEntryDialog(
    dismiss: () -> Unit,
    confirm: () -> Unit,
) {
    AlertDialog(
        icon = {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = stringResource(id = R.string.generic__button_text_delete)
            )
        },
        title = {
            Text(
                text = stringResource(id = R.string.settings_link_history__title_delete_entry_confirmation),
                style = DialogTitleStyle
            )
        },
        text = {
            TextContentWrapper(
                modifier = Modifier.padding(bottom = DialogDefaults.ContentPadding),
                textContent = textContent(R.string.settings_link_history__text_delete_entry_confirmation)
            )
        },
        onDismissRequest = dismiss,
        dismissButton = {
            TextButton(onClick = dismiss) {
                Text(text = stringResource(id = CommonR.string.generic__button_text_cancel))
            }
        },
        confirmButton = {
            TextButton(onClick = confirm) {
                Text(text = stringResource(id = R.string.generic__button_text_delete))
            }
        }
    )
}
