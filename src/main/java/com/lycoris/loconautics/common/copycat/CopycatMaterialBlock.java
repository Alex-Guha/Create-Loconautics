package com.lycoris.loconautics.common.copycat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.common.extensions.IBlockExtension;

import org.jetbrains.annotations.Nullable;

// only the extension methods, a class method would win over these
public interface CopycatMaterialBlock extends IBlockExtension {
    @Override
    default BlockState getAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side,
                                     @Nullable BlockState queryState, @Nullable BlockPos queryPos) {
        return CopycatBlockLogic.appearance(state, level, pos, queryPos);
    }

    @Override
    default SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        return CopycatBlockLogic.materialAt(level, pos).getSoundType();
    }

    @Override
    default float getFriction(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        return CopycatBlockLogic.materialAt(level, pos).getFriction(level, pos, entity);
    }

    @Override
    default boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player) {
        return CopycatBlockLogic.materialAt(level, pos).canHarvestBlock(level, pos, player);
    }

    @Override
    default float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
        return CopycatBlockLogic.materialAt(level, pos).getExplosionResistance(level, pos, explosion);
    }

    @Override
    default boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
        return CopycatBlockLogic.materialAt(level, pos).canEntityDestroy(level, pos, entity);
    }

    @Override
    default float getEnchantPowerBonus(BlockState state, LevelReader level, BlockPos pos) {
        return CopycatBlockLogic.materialAt(level, pos).getEnchantPowerBonus(level, pos);
    }

    @Override
    default boolean addLandingEffects(BlockState state, ServerLevel level, BlockPos pos, BlockState sameState,
                                      LivingEntity entity, int particles) {
        return CopycatBlockLogic.materialAt(level, pos).addLandingEffects(level, pos, sameState, entity, particles);
    }

    @Override
    default boolean addRunningEffects(BlockState state, Level level, BlockPos pos, Entity entity) {
        return CopycatBlockLogic.materialAt(level, pos).addRunningEffects(level, pos, entity);
    }

    @Override
    default ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos,
                                        Player player) {
        return CopycatBlockLogic.cloneStack(new ItemStack((Block) this), target, level, pos, player);
    }
}
