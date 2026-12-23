package dev.rinchan.paperplane;

import java.util.Optional;
import java.util.Set;

/**
 * Pure-Java chest loot rules for single-use Paper Planes.
 *
 * <p>Only consumable planes ({@link PlaneKind#NORMAL} and {@link PlaneKind#BACK}) can ever drop;
 * reusable Ender planes are strictly excluded. When either {@code enableTpa} or {@code enableBack}
 * is disabled, the remaining enabled plane keeps its original per-chest drop rate rather than
 * inheriting the disabled plane's share.
 */
public final class PaperPlaneChestLoot {
    public static final float CHEST_LOOT_CHANCE = 0.15f;
    public static final int TPA_WEIGHT = 3;
    public static final int BACK_WEIGHT = 2;
    public static final int MAX_WEIGHT = TPA_WEIGHT + BACK_WEIGHT;
    public static final float TWO_STACK_CHANCE = 0.35f;
    public static final int MIN_COUNT = 1;
    public static final int MAX_COUNT = 2;

    private static final Set<String> ELIGIBLE_CHEST_TABLES = Set.of(
        "minecraft:chests/village/village_plains_house",
        "minecraft:chests/village/village_desert_house",
        "minecraft:chests/village/village_savanna_house",
        "minecraft:chests/village/village_snowy_house",
        "minecraft:chests/village/village_taiga_house",
        "minecraft:chests/village/village_cartographer",
        "minecraft:chests/simple_dungeon",
        "minecraft:chests/abandoned_mineshaft",
        "minecraft:chests/ruined_portal",
        "minecraft:chests/pillager_outpost",
        "minecraft:chests/stronghold_corridor",
        "minecraft:chests/stronghold_library",
        "minecraft:chests/shipwreck_treasure",
        "minecraft:chests/buried_treasure",
        "minecraft:chests/woodland_mansion",
        "minecraft:chests/igloo_chest",
        "minecraft:chests/desert_pyramid",
        "minecraft:chests/jungle_temple"
    );

    private PaperPlaneChestLoot() {}

    public record LootDrop(PlaneKind kind, int count) {}

    public static Set<String> eligibleChestTables() {
        return ELIGIBLE_CHEST_TABLES;
    }

    public static boolean isEligibleChestLoot(String lootTableId) {
        return lootTableId != null && ELIGIBLE_CHEST_TABLES.contains(lootTableId);
    }

    /**
     * Computes the effective trigger chance given the current config, preserving each enabled
     * plane's original drop probability when the other ability is disabled.
     */
    public static float effectiveChance(PaperPlaneConfig config) {
        if (config == null || !config.enableChestLoot()) {
            return 0.0f;
        }
        int activeWeight = (config.enableTpa() ? TPA_WEIGHT : 0)
            + (config.enableBack() ? BACK_WEIGHT : 0);
        if (activeWeight <= 0) {
            return 0.0f;
        }
        return CHEST_LOOT_CHANCE * ((float) activeWeight / (float) MAX_WEIGHT);
    }

    /**
     * Rolls an optional single-use plane drop for a loot table using three uniform {@code [0, 1)} floats.
     */
    public static Optional<LootDrop> roll(
        String lootTableId,
        PaperPlaneConfig config,
        float chanceRoll,
        float kindRoll,
        float countRoll
    ) {
        if (config == null || !config.enableChestLoot() || !isEligibleChestLoot(lootTableId)) {
            return Optional.empty();
        }
        int tpaWeight = config.enableTpa() ? TPA_WEIGHT : 0;
        int backWeight = config.enableBack() ? BACK_WEIGHT : 0;
        int totalWeight = tpaWeight + backWeight;
        if (totalWeight <= 0) {
            return Optional.empty();
        }
        float threshold = CHEST_LOOT_CHANCE * ((float) totalWeight / (float) MAX_WEIGHT);
        if (chanceRoll < 0.0f || chanceRoll >= threshold) {
            return Optional.empty();
        }

        PlaneKind chosen;
        if (tpaWeight > 0 && backWeight > 0) {
            float tpaShare = (float) tpaWeight / (float) totalWeight;
            chosen = kindRoll < tpaShare ? PlaneKind.NORMAL : PlaneKind.BACK;
        } else if (tpaWeight > 0) {
            chosen = PlaneKind.NORMAL;
        } else {
            chosen = PlaneKind.BACK;
        }

        int count = countRoll < TWO_STACK_CHANCE ? MAX_COUNT : MIN_COUNT;
        return Optional.of(new LootDrop(chosen, count));
    }
}
