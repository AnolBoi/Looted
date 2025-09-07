package net.anoltongi.looted;

import net.anoltongi.looted.item.ModItems;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item.TooltipContext;
import net.minecraft.client.item.TooltipType;
import net.minecraft.text.Text;

import java.util.List;

public class LootedClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ItemTooltipCallback.EVENT.register((
                ItemStack stack,
                TooltipContext ctx,
                TooltipType type,
                List<Text> lines
        ) -> {
            if (stack.getItem() == ModItems.COMMON_LOOT_BAG) {
                lines.add(Text.translatable("tooltip.looted.loot_bag.tooltip"));
            }
        });
    }
}
