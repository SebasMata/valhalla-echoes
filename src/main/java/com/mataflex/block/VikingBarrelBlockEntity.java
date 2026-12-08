package com.mataflex.block;

import com.mataflex.item.custom.MeadType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class VikingBarrelBlockEntity extends BlockEntity {

    public static final int MAX_CHARGES = 4;
    public static final int BOTTLE_CHARGES = 2;
    public static final int TANKARD_CHARGES = 1;

    private static final String KEY_MEAD_TYPE = "mead_type";
    private static final String KEY_CHARGES = "charges";

    @Nullable
    private MeadType meadType;
    private int charges;

    public VikingBarrelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.VIKING_BARREL_BLOCK_ENTITY, pos, state);
    }

    public boolean isEmpty() {
        return this.meadType == null || this.charges <= 0;
    }

    @Nullable
    public MeadType getMeadType() {
        return this.isEmpty() ? null : this.meadType;
    }

    public int getCharges() {
        return this.isEmpty() ? 0 : this.charges;
    }

    public boolean canFillWithBottle(MeadType incomingType) {
        if (this.isEmpty()) {
            return true;
        }
        return this.meadType == incomingType && this.charges <= MAX_CHARGES - BOTTLE_CHARGES;
    }

    public boolean fillWithBottle(MeadType incomingType) {
        if (!this.canFillWithBottle(incomingType)) {
            return false;
        }
        this.meadType = incomingType;
        this.charges = Math.min(MAX_CHARGES, this.charges + BOTTLE_CHARGES);
        this.markDirtyAndUpdateSignal();
        return true;
    }

    public boolean canExtractBottle() {
        return !this.isEmpty() && this.charges >= BOTTLE_CHARGES;
    }

    @Nullable
    public MeadType extractBottle() {
        if (!this.canExtractBottle()) {
            return null;
        }
        MeadType extracted = this.meadType;
        this.charges -= BOTTLE_CHARGES;
        if (this.charges <= 0) {
            this.charges = 0;
            this.meadType = null;
        }
        this.markDirtyAndUpdateSignal();
        return extracted;
    }

    public boolean canServeTankard() {
        return !this.isEmpty() && this.charges >= TANKARD_CHARGES;
    }

    @Nullable
    public MeadType serveTankard() {
        if (!this.canServeTankard()) {
            return null;
        }
        MeadType served = this.meadType;
        this.charges -= TANKARD_CHARGES;
        if (this.charges <= 0) {
            this.charges = 0;
            this.meadType = null;
        }
        this.markDirtyAndUpdateSignal();
        return served;
    }

    private void markDirtyAndUpdateSignal() {
        this.setChanged();
        if (this.level != null) {
            this.level.updateNeighbourForOutputSignal(this.worldPosition, this.getBlockState().getBlock());
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!this.isEmpty() && this.meadType != null) {
            output.putString(KEY_MEAD_TYPE, this.meadType.getSerializedName());
            output.putInt(KEY_CHARGES, this.charges);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        Optional<MeadType> loadedType = input.getString(KEY_MEAD_TYPE).flatMap(MeadType::byName);
        int loadedCharges = Math.clamp(input.getIntOr(KEY_CHARGES, 0), 0, MAX_CHARGES);
        if (loadedType.isPresent() && loadedCharges > 0) {
            this.meadType = loadedType.get();
            this.charges = loadedCharges;
        } else {
            this.meadType = null;
            this.charges = 0;
        }
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!this.isEmpty() && this.meadType != null) {
            components.set(ModBlocks.VIKING_BARREL_CONTENTS, new VikingBarrelContents(this.meadType, this.charges));
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter componentInput) {
        super.applyImplicitComponents(componentInput);
        VikingBarrelContents contents = componentInput.get(ModBlocks.VIKING_BARREL_CONTENTS);
        if (contents != null && contents.charges() > 0) {
            this.meadType = contents.meadType();
            this.charges = Math.clamp(contents.charges(), 1, MAX_CHARGES);
        } else {
            this.meadType = null;
            this.charges = 0;
        }
    }

    @Override
    public void removeComponentsFromTag(ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard(KEY_MEAD_TYPE);
        output.discard(KEY_CHARGES);
    }
}
