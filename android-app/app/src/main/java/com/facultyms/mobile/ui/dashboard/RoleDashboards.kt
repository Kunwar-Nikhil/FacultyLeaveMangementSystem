package com.facultyms.mobile.ui.dashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Approval
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PendingActions
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.ReportGmailerrorred
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Summarize
import androidx.compose.material.icons.outlined.SupervisorAccount
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.facultyms.mobile.core.DateUtils
import com.facultyms.mobile.data.remote.dto.LeaveCountsDto
import com.facultyms.mobile.data.remote.dto.LeaveDto
import com.facultyms.mobile.data.remote.dto.UserDto
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import java.util.Locale

private object DashboardColors {
    val Primary = Color(0xFFA594F9)
    val PrimaryVariant = Color(0xFF8B7AE7)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceMuted = Color(0xFFE5D9F2)
    val SurfaceSubtle = Color(0xFFF8F4FF)
    val Background = Color(0xFFF5EFFF)
    val TextPrimary = Color(0xFF2E2547)
    val TextSecondary = Color(0xFF6E6392)
    val Divider = Color(0xFFE5D9F2)
    val OnPrimary = Color(0xFFFFFFFF)
    val Approved = Color(0xFF7BB78F)
    val Pending = Color(0xFFA594F9)
    val Rejected = Color(0xFFE07A90)
    val Escalated = Color(0xFF8B7AE7)
}

private val DashboardColorScheme = lightColorScheme(
    primary = DashboardColors.Primary,
    onPrimary = DashboardColors.OnPrimary,
    primaryContainer = DashboardColors.SurfaceMuted,
    onPrimaryContainer = DashboardColors.TextPrimary,
    secondary = DashboardColors.PrimaryVariant,
    onSecondary = DashboardColors.OnPrimary,
    background = DashboardColors.Background,
    onBackground = DashboardColors.TextPrimary,
    surface = DashboardColors.Surface,
    onSurface = DashboardColors.TextPrimary,
    surfaceVariant = DashboardColors.SurfaceSubtle,
    onSurfaceVariant = DashboardColors.TextSecondary,
    error = DashboardColors.Rejected,
    onError = DashboardColors.OnPrimary,
)

private val DashboardShape = RoundedCornerShape(18.dp)
private val ScreenPadding = 16.dp
private val SectionSpacing = 16.dp
private val CardPadding = 16.dp
private data class SummaryMetric(
    val label: String,
    val value: String,
    val icon: ImageVector,
    val tint: Color,
)

private data class ActivityUi(
    val title: String,
    val subtitle: String,
    val status: String,
    val timestamp: String,
)

private data class DashboardNotification(
    val id: String,
    val title: String,
    val subtitle: String,
    val status: String,
    val timestamp: String,
)

private data class DepartmentLoad(
    val department: String,
    val pending: Int,
    val totalDays: Int,
)

