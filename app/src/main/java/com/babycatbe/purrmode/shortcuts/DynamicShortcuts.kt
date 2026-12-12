package com.babycatbe.purrmode.shortcuts

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import com.babycatbe.purrmode.R
import com.babycatbe.purrmode.data.AudioAction

/**
 * One pair of shortcuts per action (play and stop), created at runtime so the labels follow the
 * owner's own names. The ids derive from the action UUID, so they survive edits and updates.
 */
object DynamicShortcuts {

    fun publish(context: Context, actions: List<AudioAction>) {
        val manager = context.getSystemService(ShortcutManager::class.java) ?: return
        val limit = manager.maxShortcutCountPerActivity.coerceAtLeast(1)
        val shortcuts = ArrayList<ShortcutInfo>()
        for (action in actions) {
            if (shortcuts.size + 2 > limit) break
            shortcuts += build(
                context,
                id = action.playShortcutId,
                label = context.getString(R.string.shortcut_play_of, action.name),
                action = ShortcutActivity.ACTION_PLAY,
                actionId = action.id,
            )
            shortcuts += build(
                context,
                id = action.stopShortcutId,
                label = context.getString(R.string.shortcut_stop_of, action.name),
                action = ShortcutActivity.ACTION_STOP,
                actionId = action.id,
            )
        }
        runCatching { manager.dynamicShortcuts = shortcuts }
    }

    private fun build(
        context: Context,
        id: String,
        label: String,
        action: String,
        actionId: String?,
    ): ShortcutInfo {
        val intent = Intent(context, ShortcutActivity::class.java)
            .setAction(action)
            .putExtra(ShortcutActivity.EXTRA_SOURCE, "dinâmico")
        if (actionId != null) intent.putExtra(ShortcutActivity.EXTRA_ACTION_ID, actionId)
        return ShortcutInfo.Builder(context, id)
            .setShortLabel(label.take(48))
            .setLongLabel(label)
            .setIcon(Icon.createWithResource(context, R.drawable.ic_launcher))
            .setIntent(intent)
            .build()
    }
}
