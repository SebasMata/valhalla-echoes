package com.mataflex.block;

import com.mataflex.item.ModItems;
import com.mataflex.item.custom.MeadType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class VikingBarrelBlock extends BaseEntityBlock {

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    public VikingBarrelBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new VikingBarrelBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hitResult
    ) {
        if (stack.isEmpty()) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        Optional<MeadType> incomingBottleMead = MeadType.fromBottle(stack);
        boolean isGlassBottle = stack.is(Items.GLASS_BOTTLE);
        boolean isWoodenTankard = stack.is(ModItems.WOODEN_TANKARD);

        if (incomingBottleMead.isEmpty() && !isGlassBottle && !isWoodenTankard) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }

        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        if (!(level.getBlockEntity(pos) instanceof VikingBarrelBlockEntity barrel)) {
            return InteractionResult.PASS;
        }

        // 1. Llenar con botella de hidromiel (+2 cargas, devuelve botella vacía)
        if (incomingBottleMead.isPresent()) {
            MeadType incomingType = incomingBottleMead.get();
            if (barrel.fillWithBottle(incomingType)) {
                ItemStack result = ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE));
                player.setItemInHand(hand, result);
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 0.95F);
                sendBarrelStatus(player, barrel);
                return InteractionResult.SUCCESS;
            }
            if (!barrel.isEmpty() && barrel.getMeadType() != incomingType) {
                player.sendOverlayMessage(Component.translatable("block.valhalla-echoes.viking_barrel.feedback.wrong_type"));
            } else {
                player.sendOverlayMessage(Component.translatable("block.valhalla-echoes.viking_barrel.feedback.full"));
            }
            return InteractionResult.CONSUME;
        }

        // 2. Extraer con botella vacía (-2 cargas, requiere >= 2 cargas)
        if (isGlassBottle) {
            MeadType extracted = barrel.extractBottle();
            if (extracted != null) {
                ItemStack result = ItemUtils.createFilledResult(stack, player, new ItemStack(extracted.getBottleItem()));
                player.setItemInHand(hand, result);
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                sendBarrelStatus(player, barrel);
                return InteractionResult.SUCCESS;
            }
            if (barrel.getCharges() == 1) {
                player.sendOverlayMessage(Component.translatable("block.valhalla-echoes.viking_barrel.feedback.not_enough_for_bottle"));
            } else {
                player.sendOverlayMessage(Component.translatable("block.valhalla-echoes.viking_barrel.status.empty"));
            }
            return InteractionResult.CONSUME;
        }

        // 3. Servir en jarra vacía (-1 carga, requiere >= 1 carga)
        MeadType served = barrel.serveTankard();
        if (served != null) {
            ItemStack result = ItemUtils.createFilledResult(stack, player, new ItemStack(served.getTankardItem()));
            player.setItemInHand(hand, result);
            level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.15F);
            sendBarrelStatus(player, barrel);
            return InteractionResult.SUCCESS;
        }

        player.sendOverlayMessage(Component.translatable("block.valhalla-echoes.viking_barrel.status.empty"));
        return InteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hitResult
    ) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof VikingBarrelBlockEntity barrel) {
            sendBarrelStatus(player, barrel);
        }
        return InteractionResult.SUCCESS;
    }

    private static void sendBarrelStatus(Player player, VikingBarrelBlockEntity barrel) {
        if (barrel.isEmpty() || barrel.getMeadType() == null) {
            player.sendOverlayMessage(Component.translatable("block.valhalla-echoes.viking_barrel.status.empty"));
        } else {
            player.sendOverlayMessage(Component.translatable(
                    "block.valhalla-echoes.viking_barrel.status.filled",
                    Component.translatable(barrel.getMeadType().getTranslationKey()),
                    barrel.getCharges(),
                    VikingBarrelBlockEntity.MAX_CHARGES
            ));
        }
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        if (level.getBlockEntity(pos) instanceof VikingBarrelBlockEntity barrel) {
            return barrel.getCharges();
        }
        return 0;
    }
}