@Composable
fun RoleBasedDashboardScreen(
    user: UserDto?,
    isAdmin: Boolean,
    uiState: DashboardUiState,
    onRefresh: () -> Unit,
    onApproveLeave: (String) -> Unit,
    onRejectLeave: (String) -> Unit,
    onForwardToDean: (String) -> Unit,
    onMarkNotificationShown: (String) -> Unit,
    onOpenProfile: () -> Unit,
    onConsumedMessages: () -> Unit,
) {
    val role = remember(user?.email, isAdmin) { resolveRole(isAdmin, user?.email) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.error, uiState.actionMessage) {
        val message = uiState.error ?: uiState.actionMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            onConsumedMessages()
        }
    }

    MaterialTheme(colorScheme = DashboardColorScheme) {
        Surface(color = DashboardColors.Background) {
            when (role) {
                AdminRole.HOD -> HodDashboardScreen(
                    user = user,
                    state = uiState,
                    snackbarHostState = snackbarHostState,
                    onRefresh = onRefresh,
                    onApproveLeave = onApproveLeave,
                    onRejectLeave = onRejectLeave,
                    onForwardToDean = onForwardToDean,
                    onOpenProfile = onOpenProfile,
                )

                AdminRole.DEAN -> DeanDashboardScreen(
                    user = user,
                    state = uiState,
                    snackbarHostState = snackbarHostState,
                    onRefresh = onRefresh,
                    onApproveLeave = onApproveLeave,
                    onRejectLeave = onRejectLeave,
                    onOpenProfile = onOpenProfile,
                )

                AdminRole.FACULTY -> FacultyDashboardScreen(
                    user = user,
                    counts = uiState.counts,
                    notifications = uiState.notifications,
                    loading = uiState.loading,
                    snackbarHostState = snackbarHostState,
                    onRefresh = onRefresh,
                    onMarkNotificationShown = onMarkNotificationShown,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun FacultyDashboardScreen(
    user: UserDto?,
    counts: LeaveCountsDto?,
    notifications: List<LeaveDto>,
    loading: Boolean,
    snackbarHostState: SnackbarHostState,
    onRefresh: () -> Unit,
    onMarkNotificationShown: (String) -> Unit,
) {
    var showNotifications by rememberSaveable { mutableStateOf(false) }
    val pullRefreshState = rememberPullRefreshState(
        refreshing = loading,
        onRefresh = onRefresh,
    )
    val notificationItems = remember(notifications) {
        notifications.map { leave ->
            DashboardNotification(
                id = leave.id,
                title = "${leave.leaveType?.name ?: "Leave"} • ${DateUtils.formatIsoDate(leave.fromDate)} to ${DateUtils.formatIsoDate(leave.toDate)}",
                subtitle = leave.reason,
                status = leave.status,
                timestamp = "Updated ${DateUtils.formatIsoDate(leave.updatedAt)}",
            )
        }
    }

    Scaffold(
        containerColor = DashboardColors.Background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            RoleTopBar(
                greetingName = user?.fullName ?: "Faculty",
                roleLabel = "Faculty",
                subtitle = user?.department ?: "Department",
                photoUrl = user?.photoUrl,
                notificationCount = notificationItems.size,
                onOpenNotifications = { showNotifications = true },
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .pullRefresh(pullRefreshState),
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(SectionSpacing),
            ) {
                item {
                    SectionHeader(
                        title = "Leave Overview",
                        subtitle = "Track your requests and outcomes.",
                    )
                }
                item {
                    SummaryGrid(
                        metrics = listOf(
                            SummaryMetric(
                                label = "Total",
                                value = (counts?.total ?: 0).toString(),
                                icon = Icons.Outlined.Summarize,
                                tint = DashboardColors.Primary,
                            ),
                            SummaryMetric(
                                label = "Pending",
                                value = (counts?.pending ?: 0).toString(),
                                icon = Icons.Outlined.PendingActions,
                                tint = DashboardColors.Pending,
                            ),
                            SummaryMetric(
                                label = "Approved",
                                value = (counts?.approved ?: 0).toString(),
                                icon = Icons.Outlined.CheckCircle,
                                tint = DashboardColors.Approved,
                            ),
                            SummaryMetric(
                                label = "Rejected",
                                value = (counts?.rejected ?: 0).toString(),
                                icon = Icons.Outlined.ErrorOutline,
                                tint = DashboardColors.Rejected,
                            ),
                        ),
                    )
                }
                item {
                    SectionHeader(
                        title = "Latest Updates",
                        subtitle = "Recent decision notifications",
                    )
                }

                if (loading) {
                    item {
                        LoadingStateView(text = "Refreshing dashboard...")
                    }
                } else if (notifications.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "No updates right now",
                            description = "Approved/rejected decisions will appear here.",
                            icon = Icons.Outlined.Notifications,
                        )
                    }
                } else {
                    items(notifications, key = { it.id }) { leave ->
                        ActivityListItem(
                            title = "${leave.leaveType?.name ?: "Leave"} • ${DateUtils.formatIsoDate(leave.fromDate)} to ${DateUtils.formatIsoDate(leave.toDate)}",
                            subtitle = leave.reason,
                            status = leave.status,
                            timestamp = "Updated ${DateUtils.formatIsoDate(leave.updatedAt)}",
                            onClick = { onMarkNotificationShown(leave.id) },
                        )
                    }
                }
            }

            PullRefreshIndicator(
                refreshing = loading,
                state = pullRefreshState,
                modifier = Modifier.align(Alignment.TopCenter),
                contentColor = DashboardColors.Primary,
            )
        }
    }

    NotificationCenterDialog(
        visible = showNotifications,
        title = "Notifications",
        subtitle = "Recent leave decision updates",
        items = notificationItems,
        emptyMessage = "No notifications right now.",
        onDismiss = { showNotifications = false },
        onItemClick = { item ->
            onMarkNotificationShown(item.id)
            showNotifications = false
        },
    )
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun HodDashboardScreen(
    user: UserDto?,
    state: DashboardUiState,
    snackbarHostState: SnackbarHostState,
    onRefresh: () -> Unit,
    onApproveLeave: (String) -> Unit,
    onRejectLeave: (String) -> Unit,
    onForwardToDean: (String) -> Unit,
    onOpenProfile: () -> Unit,
) {
    var pendingAction by remember { mutableStateOf<Pair<LeaveDto, String>?>(null) }
    var detailLeave by remember { mutableStateOf<LeaveDto?>(null) }
    var showNotifications by rememberSaveable { mutableStateOf(false) }
    val leaves = state.adminLeaves

    val departmentName = user?.department?.takeIf { it.isNotBlank() } ?: "Department"
    val overview = remember(leaves, state.recentDecisions) {
        listOf(
            SummaryMetric(
                label = "Faculty",
                value = leaves.mapNotNull { it.user?.id }.distinct().size.toString(),
                icon = Icons.Outlined.Group,
                tint = DashboardColors.Primary,
            ),
            SummaryMetric(
                label = "Pending Requests",
                value = leaves.size.toString(),
                icon = Icons.Outlined.PendingActions,
                tint = DashboardColors.Pending,
            ),
            SummaryMetric(
                label = "Approved",
                value = state.recentDecisions.count { it.status == "approved" }.toString(),
                icon = Icons.Outlined.CheckCircle,
                tint = DashboardColors.Approved,
            ),
            SummaryMetric(
                label = "Rejected",
                value = state.recentDecisions.count { it.status == "rejected" }.toString(),
                icon = Icons.Outlined.ErrorOutline,
                tint = DashboardColors.Rejected,
            ),
        )
    }

    val activityItems = remember(leaves, state.recentDecisions) {
        val decisionActivities = state.recentDecisions.map {
            ActivityUi(
                title = "${it.facultyName} • ${it.leaveType}",
                subtitle = "${DateUtils.formatIsoDate(it.fromDate)} to ${DateUtils.formatIsoDate(it.toDate)}",
                status = it.status,
                timestamp = "Decision taken",
            )
        }

        val submitActivities = leaves.take(8).map {
            ActivityUi(
                title = "${it.user?.fullName ?: "Faculty"} submitted ${it.leaveType?.name ?: "Leave"}",
                subtitle = "${DateUtils.formatIsoDate(it.fromDate)} to ${DateUtils.formatIsoDate(it.toDate)}",
                status = "pending",
                timestamp = "Requested ${DateUtils.formatIsoDate(it.createdAt)}",
            )
        }

        (decisionActivities + submitActivities).take(10)
    }
    val notificationItems = remember(leaves, state.recentDecisions) {
        val pendingItems = leaves.take(8).map {
            DashboardNotification(
                id = it.id,
                title = "${it.user?.fullName ?: "Faculty"} • ${it.leaveType?.name ?: "Leave"}",
                subtitle = "${DateUtils.formatIsoDate(it.fromDate)} to ${DateUtils.formatIsoDate(it.toDate)}",
                status = "pending",
                timestamp = "Requested ${DateUtils.formatIsoDate(it.createdAt)}",
            )
        }
        val decisionItems = state.recentDecisions.take(6).map {
            DashboardNotification(
                id = "${it.leaveId}-${it.actedAtMillis}",
                title = "${it.facultyName} • ${it.leaveType}",
                subtitle = "${DateUtils.formatIsoDate(it.fromDate)} to ${DateUtils.formatIsoDate(it.toDate)}",
                status = it.status,
                timestamp = "Decision taken",
            )
        }
        (pendingItems + decisionItems).take(12)
    }

    val activeToday = remember(leaves) {
        leaves.count { dateRangeContainsToday(it.fromDate, it.toDate) }
    }

    val upcomingWeek = remember(leaves) {
        leaves.count { isWithinDays(it.fromDate, 7) }
    }

    val approvalRate = remember(state.recentDecisions) {
        val total = state.recentDecisions.size
        if (total == 0) 0f
        else state.recentDecisions.count { it.status == "approved" }.toFloat() / total
    }

    val pullRefreshState = rememberPullRefreshState(
        refreshing = state.loading,
        onRefresh = onRefresh,
    )

    Scaffold(
        containerColor = DashboardColors.Background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            RoleTopBar(
                greetingName = user?.fullName ?: "HOD",
                roleLabel = "HOD",
                subtitle = departmentName,
                photoUrl = user?.photoUrl,
                notificationCount = notificationItems.size,
                onOpenNotifications = { showNotifications = true },
                onOpenProfile = onOpenProfile,
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .pullRefresh(pullRefreshState),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(SectionSpacing),
            ) {
                item {
                    SectionHeader(
                        title = "Department Overview",
                        subtitle = "Live approval workload and staffing snapshot",
                    )
                }
                item { SummaryGrid(metrics = overview) }
                item {
                    AnalyticsCard(
                        title = "Approval Rate",
                        value = "${(approvalRate * 100).toInt()}%",
                        subtitle = "Based on latest decisions",
                        progress = approvalRate,
                    )
                }
                item {
                    DepartmentSummaryCard(
                        department = departmentName,
                        pendingCount = leaves.size,
                        activeOnLeave = activeToday,
                        upcomingCount = upcomingWeek,
                    )
                }

                item {
                    SectionHeader(
                        title = "Pending Approvals",
                        subtitle = "Requests requiring your action",
                    )
                }
                if (state.loading) {
                    item { LoadingStateView(text = "Loading pending approvals...") }
                } else if (leaves.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "No pending approvals",
                            description = "You're all caught up for now.",
                            icon = Icons.AutoMirrored.Outlined.FactCheck,
                        )
                    }
                } else {
                    items(leaves, key = { it.id }) { leave ->
                        RequestApprovalCard(
                            leave = leave,
                            showForward = true,
                            actionLoading = state.actionInProgressLeaveId == leave.id,
                            onApprove = { pendingAction = leave to "approved" },
                            onReject = { pendingAction = leave to "rejected" },
                            onForward = { pendingAction = leave to "forward" },
                            onViewDetails = { detailLeave = leave },
                        )
                    }
                }

                if (activityItems.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "Recent Activity",
                            subtitle = "Latest submitted and reviewed requests",
                        )
                    }
                    items(activityItems.take(6)) { activity ->
                        ActivityListItem(
                            title = activity.title,
                            subtitle = activity.subtitle,
                            status = activity.status,
                            timestamp = activity.timestamp,
                        )
                    }
                }
            }

            PullRefreshIndicator(
                refreshing = state.loading,
                state = pullRefreshState,
                modifier = Modifier.align(Alignment.TopCenter),
                contentColor = DashboardColors.Primary,
            )
        }
    }

    NotificationCenterDialog(
        visible = showNotifications,
        title = "Notifications",
        subtitle = "Pending approvals and recent decisions",
        items = notificationItems,
        emptyMessage = "No approval alerts right now.",
        onDismiss = { showNotifications = false },
    )

    pendingAction?.let { (leave, action) ->
        val actionTitle = when (action) {
            "approved" -> "Approve leave request?"
            "rejected" -> "Reject leave request?"
            else -> "Forward to Dean?"
        }

        val actionBody = when (action) {
            "approved" -> "This will approve at HOD level and move request to Dean for final decision."
            "rejected" -> "This action is final at HOD level and will reject the leave request."
            else -> "Forwarding to Dean will set HOD approval and send for final approval."
        }

        AlertDialog(
            onDismissRequest = { pendingAction = null },
            title = { Text(text = actionTitle) },
            text = { Text(text = actionBody) },
            confirmButton = {
                TextButton(
                    onClick = {
                        when (action) {
                            "approved" -> onApproveLeave(leave.id)
                            "rejected" -> onRejectLeave(leave.id)
                            else -> onForwardToDean(leave.id)
                        }
                        pendingAction = null
                    },
                ) { Text(text = "Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { pendingAction = null }) {
                    Text(text = "Cancel")
                }
            },
        )
    }

    detailLeave?.let { leave ->
        AlertDialog(
            onDismissRequest = { detailLeave = null },
            title = { Text(text = leave.user?.fullName ?: "Faculty Leave") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Type: ${leave.leaveType?.name ?: "Leave"}")
                    Text(text = "Date: ${DateUtils.formatIsoDate(leave.fromDate)} to ${DateUtils.formatIsoDate(leave.toDate)}")
                    Text(text = "Reason: ${leave.reason}")
                    Text(text = "Status: ${leave.status.uppercase(Locale.US)}")
                }
            },
            confirmButton = {
                TextButton(onClick = { detailLeave = null }) {
                    Text(text = "Close")
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterialApi::class)
@Composable
private fun DeanDashboardScreen(
    user: UserDto?,
    state: DashboardUiState,
    snackbarHostState: SnackbarHostState,
    onRefresh: () -> Unit,
    onApproveLeave: (String) -> Unit,
    onRejectLeave: (String) -> Unit,
    onOpenProfile: () -> Unit,
) {
    var selectedDepartment by rememberSaveable { mutableStateOf("All") }
    var pendingAction by remember { mutableStateOf<Pair<LeaveDto, String>?>(null) }
    var detailLeave by remember { mutableStateOf<LeaveDto?>(null) }
    var showNotifications by rememberSaveable { mutableStateOf(false) }

    val departments = remember(state.adminLeaves) {
        listOf("All") + state.adminLeaves.mapNotNull { it.user?.department }.distinct().sorted()
    }

    val visibleLeaves = remember(state.adminLeaves, selectedDepartment) {
        if (selectedDepartment == "All") state.adminLeaves
        else state.adminLeaves.filter { it.user?.department == selectedDepartment }
    }

    val departmentLoads = remember(visibleLeaves) {
        visibleLeaves
            .groupBy { it.user?.department ?: "Unknown" }
            .map { (department, leaves) ->
                DepartmentLoad(
                    department = department,
                    pending = leaves.size,
                    totalDays = leaves.sumOf { it.totalDays },
                )
            }
            .sortedByDescending { it.pending }
    }

    val monthlyRequests = remember(visibleLeaves) {
        visibleLeaves.count { isCurrentMonth(it.createdAt) }
    }

    val approvedCount = remember(state.recentDecisions) {
        state.recentDecisions.count { it.status == "approved" }
    }

    val rejectedCount = remember(state.recentDecisions) {
        state.recentDecisions.count { it.status == "rejected" }
    }

    val ratio = remember(approvedCount, rejectedCount) {
        val total = approvedCount + rejectedCount
        if (total == 0) 0f else approvedCount.toFloat() / total
    }

    val overview = remember(visibleLeaves, state.recentDecisions) {
        listOf(
            SummaryMetric(
                label = "Departments",
                value = visibleLeaves.mapNotNull { it.user?.department }.distinct().size.toString(),
                icon = Icons.Outlined.Apartment,
                tint = DashboardColors.Primary,
            ),
            SummaryMetric(
                label = "Faculty",
                value = visibleLeaves.mapNotNull { it.user?.id }.distinct().size.toString(),
                icon = Icons.Outlined.SupervisorAccount,
                tint = DashboardColors.Primary,
            ),
            SummaryMetric(
                label = "Pending Final",
                value = visibleLeaves.size.toString(),
                icon = Icons.Outlined.PendingActions,
                tint = DashboardColors.Pending,
            ),
            SummaryMetric(
                label = "Approved This Month",
                value = approvedCount.toString(),
                icon = Icons.Outlined.CheckCircle,
                tint = DashboardColors.Approved,
            ),
            SummaryMetric(
                label = "Escalated",
                value = visibleLeaves.count { it.hodStatus == "approved" && it.deanStatus == "pending" }
                    .toString(),
                icon = Icons.Outlined.ReportGmailerrorred,
                tint = DashboardColors.Escalated,
            ),
            SummaryMetric(
                label = "Rejected",
                value = rejectedCount.toString(),
                icon = Icons.Outlined.ErrorOutline,
                tint = DashboardColors.Rejected,
            ),
        )
    }

    val policyInsights = remember(visibleLeaves) {
        listOf(
            "SLA Breach" to visibleLeaves.count { daysSince(it.createdAt) > 3L },
            "Long Leave Cases" to visibleLeaves.count { it.totalDays >= 7 },
            "Urgent Escalations" to visibleLeaves.count { it.totalDays >= 10 },
            "Policy Exceptions" to visibleLeaves.count { it.reason.length < 10 },
        )
    }

    val activePolicyInsights = remember(policyInsights) { policyInsights.filter { it.second > 0 } }
    val notificationItems = remember(state.adminLeaves, state.recentDecisions) {
        val escalationItems = state.adminLeaves.take(8).map {
            DashboardNotification(
                id = it.id,
                title = "${it.user?.fullName ?: "Faculty"} • ${it.user?.department ?: "Department"}",
                subtitle = "${it.leaveType?.name ?: "Leave"} • ${DateUtils.formatIsoDate(it.fromDate)} to ${DateUtils.formatIsoDate(it.toDate)}",
                status = it.deanStatus ?: it.status,
                timestamp = "Awaiting final decision",
            )
        }
        val decisionItems = state.recentDecisions.take(6).map {
            DashboardNotification(
                id = "${it.leaveId}-${it.actedAtMillis}",
                title = "${it.facultyName} • ${it.department}",
                subtitle = "${it.leaveType} • ${DateUtils.formatIsoDate(it.fromDate)} to ${DateUtils.formatIsoDate(it.toDate)}",
                status = it.status,
                timestamp = "Final decision recorded",
            )
        }
        (escalationItems + decisionItems).take(12)
    }

    val pullRefreshState = rememberPullRefreshState(
        refreshing = state.loading,
        onRefresh = onRefresh,
    )

    Scaffold(
        containerColor = DashboardColors.Background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            RoleTopBar(
                greetingName = user?.fullName ?: "Dean",
                roleLabel = "Dean",
                subtitle = user?.department ?: "Institution Office",
                photoUrl = user?.photoUrl,
                notificationCount = notificationItems.size,
                onOpenNotifications = { showNotifications = true },
                onOpenProfile = onOpenProfile,
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .pullRefresh(pullRefreshState),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(SectionSpacing),
            ) {
                item {
                    SectionHeader(
                        title = "Institution Overview",
                        subtitle = "Final approval and escalation pulse",
                    )
                }
                item { SummaryGrid(metrics = overview) }

                item {
                    SectionHeader(
                        title = "Escalated / Final Approvals",
                        subtitle = "Requests requiring final Dean decision",
                    )
                }
                item {
                    FilterChipsRow(
                        options = departments,
                        selected = selectedDepartment,
                        onSelected = { selectedDepartment = it },
                    )
                }
                if (state.loading) {
                    item { LoadingStateView(text = "Loading final approvals...") }
                } else if (visibleLeaves.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "No pending final approvals",
                            description = "There are no escalated requests waiting for decision.",
                            icon = Icons.Outlined.Approval,
                        )
                    }
                } else {
                    items(visibleLeaves, key = { it.id }) { leave ->
                        EscalationCard(
                            leave = leave,
                            recommendation = leave.hodStatus ?: "pending",
                            actionLoading = state.actionInProgressLeaveId == leave.id,
                            onApprove = { pendingAction = leave to "approved" },
                            onReject = { pendingAction = leave to "rejected" },
                            onView = { detailLeave = leave },
                        )
                    }
                }

                item {
                    SectionHeader(
                        title = "Cross-Department Monitoring",
                        subtitle = "Pending load and leave volume by department",
                    )
                }
                if (departmentLoads.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "No department activity",
                            description = "Department summaries appear when escalated requests exist.",
                            icon = Icons.Outlined.Apartment,
                        )
                    }
                } else {
                    items(departmentLoads) { load ->
                        DepartmentSummaryCard(
                            department = load.department,
                            pendingCount = load.pending,
                            activeOnLeave = load.pending,
                            upcomingCount = load.totalDays,
                        )
                    }
                }

                item {
                    SectionHeader(
                        title = "Analytics / Reports Snapshot",
                        subtitle = "Institution-level monthly insights",
                    )
                }
                item {
                    AnalyticsCard(
                        title = "Requests This Month",
                        value = monthlyRequests.toString(),
                        subtitle = "Based on current final-approval queue",
                        progress = (monthlyRequests / 20f).coerceIn(0f, 1f),
                    )
                }
                item {
                    AnalyticsCard(
                        title = "Approval Ratio",
                        value = "${(ratio * 100).toInt()}%",
                        subtitle = "Approved vs rejected decisions",
                        progress = ratio,
                    )
                }
                itemsIndexed(departmentLoads.take(4)) { index, load ->
                    ReportInsightCard(
                        title = "#${index + 1} ${load.department}",
                        value = "${load.pending} pending",
                        subtitle = "${load.totalDays} total leave-days in queue",
                        icon = Icons.AutoMirrored.Outlined.TrendingUp,
                        tint = DashboardColors.Primary,
                    )
                }

                item {
                    SectionHeader(
                        title = "Policy / Compliance Snapshot",
                        subtitle = "Potential governance exceptions",
                    )
                }
                if (activePolicyInsights.isEmpty()) {
                    item {
                        ReportInsightCard(
                            title = "No active policy risks",
                            value = "0",
                            subtitle = "All monitored indicators are within SLA.",
                            icon = Icons.Outlined.Policy,
                            tint = DashboardColors.Approved,
                        )
                    }
                } else {
                    items(activePolicyInsights) { (title, count) ->
                        ReportInsightCard(
                            title = title,
                            value = count.toString(),
                            subtitle = "Requires monitoring",
                            icon = Icons.Outlined.Policy,
                            tint = DashboardColors.Escalated,
                        )
                    }
                }

                item {
                    SectionHeader(
                        title = "Recent Decisions",
                        subtitle = "Latest final decisions by Dean",
                    )
                }
                if (state.recentDecisions.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "No decisions yet",
                            description = "Approved and rejected actions will be listed here.",
                            icon = Icons.Outlined.History,
                        )
                    }
                } else {
                    items(state.recentDecisions.take(8)) { activity ->
                        ActivityListItem(
                            title = "${activity.facultyName} • ${activity.department}",
                            subtitle = "${activity.leaveType} • ${DateUtils.formatIsoDate(activity.fromDate)} to ${DateUtils.formatIsoDate(activity.toDate)}",
                            status = activity.status,
                            timestamp = "Final decision",
                        )
                    }
                }
            }

            PullRefreshIndicator(
                refreshing = state.loading,
                state = pullRefreshState,
                modifier = Modifier.align(Alignment.TopCenter),
                contentColor = DashboardColors.Primary,
            )
        }
    }

    NotificationCenterDialog(
        visible = showNotifications,
        title = "Notifications",
        subtitle = "Escalations and recent final decisions",
        items = notificationItems,
        emptyMessage = "No final approval alerts right now.",
        onDismiss = { showNotifications = false },
        onItemClick = { item ->
            state.adminLeaves.firstOrNull { it.id == item.id }?.let { detailLeave = it }
            showNotifications = false
        },
    )

    pendingAction?.let { (leave, action) ->
        AlertDialog(
            onDismissRequest = { pendingAction = null },
            title = {
                Text(
                    text = if (action == "approved") {
                        "Approve final request?"
                    } else {
                        "Reject final request?"
                    },
                )
            },
            text = {
                Text(
                    text = if (action == "approved") {
                        "This will finalize leave as APPROVED for ${leave.user?.fullName ?: "faculty"}."
                    } else {
                        "This will finalize leave as REJECTED for ${leave.user?.fullName ?: "faculty"}."
                    },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (action == "approved") onApproveLeave(leave.id) else onRejectLeave(leave.id)
                        pendingAction = null
                    },
                ) { Text(text = "Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { pendingAction = null }) { Text(text = "Cancel") }
            },
        )
    }

    detailLeave?.let { leave ->
        AlertDialog(
            onDismissRequest = { detailLeave = null },
            title = { Text(text = leave.user?.fullName ?: "Leave Request") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Department: ${leave.user?.department ?: "-"}")
                    Text(text = "Leave Type: ${leave.leaveType?.name ?: "Leave"}")
                    Text(text = "Date Range: ${DateUtils.formatIsoDate(leave.fromDate)} to ${DateUtils.formatIsoDate(leave.toDate)}")
                    Text(text = "HOD Recommendation: ${(leave.hodStatus ?: "pending").uppercase(Locale.US)}")
                    Text(text = "Reason: ${leave.reason}")
                }
            },
            confirmButton = {
                TextButton(onClick = { detailLeave = null }) {
                    Text(text = "Close")
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RoleTopBar(
    greetingName: String,
    roleLabel: String,
    subtitle: String,
    photoUrl: String?,
    notificationCount: Int = 0,
    onOpenNotifications: (() -> Unit)? = null,
    onOpenProfile: (() -> Unit)? = null,
) {
    val displayName = remember(greetingName) { greetingNameForHeader(greetingName) }
    val userLabel = remember(displayName) { displayName.lowercase(Locale.US) }

    Surface(
        shadowElevation = 6.dp,
        color = Color.Transparent,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            DashboardColors.PrimaryVariant,
                            DashboardColors.Primary,
                        ),
                    ),
                )
                .statusBarsPadding()
                .padding(horizontal = ScreenPadding, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "Faculty MS",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = DashboardColors.OnPrimary,
                )
                Text(
                    text = userLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = DashboardColors.OnPrimary.copy(alpha = 0.88f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "$roleLabel • $subtitle",
                    style = MaterialTheme.typography.labelMedium,
                    color = DashboardColors.OnPrimary.copy(alpha = 0.84f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            val safeCount = notificationCount.coerceAtLeast(0)
            val badgeLabel = if (safeCount > 99) "99+" else safeCount.toString()
            BadgedBox(
                badge = {
                    if (safeCount > 0) {
                        Badge(containerColor = DashboardColors.OnPrimary) {
                            Text(
                                text = badgeLabel,
                                color = DashboardColors.PrimaryVariant,
                            )
                        }
                    }
                },
            ) {
                IconButton(onClick = { onOpenNotifications?.invoke() }) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = if (safeCount > 0) {
                            "Notifications ($safeCount)"
                        } else {
                            "Notifications"
                        },
                        tint = DashboardColors.OnPrimary,
                    )
                }
            }
            IconButton(onClick = {}) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Settings",
                    tint = DashboardColors.OnPrimary,
                )
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(DashboardColors.OnPrimary.copy(alpha = 0.2f))
                    .then(
                        if (onOpenProfile != null) {
                            Modifier.clickable(onClick = onOpenProfile)
                        } else {
                            Modifier
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (photoUrl.isNullOrBlank()) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = "Profile",
                        tint = DashboardColors.OnPrimary,
                    )
                } else {
                    AsyncImage(
                        model = photoUrl,
                        contentDescription = "Profile",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = DashboardColors.TextPrimary,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = DashboardColors.TextSecondary,
        )
    }
}

@Composable
private fun SummaryGrid(metrics: List<SummaryMetric>) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        metrics.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                rowItems.forEach { item ->
                    DashboardSummaryCard(
                        modifier = Modifier.weight(1f),
                        label = item.label,
                        value = item.value,
                        icon = item.icon,
                        tint = item.tint,
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun DashboardSummaryCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
) {
    ElevatedCard(
        modifier = modifier,
        colors = CardDefaults.elevatedCardColors(containerColor = DashboardColors.Surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
        shape = DashboardShape,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(CardPadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = DashboardColors.TextSecondary,
                )
                AnimatedContent(targetState = value, label = "summaryValue") { animatedValue ->
                    Text(
                        text = animatedValue,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = DashboardColors.TextPrimary,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                )
            }
        }
    }
}

@Composable
private fun RequestApprovalCard(
    leave: LeaveDto,
    showForward: Boolean,
    actionLoading: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onForward: () -> Unit,
    onViewDetails: () -> Unit,
) {
    val pressedScale by animateFloatAsState(
        targetValue = if (actionLoading) 0.99f else 1f,
        animationSpec = spring(stiffness = 600f),
        label = "approvalScale",
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(pressedScale),
        shape = DashboardShape,
        colors = CardDefaults.cardColors(containerColor = DashboardColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, DashboardColors.Divider),
    ) {
        Column(
            modifier = Modifier.padding(CardPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ProfileAvatar(leave.user?.fullName)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = leave.user?.fullName ?: "Faculty",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = DashboardColors.TextPrimary,
                    )
                    Text(
                        text = leave.user?.department ?: "Department",
                        style = MaterialTheme.typography.bodySmall,
                        color = DashboardColors.TextSecondary,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${leave.leaveType?.name ?: "Leave"} • ${DateUtils.formatIsoDate(leave.fromDate)} to ${DateUtils.formatIsoDate(leave.toDate)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = DashboardColors.TextSecondary,
                    )
                }
                StatusChip(status = leave.status)
            }

            Text(
                text = leave.reason,
                style = MaterialTheme.typography.bodyMedium,
                color = DashboardColors.TextPrimary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onViewDetails) { Text(text = "View Details") }
                if (showForward) {
                    OutlinedButton(
                        onClick = onForward,
                        enabled = !actionLoading,
                        border = BorderStroke(1.dp, DashboardColors.Primary.copy(alpha = 0.5f)),
                    ) { Text(text = "Forward to Dean") }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = onReject,
                    enabled = !actionLoading,
                    border = BorderStroke(1.dp, DashboardColors.Rejected.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = DashboardColors.Rejected,
                    ),
                ) {
                    Text(text = "Reject")
                }
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = onApprove,
                    enabled = !actionLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DashboardColors.Primary,
                        contentColor = DashboardColors.OnPrimary,
                    ),
                ) {
                    if (actionLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = DashboardColors.OnPrimary,
                        )
                    } else {
                        Text(text = "Approve")
                    }
                }
            }
        }
    }
}

