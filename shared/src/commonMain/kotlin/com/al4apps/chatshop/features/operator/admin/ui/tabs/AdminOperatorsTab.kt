package com.al4apps.chatshop.features.operator.admin.ui.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_admin_last_seen
import chatshop.shared.generated.resources.operator_admin_last_seen_never
import chatshop.shared.generated.resources.operator_admin_you
import chatshop.shared.generated.resources.operator_client_blocked
import com.al4apps.chatshop.core.design.icons.AppIcons
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.design.widgets.AppAvatar
import com.al4apps.chatshop.features.operator.admin.model.OperatorRowUi
import org.jetbrains.compose.resources.stringResource

/** Список операторов с нагрузкой и меню действий строки. */
@Composable
fun AdminOperatorsTab(
    operators: List<OperatorRowUi>,
    onMenuClick: (String, String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(items = operators, key = { it.id }) { operator ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppTheme.colors.background, RoundedCornerShape(16.dp))
                    .border(1.dp, AppTheme.colors.divider, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AppAvatar(label = operator.label, size = 40)
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = operator.label,
                            style = AppTheme.typography.button.copy(fontSize = 15.sp, lineHeight = 20.sp),
                            color = AppTheme.colors.textPrimary,
                        )
                        if (operator.isSelf) {
                            Text(
                                text = stringResource(Res.string.operator_admin_you),
                                style = AppTheme.typography.caption.copy(fontSize = 10.sp),
                                color = AppTheme.colors.accent,
                                modifier = Modifier
                                    .background(AppTheme.colors.accentSoft, RoundedCornerShape(percent = 50))
                                    .padding(horizontal = 6.dp, vertical = 1.dp),
                            )
                        }
                        if (operator.isBlocked) {
                            Text(
                                text = stringResource(Res.string.operator_client_blocked),
                                style = AppTheme.typography.caption.copy(fontSize = 10.sp),
                                color = AppTheme.colors.error,
                            )
                        }
                    }
                    Text(
                        text = operator.lastSeenAt?.let {
                            stringResource(Res.string.operator_admin_last_seen, it)
                        } ?: stringResource(Res.string.operator_admin_last_seen_never),
                        style = AppTheme.typography.caption,
                        color = AppTheme.colors.textSecondary,
                    )
                }
                LoadChip(count = operator.assignedCount)
                IconButton(onClick = { onMenuClick(operator.id, operator.label) }) {
                    Icon(
                        imageVector = AppIcons.MoreVert,
                        contentDescription = null,
                        tint = AppTheme.colors.textSecondary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

/** Счётчик нагрузки с цветом по количеству диалогов. */
@Composable
fun LoadChip(count: Long) {
    val (container, content) = when {
        count >= 6 -> AppTheme.colors.dangerSoft to AppTheme.colors.error
        count >= 4 -> AppTheme.colors.warningSoft to AppTheme.colors.warning
        count >= 1 -> AppTheme.colors.infoSoft to AppTheme.colors.info
        else -> AppTheme.colors.surface to AppTheme.colors.textSecondary
    }
    Row(
        modifier = Modifier
            .background(container, RoundedCornerShape(percent = 50))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = AppIcons.Forum,
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(12.dp),
        )
        Text(
            text = count.toString(),
            style = AppTheme.typography.caption.copy(fontSize = 11.sp),
            color = content,
        )
    }
}
