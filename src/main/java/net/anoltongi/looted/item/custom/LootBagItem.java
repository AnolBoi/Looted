package net.anoltongi.looted.item.custom;

import net.anoltongi.looted.sound.ModSounds;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;

public class LootBagItem extends Item {
    private final Identifier lootTableId;

    public LootBagItem(Settings settings, Identifier lootTableId) {
        super(settings);
        this.lootTableId = lootTableId;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            ServerWorld serverWorld = (ServerWorld) world;
            MinecraftServer server = serverWorld.getServer();

            RegistryKey<LootTable> key = RegistryKey.of(RegistryKeys.LOOT_TABLE, lootTableId);
            LootTable table = server.getReloadableRegistries().getLootTable(key);
            if (table == LootTable.EMPTY) {
                user.sendMessage(Text.literal("Loot table not found or empty: " + lootTableId), false);
                return TypedActionResult.fail(stack);
            }

            LootContextParameterSet ctx = new LootContextParameterSet.Builder(serverWorld)
                    .add(LootContextParameters.ORIGIN, user.getPos())
                    .add(LootContextParameters.THIS_ENTITY, user)
                    .build(LootContextTypes.CHEST);

            long seed = user.getRandom().nextLong();
            List<ItemStack> loot = table.generateLoot(ctx, seed);

            for (ItemStack item : loot) {
                if (!user.giveItemStack(item)) user.dropItem(item, false);
            }
            if (!user.isCreative()) {
                stack.decrement(1);
            }
            world.playSound(null, BlockPos.ofFloored(user.getPos()), ModSounds.LOOTBAG_OPENED, SoundCategory.NEUTRAL, 1f, 1f);
        }
        return TypedActionResult.success(stack, world.isClient());
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("tooltip.looted.loot_bag.tooltip"));
    }
}