@Composable
private fun EscalationCard(
    leave: LeaveDto,
    recommendation: String,
    actionLoading: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onView: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = DashboardShape,
        colors = CardDefaults.cardColors(containerColor = DashboardColors.Surface),
        border = BorderStroke(1.dp, DashboardColors.Divider),
    ) {
        Column(
            modifier = Modifier.padding(CardPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = leave.user?.fullName ?: "Faculty",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                    Text(
                        text = leave.user?.department ?: "Department",
                        style = MaterialTheme.typography.bodySmall,
                        color = DashboardColors.TextSecondary,
                    )
                }
                StatusChip(status = leave.deanStatus ?: leave.status)
            }

            Text(
                text = "${leave.leaveType?.name ?: "Leave"} • ${DateUtils.formatIsoDate(leave.fromDate)} to ${DateUtils.formatIsoDate(leave.toDate)}",
                style = MaterialTheme.typography.bodySmall,
                color = DashboardColors.TextSecondary,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "HOD Recommendation:",
                    style = MaterialTheme.typography.labelSmall,
                    color = DashboardColors.TextSecondary,
                )
                StatusChip(status = recommendation)
            }

            Text(
                text = leave.reason,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onView) { Text(text = "View Full Request") }
                OutlinedButton(
                    onClick = onReject,
                    enabled = !actionLoading,
                    border = BorderStroke(1.dp, DashboardColors.Rejected.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = DashboardColors.Rejected,
                    ),
                ) { Text(text = "Reject") }
                Button(
                    onClick = onApprove,
                    enabled = !actionLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DashboardColors.Primary,
                        contentColor = DashboardColors.OnPrimary,
                    ),
                ) {
                    if (actionLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = DashboardColors.OnPrimary,
                        )
                    } else {
                        Text(text = "Approve")
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusChip(status: String) {
    val normalized = status.lowercase(Locale.US)
    val (label, tint) = when (normalized) {
        "approved" -> "Approved" to DashboardColors.Approved
        "rejected" -> "Rejected" to DashboardColors.Rejected
        "escalated" -> "Escalated" to DashboardColors.Escalated
        else -> "Pending" to DashboardColors.Pending
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(tint.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = tint,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun AnalyticsCard(
    title: String,
    value: String,
    subtitle: String,
    progress: Float,
) {
    ElevatedCard(
        shape = DashboardShape,
        colors = CardDefaults.elevatedCardColors(containerColor = DashboardColors.Surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(CardPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = DashboardColors.TextPrimary,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = DashboardColors.TextSecondary,
                    )
                }
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = DashboardColors.Primary,
                )
            }
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
                color = DashboardColors.Primary,
                trackColor = DashboardColors.SurfaceMuted,
            )
        }
    }
}

