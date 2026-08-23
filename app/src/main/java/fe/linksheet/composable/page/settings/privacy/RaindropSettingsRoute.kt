package fe.linksheet.composable.page.settings.privacy

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.linksheet.compose.page.SaneScaffoldSettingsPage
import app.linksheet.compose.theme.DialogTitleStyle
import fe.android.compose.text.ComposableTextContent.Companion.content
import fe.android.compose.text.StringResourceContent.Companion.textContent
import fe.android.compose.text.TextContentWrapper
import fe.composekit.component.dialog.DialogDefaults
import fe.composekit.component.dialog.SaneAlertDialogTextButton
import fe.composekit.component.dialog.SaneIconAlertDialog
import fe.composekit.component.list.column.shape.ClickableShapeListItem
import fe.linksheet.R
import fe.linksheet.module.viewmodel.RaindropSettingsViewModel
import fe.linksheet.module.viewmodel.RaindropSettingsViewModel.VerificationState
import org.koin.androidx.compose.koinViewModel
import app.linksheet.compose.R as CommonR

@Composable
fun RaindropSettingsRoute(
    onBackPressed: () -> Unit,
    viewModel: RaindropSettingsViewModel = koinViewModel(),
) {
    val apiToken by viewModel.apiToken.stateFlow.collectAsStateWithLifecycle()
    val verificationState by viewModel.verificationState.collectAsStateWithLifecycle()

    var showTokenDialog by rememberSaveable { mutableStateOf(false) }
    if (showTokenDialog) {
        RaindropTokenDialog(
            initialToken = apiToken.orEmpty(),
            onDismiss = { showTokenDialog = false },
            onSave = {
                viewModel.setApiToken(it)
                showTokenDialog = false
            }
        )
    }

    SaneScaffoldSettingsPage(
        headline = stringResource(id = R.string.settings_raindrop__title),
        onBackPressed = onBackPressed,
    ) {
        group(2) {
            item(key = R.string.settings_raindrop__title_api_token) { padding, shape ->
                ClickableShapeListItem(
                    shape = shape,
                    padding = padding,
                    role = Role.Button,
                    onClick = { showTokenDialog = true },
                    headlineContent = textContent(R.string.settings_raindrop__title_api_token),
                    supportingContent = textContent(
                        if (apiToken != null) R.string.settings_raindrop__text_token_set
                        else R.string.settings_raindrop__text_token_not_set
                    ),
                )
            }

            item(key = R.string.settings_raindrop__title_verify_connection) { padding, shape ->
                ClickableShapeListItem(
                    shape = shape,
                    padding = padding,
                    role = Role.Button,
                    onClick = viewModel::verifyConnection,
                    headlineContent = textContent(R.string.settings_raindrop__title_verify_connection),
                    supportingContent = verificationSupportingContent(verificationState),
                    trailingContent = {
                        if (verificationState is VerificationState.Verifying) {
                            CircularProgressIndicator(modifier = Modifier.padding(end = 16.dp))
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun verificationSupportingContent(state: VerificationState) = content {
    Text(
        text = when (state) {
            VerificationState.Idle -> stringResource(id = R.string.settings_raindrop__subtitle_verify_connection)
            VerificationState.Verifying -> stringResource(id = R.string.settings_raindrop__text_verifying)
            is VerificationState.Verified -> stringResource(
                id = R.string.settings_raindrop__text_connected_as,
                state.accountName
            )

            VerificationState.Failed -> stringResource(id = R.string.settings_raindrop__text_verification_failed)
        }
    )
}

@Composable
private fun RaindropTokenDialog(
    initialToken: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var token by rememberSaveable { mutableStateOf(initialToken) }

    SaneIconAlertDialog(
        state = rememberLazyListState(),
        icon = {
            Icon(imageVector = Icons.Rounded.Key, contentDescription = null)
        },
        title = content {
            Text(
                text = stringResource(id = R.string.settings_raindrop__title_api_token),
                style = DialogTitleStyle
            )
        },
        onDismiss = onDismiss,
        dismissButton = {
            SaneAlertDialogTextButton(
                content = textContent(CommonR.string.generic__button_text_cancel),
                onClick = onDismiss
            )
        },
        confirmButton = {
            SaneAlertDialogTextButton(
                enabled = token.isNotBlank(),
                content = textContent(R.string.generic__button_text_save),
                onClick = { onSave(token.trim()) }
            )
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            TextContentWrapper(
                modifier = Modifier.padding(bottom = DialogDefaults.ContentPadding),
                textContent = textContent(R.string.settings_raindrop__subtitle_api_token)
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = token,
                onValueChange = { token = it },
                singleLine = true,
            )
        }
    }
}
