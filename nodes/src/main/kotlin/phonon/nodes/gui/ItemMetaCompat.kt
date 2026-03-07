package phonon.nodes.gui

import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
import org.bukkit.inventory.meta.ItemMeta

private val legacySerializer = LegacyComponentSerializer.legacySection()

internal fun ItemMeta.setLegacyDisplayName(value: String) {
    this.displayName(legacySerializer.deserialize(value))
}

internal fun ItemMeta.setLegacyLore(value: List<String>) {
    this.lore(value.map { line -> legacySerializer.deserialize(line) })
}
