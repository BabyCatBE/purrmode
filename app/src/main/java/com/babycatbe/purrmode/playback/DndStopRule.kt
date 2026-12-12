package com.babycatbe.purrmode.playback

/**
 * Decides when "Do Not Disturb turned off" means the mode that started playback has ended.
 * Only a transition from on to off counts: playback may start before the mode enables DND.
 */
class DndStopRule {
    private var seenOn = false

    fun shouldStop(dndOn: Boolean): Boolean {
        if (dndOn) {
            seenOn = true
            return false
        }
        return seenOn
    }
}
