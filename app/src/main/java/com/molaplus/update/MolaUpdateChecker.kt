package com.molaplus.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object MolaUpdateChecker {
    private const val RELEASE_PAGE_URL = "https://github.com/saitborekci24051988/mola-plus-redesign/releases/tag/latest"
    private const val DIRECT_APK_URL = "https://github.com/saitborekci24051988/mola-plus-redesign/releases/download/latest/app-debug.apk"

    fun currentVersionName(context: Context): String {
        return runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.6"
        }.getOrDefault("1.6")
    }

    fun downloadLatestApk(context: Context) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(DIRECT_APK_URL)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            openReleasePage(context)
        }
    }

    fun openReleasePage(context: Context) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(RELEASE_PAGE_URL)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "Güncelleme sayfası açılamadı", Toast.LENGTH_SHORT).show()
        }
    }
}
