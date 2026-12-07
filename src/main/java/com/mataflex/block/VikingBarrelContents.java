package com.mataflex.block;

import com.mataflex.item.custom.MeadType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Componente de datos inmutable que conserva el contenido y las cargas del Barril Vikingo
 * al romperse y al mostrarse en el inventario.
 */
public record VikingBarrelContents(MeadType meadType, int charges) {

    public static final Codec<VikingBarrelContents> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            MeadType.CODEC.fieldOf("mead_type").forGetter(VikingBarrelContents::meadType),
            Codec.intRange(1, VikingBarrelBlockEntity.MAX_CHARGES).fieldOf("charges").forGetter(VikingBarrelContents::charges)
    ).apply(instance, VikingBarrelContents::new));

    public static final StreamCodec<ByteBuf, VikingBarrelContents> STREAM_CODEC = StreamCodec.composite(
            MeadType.STREAM_CODEC,
            VikingBarrelContents::meadType,
            ByteBufCodecs.VAR_INT,
            VikingBarrelContents::charges,
            VikingBarrelContents::new
    );
}
