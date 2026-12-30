package com.vibetoon

import com.vibetoon.ui.shell.AppCredits
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.net.URI

class AboutAppDialogTest {
    private fun source(name: String) = File("src/main/java/com/vibetoon/ui/shell/$name").readText()

    @Test fun attributionNamesBothAuthorsAndMarksTheModifiedVersion() {
        assertTrue(AppCredits.AUTHORS_NOTICE.contains("hochykvasik"))
        assertTrue(AppCredits.AUTHORS_NOTICE.contains("wsplrt"))
        assertEquals("Неофициальная изменённая версия", AppCredits.MODIFIED_NOTICE)
        assertTrue(AppCredits.CONTRIBUTIONS_NOTICE.contains("kraychyk"))
        val about = source("AboutAppDialog.kt")
        for (notice in listOf("MODIFIED_NOTICE", "AUTHORS_NOTICE", "CONTRIBUTIONS_NOTICE"))
            assertTrue(notice, about.contains("Text(AppCredits.$notice"))
    }

    @Test fun projectLinksUseTheTwoOriginalRepositories() {
        val urls = listOf(AppCredits.ANDROID_PROJECT_URL, AppCredits.WINDOWS_PROJECT_URL)
        assertEquals(listOf("/hochykvasik/VibeToon_app", "/wsplrt/VibeToonPcPort"), urls.map { URI(it).path })
        for (url in urls) {
            assertEquals("https", URI(url).scheme)
            assertEquals("github.com", URI(url).host)
        }
        val about = source("AboutAppDialog.kt")
        assertTrue(about.contains("AppCredits.ANDROID_PROJECT_URL, ::openProject"))
        assertTrue(about.contains("AppCredits.WINDOWS_PROJECT_URL, ::openProject"))
        assertTrue(about.contains("uriHandler.openUri(url)"))
    }

    @Test fun aboutIsReachableFromSettingsWithoutAnOpenProjectAndScrolls() {
        val settings = source("SettingsDialog.kt")
        assertTrue(settings.contains("if (showAbout) AboutAppDialog"))
        assertTrue(settings.contains("TextButton(onClick = { showAbout = true })"))
        assertTrue(settings.contains("Text(\"О приложении\")"))
        assertTrue(settings.contains("var showAbout by rememberSaveable"))
        val about = source("AboutAppDialog.kt")
        assertTrue(about.contains("AdaptiveDialog("))
        assertTrue(about.contains("scrollable = true"))
        assertTrue(about.contains("MaterialTheme.colorScheme.primary"))
        assertTrue(about.contains("OutlinedButton(onClick = { onOpen(url) }"))
    }

    @Test fun allNoticesHaveTheFourSupportedTranslations() {
        val messages = listOf("О приложении", "Версия {}", AppCredits.MODIFIED_NOTICE, AppCredits.AUTHORS_NOTICE,
            AppCredits.CONTRIBUTIONS_NOTICE, "Исходные проекты", "VibeToon для Android", "VibeToon для Windows",
            "Доработки этой версии", "Лицензия и уведомления", "Не удалось открыть ссылку",
            "Исходная лицензия и уведомления о сторонних компонентах сохранены в репозитории.")
        fun strings(folder: String) = Regex("<string name=\"([a-z0-9_]+)\"[^>]*>(.*?)</string>")
            .findAll(File("src/main/res/$folder/strings.xml").readText()).associate { it.groupValues[1] to it.groupValues[2] }
        val ru = strings("values")
        for (message in messages) {
            val key = ru.entries.single { it.value == message }.key
            for (folder in listOf("values-en", "values-zh-rCN", "values-ja")) {
                val translated = strings(folder).getValue(key)
                assertNotEquals(folder, message, translated)
                assertEquals(message.count { it == '{' }, translated.count { it == '{' })
                assertFalse(folder, Regex("[А-Яа-яЁё]").containsMatchIn(translated))
            }
        }
    }

    @Test fun anUnavailableBrowserShowsFeedback() {
        val about = source("AboutAppDialog.kt")
        assertTrue(about.contains("catch (_: IllegalArgumentException)"))
        assertTrue(about.contains("Toast.makeText(context, linkError, Toast.LENGTH_SHORT).show()"))
    }
}
