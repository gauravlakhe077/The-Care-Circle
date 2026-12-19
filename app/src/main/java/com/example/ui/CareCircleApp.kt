package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Elderly
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Elderly
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.CareCircleUiState
import com.example.model.CareRoute
import com.example.ui.components.CareCircleBrandMark
import com.example.ui.components.StatusBadge
import com.example.ui.components.BadgeTone
import com.example.ui.screens.CareScheduleScreen
import com.example.ui.screens.FamilyDashboardScreen
import com.example.ui.screens.HealthcareDashboardScreen
import com.example.ui.screens.LandingScreen
import com.example.ui.screens.NeighborDashboardScreen
import com.example.ui.screens.OlderAdultDashboardScreen
import com.example.ui.screens.PrivacyConsentScreen
import com.example.viewmodel.CareCircleViewModel

private data class NavDest(
    val route: CareRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val primaryDestinations = listOf(
    NavDest(CareRoute.FamilyDashboard, "Family", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    NavDest(CareRoute.CareSchedule, "Schedule", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    NavDest(CareRoute.OlderAdultDashboard, "Mr. Rao", Icons.Rounded.Elderly, Icons.Outlined.Elderly),
    NavDest(CareRoute.PrivacyConsent, "Privacy", Icons.Rounded.Shield, Icons.Outlined.Shield),
)

private val allRoleChoices = listOf(
    Triple(CareRoute.Landing, "Landing Overview", Icons.Rounded.Home),
    Triple(CareRoute.FamilyDashboard, "Ananya Rao — Family Dashboard", Icons.Rounded.Dashboard),
    Triple(CareRoute.OlderAdultDashboard, "Mr. Rao — Older Adult View", Icons.Rounded.Elderly),
    Triple(CareRoute.NeighborDashboard, "Suresh Nair — Neighbor View", Icons.Rounded.VolunteerActivism),
    Triple(CareRoute.HealthcareDashboard, "Dr. Mehta — Healthcare Pro", Icons.Rounded.MedicalServices),
    Triple(CareRoute.CareSchedule, "Care Schedule — Task Planner", Icons.Rounded.CalendarMonth),
    Triple(CareRoute.PrivacyConsent, "Privacy & Consent — RBAC Matrix", Icons.Rounded.Shield),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CareCircleApp(
    viewModel: CareCircleViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showRoleSheet by remember { mutableStateOf(false) }

    BackHandler(enabled = uiState.currentRoute != CareRoute.Landing) {
        viewModel.navigateBack()
    }

    val isLanding = uiState.currentRoute == CareRoute.Landing

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                if (!isLanding) {
                    CareCircleWorkspaceTopBar(
                        currentRoute = uiState.currentRoute,
                        unreadNotifications = uiState.unreadNotifications,
                        onHomeClick = { viewModel.navigateTo(CareRoute.Landing) },
                        onOpenRoleSwitcher = { showRoleSheet = true },
                    )
                }
            },
            bottomBar = {
                if (!isLanding && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        tonalElevation = 0.dp,
                        modifier = Modifier.navigationBarsPadding(),
                    ) {
                        primaryDestinations.forEach { dest ->
                            val selected = uiState.currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                modifier = Modifier.testTag("nav_bar_${dest.route.name.lowercase()}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (!isLanding && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier.padding(vertical = 8.dp),
                    ) {
                        val railItems = listOf(
                            NavDest(CareRoute.Landing, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
                            NavDest(CareRoute.FamilyDashboard, "Family", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
                            NavDest(CareRoute.CareSchedule, "Schedule", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
                            NavDest(CareRoute.OlderAdultDashboard, "Mr. Rao", Icons.Rounded.Elderly, Icons.Outlined.Elderly),
                            NavDest(CareRoute.NeighborDashboard, "Neighbor", Icons.Rounded.VolunteerActivism, Icons.Outlined.VolunteerActivism),
                            NavDest(CareRoute.HealthcareDashboard, "Doctor", Icons.Rounded.MedicalServices, Icons.Outlined.MedicalServices),
                            NavDest(CareRoute.PrivacyConsent, "Privacy", Icons.Rounded.Shield, Icons.Outlined.Shield),
                        )
                        railItems.forEach { dest ->
                            val selected = uiState.currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                            )
                        }
                    }
                }

                AnimatedContent(
                    targetState = uiState.currentRoute,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "carecircle_route_transition",
                    modifier = Modifier.weight(1f),
                ) { route ->
                    RouteContent(
                        route = route,
                        uiState = uiState,
                        viewModel = viewModel,
                    )
                }
            }
        }

        if (showRoleSheet) {
            ModalBottomSheet(
                onDismissRequest = { showRoleSheet = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Switch CareCircle View",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "All dashboards share live synchronized state for Mr. Rao.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                    allRoleChoices.forEach { (route, label, icon) ->
                        val selected = uiState.currentRoute == route
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = if (selected) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .clip(MaterialTheme.shapes.medium)
                                .clickable {
                                    showRoleSheet = false
                                    viewModel.navigateTo(route)
                                }
                                .testTag("switch_role_${route.name.lowercase()}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp),
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                if (selected) {
                                    StatusBadge(label = "Active", tone = BadgeTone.Info)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CareCircleWorkspaceTopBar(
    currentRoute: CareRoute,
    unreadNotifications: Int,
    onHomeClick: () -> Unit,
    onOpenRoleSwitcher: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onHomeClick)
                        .testTag("topbar_brand_home"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CareCircleBrandMark(size = 34.dp, showWordmark = false)
                    Column {
                        Text(
                            text = currentRoute.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "CareCircle • Mr. Rao",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (unreadNotifications > 0) {
                        StatusBadge(
                            label = "$unreadNotifications Alert${if (unreadNotifications == 1) "" else "s"}",
                            tone = BadgeTone.Error,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenRoleSwitcher)
                            .testTag("open_role_switcher_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SwapHoriz,
                                contentDescription = "Switch role view",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "Roles",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
        }
    }
}

@Composable
private fun RouteContent(
    route: CareRoute,
    uiState: CareCircleUiState,
    viewModel: CareCircleViewModel,
) {
    when (route) {
        CareRoute.Landing -> LandingScreen(
            uiState = uiState,
            onNavigate = viewModel::navigateTo,
        )

        CareRoute.FamilyDashboard -> FamilyDashboardScreen(
            uiState = uiState,
            onSetDemoStep = viewModel::setDemoStep,
            onNavigate = viewModel::navigateTo,
        )

        CareRoute.OlderAdultDashboard -> OlderAdultDashboardScreen(
            uiState = uiState,
            onConfirmSafe = viewModel::confirmMrRaoSafe,
            onRequestAssistance = viewModel::requestAssistance,
            onConfirmArrival = viewModel::confirmSureshArrival,
            onToggleConsent = viewModel::toggleSimpleConsent,
            onNavigate = viewModel::navigateTo,
        )

        CareRoute.NeighborDashboard -> NeighborDashboardScreen(
            uiState = uiState,
            onToggleAvailability = viewModel::toggleNeighborAvailability,
            onSelectArrivalTime = viewModel::updateExpectedArrival,
            onAcceptVisit = viewModel::acceptNeighborVisit,
            onCompleteVisit = viewModel::completeNeighborVisit,
            onDeclineVisit = viewModel::declineNeighborVisit,
        )

        CareRoute.HealthcareDashboard -> HealthcareDashboardScreen(
            uiState = uiState,
            onMarkConcernReviewed = viewModel::markConcernReviewed,
            onAddFollowUpNote = viewModel::addFollowUpNote,
        )

        CareRoute.CareSchedule -> CareScheduleScreen(
            uiState = uiState,
            onCreateTask = viewModel::addScheduledTask,
        )

        CareRoute.PrivacyConsent -> PrivacyConsentScreen(
            uiState = uiState,
            onTogglePermission = viewModel::toggleConsentMatrixCell,
        )
    }
}
