package dev.rinchan.paperplane.fabric.mixin;

import dev.rinchan.paperplane.PaperPlane;
import dev.rinchan.paperplane.PaperPlaneChestLoot;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LootTable.class)
public abstract class LootTableMixin {
    @Shadow
    @Final
    @Nullable
    ResourceLocation randomSequence;

    @Inject(
        method = "getRandomItems(Lnet/minecraft/world/level/storage/loot/LootContext;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;",
        at = @At("RETURN")
    )
    private void paperPlane$appendChestLoot(
        LootContext context,
        CallbackInfoReturnable<ObjectArrayList<ItemStack>> cir
    ) {
        ResourceLocation tableId = this.randomSequence;
        if (tableId == null) {
            return;
        }
        RandomSource random = context.getRandom();
        PaperPlaneChestLoot.roll(
            tableId.toString(),
            PaperPlane.currentConfig(),
            random.nextFloat(),
            random.nextFloat(),
            random.nextFloat()
        ).ifPresent(drop -> cir.getReturnValue().add(new ItemStack(PaperPlane.itemFor(drop.kind()), drop.count())));
    }
}
