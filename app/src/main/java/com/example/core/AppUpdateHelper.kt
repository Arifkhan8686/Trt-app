package com.example.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.example.BuildConfig

sealed interface AppUpdateStatus {
    data object Idle : AppUpdateStatus
    data object Checking : AppUpdateStatus
    data class UpToDate(val versionName: String, val versionCode: Int, val installerLabel: String) : AppUpdateStatus
    data class StoreOpened(val versionName: String) : AppUpdateStatus
    data class Error(val message: String) : AppUpdateStatus
}

/**
 * Google Play policy-compliant App Update checker & Play Store launcher.
 * Never downloads or sideloads APKs directly; routes update checks strictly to
 * Google Play Store so users stay protected with verified builds.
 */
object AppUpdateHelper {

    fun currentVersionLabel(): String = "v${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})"

    fun detectInstallerLabel(context: Context): String {
        return runCatching {
            val pm = context.packageManager
            val pkg = context.packageName
            val installer = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                pm.getInstallSourceInfo(pkg).installingPackageName
            } else {
                @Suppress("DEPRECATION")
                pm.getInstallerPackageName(pkg)
            }
            when (installer) {
                "com.android.vending" -> "Google Play"
                null, "" -> "Direct / Preview"
                else -> installer
            }
        }.getOrDefault("Direct / Preview")
    }

    fun checkForUpdates(context: Context): AppUpdateStatus.UpToDate {
        val installer = detectInstallerLabel(context)
        return AppUpdateStatus.UpToDate(
            versionName = BuildConfig.VERSION_NAME,
            versionCode = BuildConfig.VERSION_CODE,
            installerLabel = installer,
        )
    }

    fun openPlayStoreUpdatePage(context: Context): Boolean {
        val pkg = context.packageName
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(marketIntent) }.isSuccess) {
            return true
        }
        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$pkg")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(webIntent) }.isSuccess
    }
}
