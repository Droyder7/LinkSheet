package fe.linksheet.composable.page.home

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import app.linksheet.compose.extension.collectOnIO
import app.linksheet.compose.theme.HeadlineAlmostLargeStyle
import app.linksheet.feature.shizuku.ui.ShizukuCard
import app.linksheet.feature.wiki.navigation.MarkdownViewerRoute
import app.linksheet.util.buildconfig.BuildType
import app.linksheet.util.buildconfig.StaticBuildInfo
import fe.android.compose.dialog.helper.confirm.ConfirmActionDialog
import fe.android.compose.dialog.helper.confirm.rememberConfirmActionDialog
import fe.composekit.component.ContentType
import fe.composekit.component.list.column.SaneLazyColumnLayout
import fe.composekit.lifecycle.collectRefreshableAsStateWithLifecycle
import fe.composekit.preference.collectAsStateWithLifecycle
import fe.linksheet.R
import fe.linksheet.composable.page.home.card.NightlyExperimentsCard
import fe.linksheet.composable.page.home.card.OpenCopiedLink
import fe.linksheet.composable.page.home.card.compat.MiuiCompatCardWrapper
import fe.linksheet.composable.page.home.card.news.ChangelogCard
import fe.linksheet.composable.page.home.card.news.ExperimentUpdatedCard
import fe.linksheet.composable.page.home.card.status.StatusCardWrapper
import fe.linksheet.composable.page.settings.privacy.ClearLinkHistoryAction
import fe.linksheet.composable.page.settings.privacy.LinkHistoryDialogAction
import fe.linksheet.composable.page.settings.privacy.LinkHistoryDialogContent
import fe.linksheet.composable.page.settings.privacy.linkHistoryList
import fe.linksheet.extension.android.showToast
import fe.linksheet.module.database.entity.LinkHistory
import fe.linksheet.module.viewmodel.LinkHistoryViewModel
import fe.linksheet.module.viewmodel.MainViewModel
import fe.linksheet.navigation.settingsRoute
import fe.linksheet.usecase.ClipboardState
import fe.linksheet.util.LinkSheet
import fe.linksheet.util.buildconfig.LinkSheetAppConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.viewmodel.koinActivityViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainRoute(
    navController: NavHostController,
    viewModel: MainViewModel = koinActivityViewModel(),
    linkHistoryViewModel: LinkHistoryViewModel = koinViewModel(),
) {
    var showHistorySheet by rememberSaveable { mutableStateOf(false) }
    val activity = LocalActivity.current
    val coroutineScope = rememberCoroutineScope()

    val history by linkHistoryViewModel.history.collectOnIO()
    val raindropInFlight by linkHistoryViewModel.raindropInFlight.collectAsStateWithLifecycle()
    val confirmDialog = rememberConfirmActionDialog<LinkHistoryDialogAction>()

    LaunchedEffect(Unit) {
        linkHistoryViewModel.raindropEvents.collect { event ->
            val textId = when (event) {
                LinkHistoryViewModel.RaindropEvent.Saved -> R.string.settings_raindrop__toast_bookmark_saved
                LinkHistoryViewModel.RaindropEvent.Removed -> R.string.settings_raindrop__toast_bookmark_removed
                LinkHistoryViewModel.RaindropEvent.Failed -> R.string.settings_raindrop__toast_bookmark_failed
                LinkHistoryViewModel.RaindropEvent.NotConfigured -> R.string.settings_raindrop__toast_not_configured
            }

            activity?.showToast(textId = textId, duration = Toast.LENGTH_SHORT)
        }
    }

    ConfirmActionDialog(
        state = confirmDialog,
        onConfirm = { action ->
            when (action) {
                LinkHistoryDialogAction.ClearAll -> linkHistoryViewModel.clearAll()
            }
        },
        onDismiss = {}
    ) { action ->
        LinkHistoryDialogContent(
            action = action,
            dismiss = confirmDialog::dismiss,
            confirm = confirmDialog::confirm
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = { navController.navigate(settingsRoute) }) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(id = R.string.settings)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showHistorySheet = true }) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = stringResource(id = R.string.settings_link_history__title_link_history)
                        )
                    }
                }
            )
        }
    ) { padding ->
        MainOverviewContent(
            padding = padding,
            navController = navController,
            viewModel = viewModel,
            activity = activity,
            coroutineScope = coroutineScope
        )
    }

    if (showHistorySheet) {
        LinkHistorySheet(
            history = history,
            raindropInFlight = raindropInFlight,
            onBookmark = linkHistoryViewModel::toggleRaindropBookmark,
            onDismiss = { showHistorySheet = false },
            onClearAll = { confirmDialog.open(LinkHistoryDialogAction.ClearAll) }
        )
    }
}

