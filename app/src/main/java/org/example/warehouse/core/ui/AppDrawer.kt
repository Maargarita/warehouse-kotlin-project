package org.example.warehouse.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import org.example.warehouse.core.theme.Blue50
import org.example.warehouse.core.theme.Blue600
import org.example.warehouse.core.theme.Blue700
import org.example.warehouse.core.theme.Gray200
import org.example.warehouse.core.theme.Gray400
import org.example.warehouse.core.theme.Gray600
import org.example.warehouse.core.theme.Red600
import org.example.warehouse.core.theme.White
import org.example.warehouse.data.session.UserSession

@Composable
fun AppDrawer(
    user: UserSession?,
    current: String,
    isOnline: Boolean,
    pendingCount: Int,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(280.dp)
            .background(White),
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BarBlue)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                Icons.Filled.Inventory2,
                contentDescription = null,
                tint = White,
                modifier = Modifier.size(22.dp),
            )
            Text("Склад", style = MaterialTheme.typography.titleMedium, color = White)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .background(Blue50, RoundedCornerShape(8.dp))
                .border(1.dp, Gray200, RoundedCornerShape(8.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(user?.fullName ?: "—", style = MaterialTheme.typography.bodyMedium)
            Text(
                "${user?.roleLabel ?: "—"}" + if (isOnline) "" else " · Автономный режим",
                style = MaterialTheme.typography.labelSmall,
                color = if (isOnline) Gray600 else org.example.warehouse.core.theme.Yellow700,
            )
            if (pendingCount > 0) {
                Text(
                    "Не отправлено операций: $pendingCount",
                    style = MaterialTheme.typography.labelSmall,
                    color = org.example.warehouse.core.theme.Yellow700,
                )
            }
        }

        DrawerItem("Товары", Icons.Filled.Inventory2, current == "products") {
            onNavigate("products")
        }
        DrawerItem("Складские операции", Icons.Filled.SwapHoriz, current == "movements") {
            onNavigate("movements")
        }

        Spacer(Modifier.weight(1f))
        HorizontalDivider(color = Gray200)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onLogout() }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(Icons.Filled.Logout, contentDescription = null, tint = Red600, modifier = Modifier.size(18.dp))
            Text("Выйти", style = MaterialTheme.typography.bodyMedium, color = Red600)
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun DrawerItem(title: String, icon: ImageVector, active: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .background(if (active) Blue50 else androidx.compose.ui.graphics.Color.Transparent)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (active) Blue700 else Gray400,
            modifier = Modifier.size(18.dp),
        )
        Text(
            title,
            style = MaterialTheme.typography.bodyMedium,
            color = if (active) Blue700 else Gray600,
        )
    }
}
