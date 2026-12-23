package dev.rinchan.paperplane.neoforge;

import com.mojang.serialization.MapCodec;
import dev.rinchan.paperplane.PaperPlane;
import dev.rinchan.paperplane.PaperPlaneChestLoot;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;

public final class PaperPlaneChestLootModifier implements IGlobalLootModifier {
    public static final PaperPlaneChestLootModifier INSTANCE = new PaperPlaneChestLootModifier();
    public static final MapCodec<PaperPlaneChestLootModifier> CODEC = MapCodec.unit(INSTANCE);

    private PaperPlaneChestLootModifier() {}

    @Override
    public ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        var tableId = context.getQueriedLootTableId();
        if (tableId == null) {
            return generatedLoot;
        }
        RandomSource random = context.getRandom();
        PaperPlaneChestLoot.roll(
            tableId.toString(),
            PaperPlane.currentConfig(),
            random.nextFloat(),
            random.nextFloat(),
            random.nextFloat()
        ).ifPresent(drop -> generatedLoot.add(new ItemStack(PaperPlane.itemFor(drop.kind()), drop.count())));
        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }

    @Override
    public int priority() {
        return 1000;
    }
}
