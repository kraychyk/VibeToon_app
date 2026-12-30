package com.vibetoon.ui.shell

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vibetoon.BuildConfig
import com.vibetoon.ui.i18n.L
import com.vibetoon.ui.i18n.Text

internal object AppCredits {
    const val MODIFIED_NOTICE = "Неофициальная изменённая версия"
    const val AUTHORS_NOTICE = "На основе VibeToon авторов hochykvasik и wsplrt."
    const val CONTRIBUTIONS_NOTICE = "Доработки интерфейса и сохранения подготовил kraychyk."
    const val ANDROID_PROJECT_URL = "https://github.com/hochykvasik/VibeToon_app"
    const val WINDOWS_PROJECT_URL = "https://github.com/wsplrt/VibeToonPcPort"
}

@Composable
internal fun AboutAppDialog(onDismiss: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val linkError = L("Не удалось открыть ссылку")
    fun openProject(url: String) {
        try {
            uriHandler.openUri(url)
        } catch (_: IllegalArgumentException) {
            Toast.makeText(context, linkError, Toast.LENGTH_SHORT).show()
        }
    }

    AdaptiveDialog(
        onDismissRequest = onDismiss,
        title = "О приложении",
        maxWidth = 560.dp,
        scrollable = true,
        buttons = { Button(onClick = onDismiss) { Text("Готово") } }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("VibeToon", style = MaterialTheme.typography.headlineSmall)
            Text("Версия ${BuildConfig.VERSION_NAME}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Сборка ${BuildConfig.BUILD_ID}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(AppCredits.MODIFIED_NOTICE, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
        Text(AppCredits.AUTHORS_NOTICE)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Исходные проекты", style = MaterialTheme.typography.titleSmall)
            ProjectLink("VibeToon для Android", AppCredits.ANDROID_PROJECT_URL, ::openProject)
            ProjectLink("VibeToon для Windows", AppCredits.WINDOWS_PROJECT_URL, ::openProject)
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Доработки этой версии", style = MaterialTheme.typography.titleSmall)
            Text(AppCredits.CONTRIBUTIONS_NOTICE)
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Лицензия и уведомления", style = MaterialTheme.typography.titleSmall)
            Text("VibeToon Joint License 1.0")
            Text("Исходная лицензия и уведомления о сторонних компонентах сохранены в репозитории.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ProjectLink(title: String, url: String, onOpen: (String) -> Unit) {
    OutlinedButton(onClick = { onOpen(url) }, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = Alignment.Start) {
            Text(title, fontWeight = FontWeight.Medium)
            Text(url, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
