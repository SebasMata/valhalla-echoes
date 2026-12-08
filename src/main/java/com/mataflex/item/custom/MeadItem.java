package com.mataflex.item.custom;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;

/**
 * Clase compartida para todas las variantes de hidromiel en botella de vidrio (*_mead)
 * y en jarra de madera (*_mead_tankard).
 */
public class MeadItem extends Item {

    public static final int BOTTLE_MAX_STACK = 1;
    public static final int TANKARD_MAX_STACK = 4;
    public static final float BOTTLE_CONSUME_SECONDS = 2.0F; // 40 ticks
    public static final float TANKARD_CONSUME_SECONDS = 1.0F; // 20 ticks

    public static final FoodProperties MEAD_FOOD = new FoodProperties.Builder()
            .nutrition(4)
            .saturationModifier(0.5F)
            .alwaysEdible()
            .build();

    private final MeadType meadType;
    private final boolean tankard;

    public MeadItem(Properties properties, MeadType meadType, boolean tankard) {
        super(properties);
        this.meadType = meadType;
        this.tankard = tankard;
    }

    public static Properties createProperties(MeadType meadType, boolean tankard, Item remainderContainer) {
        return new Properties()
                .stacksTo(tankard ? TANKARD_MAX_STACK : BOTTLE_MAX_STACK)
                .usingConvertsTo(remainderContainer)
                .food(MEAD_FOOD, meadType.createConsumable(tankard));
    }

    public MeadType getMeadType() {
        return this.meadType;
    }

    public boolean isTankard() {
        return this.tankard;
    }
}
