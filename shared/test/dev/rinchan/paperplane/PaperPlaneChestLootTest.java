package dev.rinchan.paperplane;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class PaperPlaneChestLootTest {
    private static final String DUNGEON = "minecraft:chests/simple_dungeon";

    @Test void eligibleTablesAreStrictlyVanillaExplorationChests() {
        assertFalse(PaperPlaneChestLoot.eligibleChestTables().isEmpty());
        for (String table : PaperPlaneChestLoot.eligibleChestTables()) {
            assertTrue(table.startsWith("minecraft:chests/"), "Unexpected non-chest loot table: " + table);
        }
        assertTrue(PaperPlaneChestLoot.isEligibleChestLoot("minecraft:chests/village/village_plains_house"));
        assertTrue(PaperPlaneChestLoot.isEligibleChestLoot("minecraft:chests/simple_dungeon"));
        assertTrue(PaperPlaneChestLoot.isEligibleChestLoot("minecraft:chests/abandoned_mineshaft"));
        assertTrue(PaperPlaneChestLoot.isEligibleChestLoot("minecraft:chests/ruined_portal"));
        assertTrue(PaperPlaneChestLoot.isEligibleChestLoot("minecraft:chests/pillager_outpost"));
        assertTrue(PaperPlaneChestLoot.isEligibleChestLoot("minecraft:chests/stronghold_library"));
        assertTrue(PaperPlaneChestLoot.isEligibleChestLoot("minecraft:chests/shipwreck_treasure"));
        assertTrue(PaperPlaneChestLoot.isEligibleChestLoot("minecraft:chests/buried_treasure"));
        assertTrue(PaperPlaneChestLoot.isEligibleChestLoot("minecraft:chests/woodland_mansion"));

        assertFalse(PaperPlaneChestLoot.isEligibleChestLoot(null));
        assertFalse(PaperPlaneChestLoot.isEligibleChestLoot("minecraft:chests/spawn_bonus_chest"));
        assertFalse(PaperPlaneChestLoot.isEligibleChestLoot("minecraft:pots/trial_chambers/corridor"));
        assertFalse(PaperPlaneChestLoot.isEligibleChestLoot("minecraft:entities/wandering_trader"));
    }

    @Test void fullConfigDropsOnlySingleUsePlanesInExpectedRatioAndCount() {
        PaperPlaneConfig allOn = new PaperPlaneConfig(true, true, true, true);
        assertEquals(PaperPlaneChestLoot.CHEST_LOOT_CHANCE, PaperPlaneChestLoot.effectiveChance(allOn), 1e-6f);

        Optional<PaperPlaneChestLoot.LootDrop> tpaOne = PaperPlaneChestLoot.roll(DUNGEON, allOn, 0.01f, 0.10f, 0.80f);
        assertEquals(Optional.of(new PaperPlaneChestLoot.LootDrop(PlaneKind.NORMAL, 1)), tpaOne);

        Optional<PaperPlaneChestLoot.LootDrop> backTwo = PaperPlaneChestLoot.roll(DUNGEON, allOn, 0.01f, 0.80f, 0.10f);
        assertEquals(Optional.of(new PaperPlaneChestLoot.LootDrop(PlaneKind.BACK, 2)), backTwo);

        assertEquals(Optional.empty(), PaperPlaneChestLoot.roll(DUNGEON, allOn, 0.20f, 0.10f, 0.10f));
    }

    @Test void disablingTpaNeverDropsNormalPlaneAndPreservesBackRate() {
        PaperPlaneConfig backOnly = new PaperPlaneConfig(false, true, true, true);
        float expected = PaperPlaneChestLoot.CHEST_LOOT_CHANCE
            * ((float) PaperPlaneChestLoot.BACK_WEIGHT / (float) PaperPlaneChestLoot.MAX_WEIGHT);
        assertEquals(expected, PaperPlaneChestLoot.effectiveChance(backOnly), 1e-6f);

        Optional<PaperPlaneChestLoot.LootDrop> hit = PaperPlaneChestLoot.roll(DUNGEON, backOnly, 0.01f, 0.0f, 0.50f);
        assertEquals(Optional.of(new PaperPlaneChestLoot.LootDrop(PlaneKind.BACK, 1)), hit);

        // Roll above scaled back-only threshold must not trigger even though below full CHEST_LOOT_CHANCE
        assertEquals(Optional.empty(), PaperPlaneChestLoot.roll(DUNGEON, backOnly, expected + 0.01f, 0.0f, 0.0f));
    }

    @Test void disablingBackNeverDropsBackPlaneAndPreservesTpaRate() {
        PaperPlaneConfig tpaOnly = new PaperPlaneConfig(true, false, true, true);
        float expected = PaperPlaneChestLoot.CHEST_LOOT_CHANCE
            * ((float) PaperPlaneChestLoot.TPA_WEIGHT / (float) PaperPlaneChestLoot.MAX_WEIGHT);
        assertEquals(expected, PaperPlaneChestLoot.effectiveChance(tpaOnly), 1e-6f);

        Optional<PaperPlaneChestLoot.LootDrop> hit = PaperPlaneChestLoot.roll(DUNGEON, tpaOnly, 0.01f, 0.99f, 0.10f);
        assertEquals(Optional.of(new PaperPlaneChestLoot.LootDrop(PlaneKind.NORMAL, 2)), hit);

        assertEquals(Optional.empty(), PaperPlaneChestLoot.roll(DUNGEON, tpaOnly, expected + 0.01f, 0.0f, 0.0f));
    }

    @Test void disablingChestLootOrBothAbilitiesProducesZeroDrops() {
        PaperPlaneConfig lootOff = new PaperPlaneConfig(true, true, false, true);
        PaperPlaneConfig bothOff = new PaperPlaneConfig(false, false, true, true);

        assertEquals(0.0f, PaperPlaneChestLoot.effectiveChance(lootOff), 1e-6f);
        assertEquals(0.0f, PaperPlaneChestLoot.effectiveChance(bothOff), 1e-6f);
        assertEquals(Optional.empty(), PaperPlaneChestLoot.roll(DUNGEON, lootOff, 0.0f, 0.0f, 0.0f));
        assertEquals(Optional.empty(), PaperPlaneChestLoot.roll(DUNGEON, bothOff, 0.0f, 0.0f, 0.0f));
        assertEquals(Optional.empty(), PaperPlaneChestLoot.roll("minecraft:chests/spawn_bonus_chest", PaperPlaneConfig.DEFAULT, 0.0f, 0.0f, 0.0f));
    }
}