@Composable
private fun ActivityListItem(
    title: String,
    subtitle: String,
    status: String,
    timestamp: String,
    onClick: (() -> Unit)? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed = interaction.collectIsPressedAsStateCompat()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = spring(stiffness = 450f),
        label = "activityScale",
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                },
            ),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DashboardColors.Surface),
        border = BorderStroke(1.dp, DashboardColors.Divider),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(DashboardColors.SurfaceMuted),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Work,
                    contentDescription = null,
                    tint = DashboardColors.Primary,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = DashboardColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = DashboardColors.TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = timestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = DashboardColors.TextSecondary,
                )
            }
            StatusChip(status = status)
        }
    }
}

@Composable
private fun EmptyStateView(
    title: String,
    description: String,
    icon: ImageVector,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = DashboardShape,
        colors = CardDefaults.cardColors(containerColor = DashboardColors.Surface),
        border = BorderStroke(1.dp, DashboardColors.Divider),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(DashboardColors.SurfaceMuted),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = DashboardColors.Primary,
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = DashboardColors.TextPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = DashboardColors.TextSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun LoadingStateView(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = DashboardShape,
        colors = CardDefaults.cardColors(containerColor = DashboardColors.Surface),
        border = BorderStroke(1.dp, DashboardColors.Divider),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CircularProgressIndicator(color = DashboardColors.Primary, strokeWidth = 2.dp)
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = DashboardColors.TextSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun NotificationCenterDialog(
    visible: Boolean,
    title: String,
    subtitle: String,
    items: List<DashboardNotification>,
    emptyMessage: String,
    onDismiss: () -> Unit,
    onItemClick: ((DashboardNotification) -> Unit)? = null,
) {
    if (!visible) return

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = DashboardColors.TextPrimary,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = DashboardColors.TextSecondary,
                )
            }
        },
        text = {
            if (items.isEmpty()) {
                Text(
                    text = emptyMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = DashboardColors.TextSecondary,
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items.forEach { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (onItemClick != null) {
                                        Modifier.clickable { onItemClick(item) }
                                    } else {
                                        Modifier
                                    },
                                ),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = DashboardColors.SurfaceSubtle),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(DashboardColors.SurfaceMuted),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Notifications,
                                        contentDescription = null,
                                        tint = DashboardColors.Primary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = DashboardColors.TextPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = item.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DashboardColors.TextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = item.timestamp,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DashboardColors.TextSecondary,
                                    )
                                }
                                StatusChip(status = item.status)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(text = "Close") }
        },
    )
}

