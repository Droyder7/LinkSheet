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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.net.toUri
import app.linksheet.compose.extension.listHelper
import app.linksheet.compose.theme.DialogTitleStyle
import app.linksheet.compose.util.listState
import fe.android.compose.text.ComposableTextContent.Companion.content
import fe.android.compose.text.DefaultContent.Companion.text
import fe.android.compose.text.StringResourceContent.Companion.textContent
import fe.android.compose.text.TextContentWrapper
import fe.composekit.component.dialog.DialogDefaults
import fe.composekit.component.list.column.shape.ClickableShapeListItem
import fe.composekit.layout.column.SaneLazyListScope
import fe.linksheet.R
import fe.linksheet.module.database.entity.LinkHistory
import fe.linksheet.util.intent.StandardIntents
import fe.std.javatime.extension.unixMillisUtc
import fe.std.javatime.time.localizedString
import app.linksheet.compose.R as CommonR

/**
 * Reusable link history UI. The list itself lives on the main screen (as a tab), while the
 * record/retention preferences stay in [LinkHistorySettingsRoute].
 */
sealed interface LinkHistoryDialogAction {
    data object ClearAll : LinkHistoryDialogAction
    data class Delete(val entry: LinkHistory) : LinkHistoryDialogAction
}

@Composable
fun LinkHistoryDialogContent(
    action: LinkHistoryDialogAction,
    dismiss: () -> Unit,
    confirm: () -> Unit,
) {
    when (action) {
        LinkHistoryDialogAction.ClearAll -> ClearLinkHistoryDialog(dismiss = dismiss, confirm = confirm)
        is LinkHistoryDialogAction.Delete -> DeleteLinkHistoryEntryDialog(dismiss = dismiss, confirm = confirm)
    }
}

@Composable
fun ClearLinkHistoryAction(visible: Boolean, onClick: () -> Unit) {
    if (!visible) return

    IconButton(onClick = onClick) {
        Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = stringResource(id = R.string.settings_link_history__title_clear)
        )
    }
}

fun SaneLazyListScope.linkHistoryList(
    history: List<LinkHistory>,
    onDelete: (LinkHistory) -> Unit,
) {
    listHelper(
        noItems = R.string.settings_link_history__text_no_entries,
        listState = listState(history),
        list = history,
        listKey = { it.id },
    ) { entry, padding, shape ->
        val context = LocalContext.current
        val appLabel = remember(entry.packageName) { resolveAppLabel(context, entry.packageName) }

        LinkHistoryListItem(
            entry = entry,
            appLabel = appLabel,
            shape = shape,
            padding = padding,
            onOpen = { context.startActivity(StandardIntents.createSelfIntent(entry.url.toUri())) },
            onDelete = { onDelete(entry) }
        )
    }
}

private fun resolveAppLabel(context: Context, packageName: String): String = runCatching {
    val pm = context.packageManager
    pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
}.getOrDefault(packageName)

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
private fun ClearLinkHistoryDialog(dismiss: () -> Unit, confirm: () -> Unit) {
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
private fun DeleteLinkHistoryEntryDialog(dismiss: () -> Unit, confirm: () -> Unit) {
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
