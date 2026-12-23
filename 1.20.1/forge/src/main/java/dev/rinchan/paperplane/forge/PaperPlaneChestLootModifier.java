package dev.rinchan.paperplane.forge;

import com.mojang.serialization.Codec;
import dev.rinchan.paperplane.PaperPlane;
import dev.rinchan.paperplane.PaperPlaneChestLoot;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import org.jetbrains.annotations.NotNull;

public final class PaperPlaneChestLootModifier implements IGlobalLootModifier {
    public static final PaperPlaneChestLootModifier INSTANCE = new PaperPlaneChestLootModifier();
    public static final Codec<PaperPlaneChestLootModifier> CODEC = Codec.unit(INSTANCE);

    private PaperPlaneChestLootModifier() {}

    @NotNull
    @Override
    public ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        ResourceLocation tableId = context.getQueriedLootTableId();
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
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