@Composable
private fun PrimaryActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = DashboardShape,
        colors = CardDefaults.cardColors(containerColor = DashboardColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(CardPadding),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DashboardColors.Primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = DashboardColors.Primary,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = DashboardColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = DashboardColors.TextSecondary,
                )
            }
            Icon(
                imageVector = Icons.Outlined.CalendarMonth,
                contentDescription = null,
                tint = DashboardColors.TextSecondary,
            )
        }
    }
}

@Composable
private fun DepartmentSummaryCard(
    department: String,
    pendingCount: Int,
    activeOnLeave: Int,
    upcomingCount: Int,
) {
    ElevatedCard(
        shape = DashboardShape,
        colors = CardDefaults.elevatedCardColors(containerColor = DashboardColors.Surface),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(CardPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = department,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = DashboardColors.TextPrimary,
                )
                AssistChip(
                    onClick = {},
                    label = { Text(text = "Pending $pendingCount") },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = DashboardColors.SurfaceMuted,
                        labelColor = DashboardColors.TextPrimary,
                        leadingIconContentColor = DashboardColors.Primary,
                    ),
                    border = AssistChipDefaults.assistChipBorder(
                        enabled = true,
                        borderColor = DashboardColors.Divider,
                    ),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ReportInsightCard(
                    modifier = Modifier.weight(1f),
                    title = "On Leave",
                    value = activeOnLeave.toString(),
                    subtitle = "today",
                    icon = Icons.AutoMirrored.Outlined.EventNote,
                    tint = DashboardColors.Pending,
                    containerColor = DashboardColors.Pending.copy(alpha = 0.14f),
                )
                ReportInsightCard(
                    modifier = Modifier.weight(1f),
                    title = "Upcoming",
                    value = upcomingCount.toString(),
                    subtitle = "this week",
                    icon = Icons.Outlined.CalendarMonth,
                    tint = DashboardColors.Primary,
                    containerColor = DashboardColors.SurfaceMuted,
                )
            }
        }
    }
}

