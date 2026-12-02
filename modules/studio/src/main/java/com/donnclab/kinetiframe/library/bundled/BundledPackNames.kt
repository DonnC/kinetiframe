// SPDX-License-Identifier: Apache-2.0
package com.donnclab.kinetiframe.library.bundled

/**
 * Readable names for the drawings in the bundled packs, whose saved names are IDs such as
 * "ls-mouth-smile" (T-006). Mapped when shown rather than rewritten in the packs, so installed
 * packs keep their IDs and versions. Names people give their own pack items pass through unchanged.
 */
object BundledPackNames {
    private val names = mapOf(
        "ls-eyes-neutral" to "Neutral",
        "ls-eyes-skeptical" to "Skeptical",
        "ls-eyes-laugh" to "Laughing",
        "ls-eyes-surprised" to "Surprised",
        "ls-eyes-side-eye" to "Side-eye",
        "ls-eyes-blink" to "Blink",
        "ls-eyes-wide" to "Wide",
        "ls-eyes-tired" to "Tired",
        "ls-mouth-smile" to "Smile",
        "ls-mouth-small" to "Small",
        "ls-mouth-open" to "Open",
        "ls-mouth-o" to "O shape",
        "ls-mouth-laugh" to "Laugh",
        "ls-mouth-frown" to "Frown",
        "ls-mouths-rest" to "Rest",
        "ls-mouths-smirk" to "Smirk",
        "ls-mouths-talk-small" to "Talk, small",
        "ls-mouths-talk-wide" to "Talk, wide",
        "ls-mouths-talk-round" to "Talk, round",
        "ls-mouths-teeth" to "Teeth",
        "ls-mouths-laugh" to "Big laugh",
        "ls-mouths-frown" to "Sad",
        "ls-desk" to "Desk",
        "ls-studio-guest-chair" to "Guest chair",
        "ls-studio-media-screen" to "Screen",
        "ls-studio-microphone" to "Microphone",
        "ls-studio-clamp-lamp" to "Lamp",
        "ls-studio-on-air" to "On air sign",
        "ls-studio-books" to "Books",
        "ls-studio-mug" to "Mug",
        "ls-studio-paper" to "Paper",
        "ls-studio-tape" to "Tape",
        "ls-studio-calendar" to "Calendar",
    )

    /** The name to show for a pack drawing saved as [name]. */
    fun readable(name: String): String = names[name] ?: name
}
