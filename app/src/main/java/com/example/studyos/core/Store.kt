package com.example.studyos.core

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow

data class Item(
    val id: String,
    val name: String,
    val description: String,
    val type: String,
    val cost: Int
)

object Store {
    val ITEMS = listOf(
        Item(id = "item_halo_scholar", name = "Scholar Halo", description = "Animated golden halo for the mascot.", type = "Mascot", cost = 120),
        Item(id = "item_ninja_headband", name = "Ninja Headband", description = "A disciplined study-warrior headband.", type = "Mascot", cost = 150),
        Item(id = "item_party_mode", name = "Party Mode", description = "Tiny celebration aura around the mascot.", type = "Mascot", cost = 180),
        Item(id = "item_cyberpunk", name = "Cyberpunk Visor", description = "Neon visor for late-night focus sessions.", type = "Mascot", cost = 220),
        Item(id = "item_night_owl_skin", name = "Night Owl Cap", description = "Sleepy focus cap with moonlight vibes.", type = "Mascot", cost = 240),
        Item(id = "item_golden_desk", name = "Golden Desk", description = "Premium golden study desk trim.", type = "Mascot", cost = 260),
        Item(id = "item_aurora_dream", name = "Aurora Dream", description = "Animated northern-light study background.", type = "Theme", cost = 260),
        Item(id = "item_math_matrix", name = "Math Matrix", description = "Dark green matrix-inspired theme.", type = "Theme", cost = 180),
        Item(id = "item_spanish_fiesta", name = "Sol & Coral Palette", description = "Warm Andalusian sunset colors.", type = "Theme", cost = 200),
        Item(id = "item_astral_crown", name = "Crown", description = "A royal purple 3D crown with polished metal, faceted amethyst gemstones and animated reflections.", type = "Mascot", cost = 450),
        Item(id = "item_dragon_aura", name = "Dragon Aura", description = "Animated ethereal dragon flames and floating embers.", type = "Mascot", cost = 500),
        Item(id = "item_neon_katana", name = "Neon Katana", description = "Cyberpunk glowing katana resting on the desk.", type = "Mascot", cost = 400),
        Item(id = "theme_void_nexus", name = "Void Nexus", description = "Deep space anomaly with swirling dark matter.", type = "Theme", cost = 400),
        Item(id = "theme_sakura_drift", name = "Sakura Drift", description = "Midnight cherry blossoms with falling petals.", type = "Theme", cost = 450),
        Item(id = "theme_crimson_focus", name = "Crimson Focus", description = "Classic black & red focus theme.", type = "Theme", cost = 200),
        Item(id = "item_free_neon_ring", name = "Neon Ring (FREE)", description = "Free animated neon ring around the mascot.", type = "Mascot", cost = 0),
        Item(id = "item_free_orbit", name = "Golden Orbit (FREE)", description = "Free animated golden orbit around the mascot.", type = "Mascot", cost = 0),
Item(id = "item_big_bull", name = "The Big Bull", description = "The legendary golden bull of Dalal Street. Horns of fortune, nose ring of commitment.", type = "Mascot", cost = 1500),
Item(id = "item_cosmic_scholar", name = "Cosmic Scholar Aura", description = "A rotating galaxy with orbiting planets, pulsing nebulae, and shooting stars. Intensifies during focus sessions.", type = "Mascot", cost = 800),
Item(id = "item_quiet_orb", name = "Quiet Orb", description = "A clean white sphere with fixed black eyes. Calm, expressionless, and always at its laptop.", type = "Mascot", cost = 350),
Item(id = "item_santa_cap", name = "Santa Cap", description = "Red velvet cap with fluffy fur trim and a swinging pom-pom.", type = "Mascot", cost = 250),
Item(id = "theme_snowfall", name = "Snowfall Night", description = "A moonlit cabin, falling snow and a dock you can build snowmen on.", type = "Theme", cost = 0)
)

    val unlocked = MutableStateFlow<Set<String>>(emptySet())
    val equippedMascot = MutableStateFlow<String?>(null)
    val equippedTheme = MutableStateFlow<String?>(null)

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        if (::prefs.isInitialized) return
        prefs = context.applicationContext.getSharedPreferences("studyos_store", Context.MODE_PRIVATE)
        unlocked.value = (prefs.getStringSet("unlocked", emptySet()) ?: emptySet())
.map { it.trim() }
.filter { it.isNotEmpty() }
.toSet()
equippedMascot.value = prefs.getString("mascot", null)?.trim()?.takeIf { it.isNotEmpty() }
equippedTheme.value = prefs.getString("theme", null)?.trim()?.takeIf { it.isNotEmpty() }
save()
    }

    fun buy(id: String): Boolean {
        val normalizedId = id.trim()
val item = ITEMS.firstOrNull { it.id == normalizedId } ?: return false
if (unlocked.value.contains(item.id)) return true
        if (!Economy.spend(item.cost)) return false
        unlocked.value = unlocked.value + item.id
        save()
        return true
    }

    fun equip(id: String) {
val normalizedId = id.trim()
val item = ITEMS.firstOrNull { it.id == normalizedId } ?: return
if (!unlocked.value.contains(item.id)) return

when (item.type) {
"Mascot" -> equippedMascot.value = item.id
"Theme" -> equippedTheme.value = item.id
}
save()
}

    fun unlockAll() {
        unlocked.value = ITEMS.map { it.id }.toSet()
        save()
    }

    private fun save() {
        if (!::prefs.isInitialized) return
        prefs.edit()
            .putStringSet("unlocked", unlocked.value)
            .putString("mascot", equippedMascot.value)
            .putString("theme", equippedTheme.value)
            .apply()
    }
}