@Composable
private fun ReportInsightCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    containerColor: Color = DashboardColors.SurfaceSubtle,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, DashboardColors.Divider.copy(alpha = 0.9f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = tint, modifier = Modifier.size(16.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = DashboardColors.TextSecondary,
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = DashboardColors.TextPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = DashboardColors.TextSecondary,
            )
        }
    }
}

@Composable
private fun FilterChipsRow(
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit,
) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            FilterChip(
                selected = selected == option,
                onClick = { onSelected(option) },
                label = { Text(text = option) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = DashboardColors.SurfaceMuted,
                    selectedLabelColor = DashboardColors.Primary,
                    containerColor = DashboardColors.Surface,
                    labelColor = DashboardColors.TextSecondary,
                    iconColor = DashboardColors.Primary,
                ),
            )
        }
    }
}

@Composable
private fun ProfileAvatar(name: String?) {
    val initials = remember(name) {
        name.orEmpty()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.take(1).uppercase(Locale.US) }
            .ifBlank { "F" }
    }

    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        DashboardColors.Primary.copy(alpha = 0.2f),
                        DashboardColors.Primary.copy(alpha = 0.1f),
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            color = DashboardColors.Primary,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )
    }
}

private fun resolveRole(isAdmin: Boolean, email: String?): AdminRole {
    if (!isAdmin) return AdminRole.FACULTY
    val normalized = email.orEmpty().lowercase(Locale.US)
    return if (normalized.contains("dean")) AdminRole.DEAN else AdminRole.HOD
}

