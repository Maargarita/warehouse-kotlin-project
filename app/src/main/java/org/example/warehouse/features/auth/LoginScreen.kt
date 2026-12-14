package org.example.warehouse.features.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.example.warehouse.core.theme.Gray200
import org.example.warehouse.core.theme.Yellow100
import org.example.warehouse.core.theme.Yellow700
import org.example.warehouse.core.theme.White
import org.example.warehouse.core.ui.AppButton
import org.example.warehouse.core.ui.AppTextField
import org.example.warehouse.core.ui.FormError

@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit,
    viewModel: LoginViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.loggedInUser) {
        if (state.loggedInUser != null) onLoggedIn()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(White, RoundedCornerShape(8.dp))
                .border(1.dp, Gray200, RoundedCornerShape(8.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "Вход в систему",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            AppTextField(
                label = "Логин",
                value = state.username,
                onValueChange = viewModel::onUsernameChange,
                error = state.usernameError,
                enabled = !state.loading,
            )

            AppTextField(
                label = "Пароль",
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                error = state.passwordError,
                isPassword = true,
                enabled = !state.loading,
            )

            if (state.formError != null) {
                FormError(state.formError!!)
            }

            AppButton(
                text = "Войти",
                onClick = viewModel::submit,
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.loading,
            )

            if (state.loading) {
                Text(
                    "Вход…",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
        }

        if (state.loggedInUser != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Автономный режим: вход по сохранённым данным",
                style = MaterialTheme.typography.labelSmall,
                color = Yellow700,
            )
        }
    }
}
