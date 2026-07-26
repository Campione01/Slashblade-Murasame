package cn.adwadg.murasame.TileEntity.BlockEntity;

import cn.adwadg.murasame.Registry.ModEntities;
import cn.adwadg.murasame.logic.MurasameBladeHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class EmbeddedBladeStoneEntity extends BlockEntity {
    private ItemStack bladeStack = ItemStack.EMPTY;

    public EmbeddedBladeStoneEntity(BlockPos pos, BlockState state) {
        super(ModEntities.EMBEDDED_STONE_ENTITY.get(), pos, state);
    }

    public ItemStack getBladeStack() {
        if (this.bladeStack.isEmpty() && this.level != null) {
            this.bladeStack = MurasameBladeHelper.create(
                    this.level,
                    MurasameBladeHelper.MURASAMEMARU
            ).orElse(ItemStack.EMPTY);
        }
        return this.bladeStack.copy();
    }
}
