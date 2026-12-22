package com.example.ui.util

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import com.example.model.AppLanguage
import java.util.Locale

private const val PREFS_NAME = "jhalak_prefs"
private const val KEY_LANGUAGE = "app_language"

val LocalAppLanguage = compositionLocalOf { AppLanguage.HINDI }

fun loadSavedLanguage(context: Context): AppLanguage {
  val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
  val code = prefs.getString(KEY_LANGUAGE, AppLanguage.HINDI.code)
  return AppLanguage.fromCode(code)
}

fun saveLanguage(context: Context, language: AppLanguage) {
  context
    .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    .edit()
    .putString(KEY_LANGUAGE, language.code)
    .apply()
}

fun createLocalizedContext(baseContext: Context, language: AppLanguage): Context {
  val locale = Locale.forLanguageTag(language.code)
  val config = Configuration(baseContext.resources.configuration).apply {
    setLocale(locale)
  }
  return baseContext.createConfigurationContext(config)
}

@Composable
fun ProvideAppLanguage(
  language: AppLanguage,
  content: @Composable () -> Unit,
) {
  // Keep LocalContext as the real Activity context so rememberLauncherForActivityResult,
  // BackHandler, and system services continue resolving Activity owners properly.
  val baseContext = LocalContext.current
  val localizedContext = remember(baseContext, language) {
    createLocalizedContext(baseContext, language)
  }
  val localizedConfig = remember(localizedContext) {
    localizedContext.resources.configuration
  }
  CompositionLocalProvider(
    LocalAppLanguage provides language,
    LocalConfiguration provides localizedConfig,
    LocalResources provides localizedContext.resources,
  ) {
    content()
  }
}
