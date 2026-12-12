package com.babycatbe.purrmode.shortcuts

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import com.babycatbe.purrmode.R

/** Named shortcuts created at runtime, to learn whether Samsung lists them. */
object DynamicShortcuts {
    fun publish(context: Context) {
        val manager = context.getSystemService(ShortcutManager::class.java)
        manager.dynamicShortcuts = listOf(
            build(context, "dynamic-play-test", "Tocar: Chuva (dinâmico)", ShortcutActivity.ACTION_PLAY),
            build(context, "dynamic-stop-test", "Parar: Chuva (dinâmico)", ShortcutActivity.ACTION_STOP),
        )
    }

    private fun build(context: Context, id: String, label: String, action: String) =
        ShortcutInfo.Builder(context, id)
            .setShortLabel(label)
            .setIcon(Icon.createWithResource(context, R.drawable.ic_launcher))
            .setIntent(
                Intent(context, ShortcutActivity::class.java)
                    .setAction(action)
                    .putExtra(ShortcutActivity.EXTRA_SOURCE, "dinâmico"),
            )
            .build()
}