private fun greetingNameForHeader(fullName: String?): String {
    val cleaned = fullName.orEmpty().trim()
    if (cleaned.isBlank()) return "User"
    val parts = cleaned.split(" ").filter { it.isNotBlank() }
    if (parts.isEmpty()) return "User"
    if (parts[0].length <= 3 && parts[0].endsWith(".") && parts.size > 1) {
        return "${parts[0]} ${parts[1]}"
    }
    return parts.first()
}

private fun daytimeGreeting(): String {
    val hour = OffsetDateTime.now().hour
    return when (hour) {
        in 5..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        in 17..21 -> "Good Evening"
        else -> "Good Day"
    }
}

private fun parseLocalDate(value: String?): LocalDate? {
    if (value.isNullOrBlank()) return null
    return try {
        if (value.contains("T")) {
            OffsetDateTime.parse(value).toLocalDate()
        } else {
            LocalDate.parse(value.take(10))
        }
    } catch (_: Exception) {
        null
    }
}

private fun isToday(value: String?): Boolean {
    val date = parseLocalDate(value) ?: return false
    return date == LocalDate.now()
}

private fun isWithinDays(value: String?, dayLimit: Long): Boolean {
    val date = parseLocalDate(value) ?: return false
    val today = LocalDate.now()
    val days = ChronoUnit.DAYS.between(today, date)
    return days in 0..dayLimit
}

private fun dateRangeContainsToday(from: String?, to: String?): Boolean {
    val fromDate = parseLocalDate(from) ?: return false
    val toDate = parseLocalDate(to) ?: return false
    val today = LocalDate.now()
    return !today.isBefore(fromDate) && !today.isAfter(toDate)
}

private fun isCurrentMonth(value: String?): Boolean {
    val date = parseLocalDate(value) ?: return false
    val today = LocalDate.now()
    return date.monthValue == today.monthValue && date.year == today.year
}

private fun daysSince(value: String?): Long {
    val date = parseLocalDate(value) ?: return 0L
    return ChronoUnit.DAYS.between(date, LocalDate.now(ZoneOffset.UTC)).coerceAtLeast(0L)
}

@Composable
private fun MutableInteractionSource.collectIsPressedAsStateCompat(): Boolean {
    val pressed by collectIsPressedAsState()
    return pressed
}
