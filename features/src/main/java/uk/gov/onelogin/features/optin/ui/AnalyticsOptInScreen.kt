package uk.gov.onelogin.features.optin.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import uk.gov.android.onelogin.core.R
import uk.gov.android.ui.componentsv2.button.ButtonTypeV2
import uk.gov.android.ui.componentsv2.button.GdsButton
import uk.gov.android.ui.componentsv2.heading.GdsHeading
import uk.gov.android.ui.componentsv2.heading.GdsHeadingAlignment
import uk.gov.android.ui.componentsv2.heading.GdsHeadingStyle
import uk.gov.android.ui.theme.m3.GdsTheme
import uk.gov.android.ui.theme.m3.Typography
import uk.gov.android.ui.theme.mediumPadding
import uk.gov.android.ui.theme.smallPadding
import uk.gov.android.ui.theme.xsmallPadding
import uk.gov.onelogin.core.ui.meta.ExcludeFromJacocoGeneratedReport
import uk.gov.onelogin.core.ui.meta.ScreenPreview
import uk.gov.onelogin.core.ui.pages.EdgeToEdgePage

const val OPTIN_HEADER_TRAVERSAL_ORDER = 0f
const val OPTIN_BODY_TRAVERSAL_ORDER = 1f
const val OPTIN_PRIVACY_LINK_TRAVERSAL_ORDER = 2f
const val OPTIN_CTA_BUTTON_TRAVERSAL_ORDER = 3f
const val OPTIN_SKIP_BUTTON_TRAVERSAL_ORDER = 4f

@Composable
fun OptInScreen(viewModel: OptInViewModel = hiltViewModel()) {
    val uriHandler = LocalUriHandler.current
    val state = viewModel.uiState.collectAsState(OptInUIState.PreChoice)
    BackHandler(enabled = true) { viewModel.goToSignIn() }
    GdsTheme {
        OptInBody(
            uiState = state.value,
            onPrivacyNotice = { uri ->
                uriHandler.openUri(uri)
            },
            onShare = {
                viewModel.optIn()
                viewModel.goToSignIn()
            },
            onDoNotShare = {
                viewModel.optOut()
                viewModel.goToSignIn()
            },
        )
    }
}

@Composable
internal fun OptInBody(
    uiState: OptInUIState,
    onPrivacyNotice: (String) -> Unit,
    onShare: () -> Unit,
    onDoNotShare: () -> Unit,
) {
    val scrollState = rememberScrollState()
    val url = stringResource(id = R.string.privacy_notice_url)
    EdgeToEdgePage {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
        ) {
            OptInHeader()
            OptInContent(onPrivacyNotice, url)
            Spacer(modifier = Modifier.weight(1f))
            OptInButtons(onShare, uiState, onDoNotShare)
        }
    }
}

@Composable
private fun OptInHeader() {
    GdsHeading(
        modifier =
            Modifier
                .semantics(mergeDescendants = true) {
                    traversalIndex = OPTIN_HEADER_TRAVERSAL_ORDER
                }
                .padding(horizontal = smallPadding)
                .padding(top = mediumPadding),
        text = stringResource(id = R.string.app_analyticsPermissionTitle),
        style = GdsHeadingStyle.LargeTitle,
        textAlign = GdsHeadingAlignment.LeftAligned,
    )
}

@Composable
private fun OptInContent(onPrivacyNotice: (String) -> Unit, url: String) {
    Text(
        modifier =
            Modifier
                .padding(all = smallPadding)
                .semantics(mergeDescendants = true) { traversalIndex = OPTIN_BODY_TRAVERSAL_ORDER },
        color = MaterialTheme.colorScheme.onBackground,
        style = MaterialTheme.typography.bodyLarge,
        text = stringResource(id = R.string.app_analyticsPermissionBody),
    )
    PrivacyNotice(
        modifier =
            Modifier
                .padding(horizontal = smallPadding)
                .semantics(mergeDescendants = true) {
                    traversalIndex = OPTIN_PRIVACY_LINK_TRAVERSAL_ORDER
                },
        style = MaterialTheme.typography.bodyLarge,
        privacyNoticeLink = stringResource(id = R.string.app_privacyNoticeLink),
        onPrivacyNotice = { onPrivacyNotice(url) },
    )
}

@Composable
private fun OptInButtons(onShare: () -> Unit, uiState: OptInUIState, onDoNotShare: () -> Unit) {
    GdsButton(
        text = stringResource(R.string.app_shareAnalyticsButton),
        buttonType = ButtonTypeV2.Primary(),
        onClick = onShare,
        modifier =
            Modifier
                .padding(horizontal = smallPadding)
                .padding(top = xsmallPadding)
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {
                    traversalIndex = OPTIN_CTA_BUTTON_TRAVERSAL_ORDER
                },
        enabled = uiState.hasButtonsOn,
    )
    GdsButton(
        text = stringResource(R.string.app_doNotShareAnalytics),
        buttonType = ButtonTypeV2.Secondary(),
        onClick = onDoNotShare,
        modifier =
            Modifier
                .padding(horizontal = smallPadding, vertical = xsmallPadding)
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {
                    traversalIndex = OPTIN_SKIP_BUTTON_TRAVERSAL_ORDER
                },
        enabled = uiState.hasButtonsOn,
    )
}

@ExcludeFromJacocoGeneratedReport
@ScreenPreview
@Composable
internal fun OptInPreview() {
    GdsTheme {
        OptInBody(
            uiState = OptInUIState.PreChoice,
            onPrivacyNotice = {},
            onShare = {},
            onDoNotShare = {},
        )
    }
}