@Composable
private fun MainOverviewContent(
    padding: PaddingValues,
    navController: NavHostController,
    viewModel: MainViewModel,
    activity: Activity?,
    coroutineScope: CoroutineScope,
) {
    val clipboardContent by viewModel.clipboardUseCase.contentFlow.collectAsStateWithLifecycle()
    val newShizuku by viewModel.shizukuEnabled.collectAsStateWithLifecycle()
    val newDefaultsDismissed by viewModel.newDefaultsDismissed.collectAsStateWithLifecycle()
    val changelogDismissed by viewModel.changelogUseCase.showChangelog.collectAsStateWithLifecycle(
        initialValue = true
    )

    val showMiuiAlert by viewModel.showMiuiAlert.collectRefreshableAsStateWithLifecycle(
        minActiveState = Lifecycle.State.RESUMED,
        initialValue = false
    )

    val defaultBrowser by viewModel.defaultBrowser.collectAsStateWithLifecycle(
        minActiveState = Lifecycle.State.RESUMED,
        initialValue = true
    )

    SaneLazyColumnLayout(padding = padding, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        item(key = R.string.app_name, contentType = ContentType.TextItem) {
            Text(
                modifier = Modifier,
                text = stringResource(id = R.string.app_name),
                style = HeadlineAlmostLargeStyle
            )
        }

        item(key = R.string.thanks_for_donating, contentType = ContentType.TextItem) {
            if (!LinkSheetAppConfig.showDonationBanner()) {
                Text(text = stringResource(id = R.string.thanks_for_donating))
            } else if (!StaticBuildInfo.IsDebug) {
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        if (viewModel.debugMenu.enabled) {
            item {
                viewModel.debugMenu.SlotContent(navigate = navController::navigate)
            }
        }

        item(
            key = R.string.settings_main_setup_success__title_linksheet_setup_success,
            contentType = ContentType.ClickableAlert
        ) {
            StatusCardWrapper(
                isDefaultBrowser = defaultBrowser,
                launchIntent = { viewModel.launchIntent(activity, it) },
                updateDefaultBrowser = {}
            )
        }

        if (showMiuiAlert) {
            MiuiCompatCardWrapper(
                navigate = navController::navigate,
                onClick = {
                    coroutineScope.launch {
                        if (!viewModel.updateMiuiAutoStartAppOp(activity)) {
                            activity?.showToast(
                                textId = R.string.settings_main_miui_compat__text_request_failed,
                                duration = Toast.LENGTH_LONG
                            )
                        }
                    }
                }
            )
        }

        if (StaticBuildInfo.isType(BuildType.Debug, BuildType.Nightly)) {
            item(
                key = R.string.nightly_experiments_card,
                contentType = ContentType.ClickableAlert
            ) {
                NightlyExperimentsCard(navigate = { navController.navigate(it) })
            }
        }

        if (newShizuku) {
            item {
                ShizukuCard(
                    activity = activity!!,
                    useCase = viewModel.shizukuStatusUseCase
                )
            }
        }

        if (!newDefaultsDismissed) {
            item(
                key = R.string.settings_main_experiment_news__title_experiment_state_updated,
                contentType = ContentType.ClickableAlert
            ) {
                ExperimentUpdatedCard(
                    onClick = {
                        navController.navigate(MarkdownViewerRoute(LinkSheet.WikiExperiments))
                    },
                    onDismiss = {
                        viewModel.newDefaultsDismissed(true)
                    }
                )
            }
        }

        if (!changelogDismissed && StaticBuildInfo.CurrentType == BuildType.Debug) {
            item(
                key = R.string.settings_main_changelog__title_changelog,
                contentType = ContentType.ClickableAlert
            ) {
                ChangelogCard(
                    version = viewModel.changelogUseCase.version,
                    onClick = {},
                    onDismiss = {
                        viewModel.changelogUseCase.dismiss()
                    }
                )
            }
        }

        if (clipboardContent is ClipboardState.Content) {
            item(key = R.string.open_copied_link, contentType = ContentType.ClickableAlert) {
                OpenCopiedLink(
                    uri = (clipboardContent as? ClipboardState.Content)!!.content,
                    navigate = { navController.navigate(it) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LinkHistorySheet(
    history: List<LinkHistory>,
    raindropInFlight: Set<String>,
    onBookmark: (LinkHistory) -> Unit,
    onDismiss: () -> Unit,
    onClearAll: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(id = R.string.settings_link_history__title_link_history),
                    style = MaterialTheme.typography.titleLarge
                )
                ClearLinkHistoryAction(
                    visible = history.isNotEmpty(),
                    onClick = onClearAll
                )
            }
        }

        SaneLazyColumnLayout(padding = PaddingValues()) {
            linkHistoryList(
                history = history,
                raindropInFlight = raindropInFlight,
                onBookmark = onBookmark
            )
        }
    }
}
