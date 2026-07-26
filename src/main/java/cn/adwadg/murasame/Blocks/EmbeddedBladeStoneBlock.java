package cn.adwadg.murasame.Blocks;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.Registry.ModBlocks;
import cn.adwadg.murasame.Registry.SoundRegistry;
import cn.adwadg.murasame.TileEntity.BlockEntity.EmbeddedBladeStoneEntity;
import cn.adwadg.murasame.config.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class EmbeddedBladeStoneBlock extends Block implements EntityBlock {
    private static final EntityType<?>[] UNDEAD_MOBS = {
            EntityType.ZOMBIE,
            EntityType.SKELETON,
            EntityType.WITHER_SKELETON,
            EntityType.ZOMBIFIED_PIGLIN,
            EntityType.DROWNED,
            EntityType.PHANTOM,
            EntityType.WITHER,
            EntityType.ZOMBIE_VILLAGER,
            EntityType.SKELETON_HORSE,
            EntityType.ZOMBIE_HORSE,
            EntityType.HUSK,
            EntityType.STRAY,
            EntityType.BOGGED,
            EntityType.ZOGLIN,
            EntityType.GIANT
    };

    public EmbeddedBladeStoneBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EmbeddedBladeStoneEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<T> type
    ) {
        return null;
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack heldStack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit
    ) {
        if (level.isClientSide() || hand != InteractionHand.MAIN_HAND) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof EmbeddedBladeStoneEntity embeddedStone)) {
            return ItemInteractionResult.FAIL;
        }

        if (player.experienceLevel < ModConfig.GAINLEVELNEEDED.get()) {
            reject(player, pos, "message.murasame.need_level", ModConfig.GAINLEVELNEEDED.get());
            return ItemInteractionResult.FAIL;
        }
        if (!hasKilledEnoughUndead(player)) {
            reject(
                    player,
                    pos,
                    "message.murasame.need_more_undead_kills",
                    ModConfig.GAINKILLNEEDED.get()
            );
            return ItemInteractionResult.FAIL;
        }
        if (!hasEnoughPositiveBuffs(player)) {
            reject(player, pos, "message.murasame.need_more_buffs", ModConfig.GAINEFFECTSNEEDED.get());
            return ItemInteractionResult.FAIL;
        }

        ItemStack blade = embeddedStone.getBladeStack();
        if (blade.isEmpty()) {
            Murasame.LOGGER.error("Unable to create Murasamemaru from its data definition");
            return ItemInteractionResult.FAIL;
        }

        level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.8F, 1.2F);
        level.playSound(null, pos, SoundEvents.WITHER_SPAWN, SoundSource.BLOCKS, 0.8F, 1.0F);
        if (!player.getInventory().add(blade)) {
            player.drop(blade, false);
        }

        if (player instanceof ServerPlayer serverPlayer) {
            cn.adwadg.murasame.advancement.ModAdvancements.grantFromStone(serverPlayer);
        }
        if (ModConfig.GAINCLEANLEVEL.get()) {
            player.giveExperienceLevels(-ModConfig.GAINLEVELNEEDED.get());
        }

        level.setBlock(pos, ModBlocks.EMPTY_STONE.get().defaultBlockState(), 3);
        return ItemInteractionResult.CONSUME;
    }

    private static void reject(Player player, BlockPos pos, String messageKey, int requirement) {
        player.displayClientMessage(Component.translatable(messageKey, requirement), true);
        player.level().playSound(
                null,
                pos,
                SoundRegistry.MURASAME_NO.get(),
                SoundSource.PLAYERS,
                1.0F,
                1.0F
        );
    }

    private static boolean hasKilledEnoughUndead(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return false;
        }

        int totalUndeadKills = 0;
        for (EntityType<?> undead : UNDEAD_MOBS) {
            totalUndeadKills += serverPlayer.getStats().getValue(Stats.ENTITY_KILLED.get(undead));
        }
        return totalUndeadKills >= ModConfig.GAINKILLNEEDED.get();
    }

    private static boolean hasEnoughPositiveBuffs(Player player) {
        long positiveEffects = player.getActiveEffects().stream()
                .filter(effect -> effect.getEffect().value().getCategory() == MobEffectCategory.BENEFICIAL)
                .count();
        return positiveEffects >= ModConfig.GAINEFFECTSNEEDED.get();
    }
}
