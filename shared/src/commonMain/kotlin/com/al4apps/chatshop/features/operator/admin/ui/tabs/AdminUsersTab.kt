package com.al4apps.chatshop.features.operator.admin.ui.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import chatshop.shared.generated.resources.Res
import chatshop.shared.generated.resources.operator_admin_search_hint
import com.al4apps.chatshop.core.design.icons.AppIcons
import com.al4apps.chatshop.core.design.theme.AppTheme
import com.al4apps.chatshop.core.design.widgets.AppAvatar
import com.al4apps.chatshop.core.design.widgets.AppSearchField
import com.al4apps.chatshop.features.operator.admin.model.UserRowUi
import org.jetbrains.compose.resources.stringResource

/** Поиск и список пользователей. */
@Composable
fun AdminUsersTab(
    query: String,
    users: List<UserRowUi>,
    onQueryChange: (String) -> Unit,
    onUserClick: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AppSearchField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = stringResource(Res.string.operator_admin_search_hint),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(items = users, key = { it.id }) { user ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppTheme.colors.background, RoundedCornerShape(16.dp))
                        .border(1.dp, AppTheme.colors.divider, RoundedCornerShape(16.dp))
                        .clickable { onUserClick(user.id) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AppAvatar(label = user.label, size = 40)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user.label,
                            style = AppTheme.typography.button.copy(fontSize = 15.sp, lineHeight = 20.sp),
                            color = AppTheme.colors.textPrimary,
                        )
                        Text(
                            text = user.role,
                            style = AppTheme.typography.caption,
                            color = AppTheme.colors.textSecondary,
                        )
                    }
                    if (user.isBlocked) {
                        Text(
                            text = "Блок",
                            style = AppTheme.typography.caption.copy(fontSize = 10.sp),
                            color = AppTheme.colors.error,
                            modifier = Modifier
                                .background(AppTheme.colors.dangerSoft, RoundedCornerShape(percent = 50))
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                    Icon(
                        imageVector = AppIcons.ChevronRight,
                        contentDescription = null,
                        tint = AppTheme.colors.divider,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
