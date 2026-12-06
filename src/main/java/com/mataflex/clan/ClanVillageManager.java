package com.mataflex.clan;

import com.mataflex.ValhallaEchoes;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.Optional;

/**
 * Gestor centralizado para la lógica de clanes en las aldeas vikingas.
 * Asigna un clan de forma determinista por semilla del mundo y regiones de 512x512 bloques,
 * manteniendo consistencia en aldeas que cruzan bordes regionales y registrando
 * el StructureProcessor encargado de decorar las aldeas.
 */
public class ClanVillageManager {

    /**
     * Tamaño de región en bloques (2^9 = 512 bloques).
     * Todas las piezas de una aldea comparten el clan del centro de la estructura.
     */
    private static final int REGION_SHIFT = 9;

    public static final ResourceKey<Structure> VIKING_VILLAGE_STRUCTURE = ResourceKey.create(
            Registries.STRUCTURE,
            Identifier.fromNamespaceAndPath(ValhallaEchoes.MOD_ID, "viking_village")
    );

    public static MapCodec<ClanVillageProcessor> CLAN_VILLAGE_PROCESSOR;

    private ClanVillageManager() {
        // Clase de utilidad / gestor estático
    }

    /**
     * Inicializa el sistema de clanes y registra el procesador de estructuras.
     */
    public static void initialize() {
        CLAN_VILLAGE_PROCESSOR = Registry.register(
                BuiltInRegistries.STRUCTURE_PROCESSOR,
                Identifier.fromNamespaceAndPath(ValhallaEchoes.MOD_ID, "clan_village"),
                ClanVillageProcessor.MAP_CODEC
        );
        ValhallaEchoes.LOGGER.info("Initialized Viking Clan system and structure processor.");
    }

    /**
     * Indica si la dimensión admite territorio de clanes vikingos (solo Overworld).
     */
    public static boolean isClanTerritoryDimension(Level level) {
        return level.dimension() == Level.OVERWORLD;
    }

    /**
     * Obtiene el clan territorial en el Overworld para la posición dada, usando la semilla del mundo
     * y resolviendo el centro de la aldea si la posición pertenece a una {@code viking_village}
     * (evitando inconsistencias en aldeas que cruzan bordes de 512 bloques).
     * Devuelve {@link Optional#empty()} fuera del Overworld.
     */
    public static Optional<VikingClan> getTerritorialClan(ServerLevel level, BlockPos pos) {
        if (!isClanTerritoryDimension(level)) {
            return Optional.empty();
        }
        BlockPos anchorPos = resolveVillageAnchor(level, pos);
        return Optional.of(getClanForPos(level.getSeed(), anchorPos));
    }

    /**
     * Obtiene un clan determinista para una entidad o estructura usando la semilla del nivel.
     * En un {@link ServerLevel} cargado en Overworld también respeta el centro de la aldea si aplica;
     * durante worldgen ({@link WorldGenLevel}) evita consultas inseguras al {@code StructureManager}.
     */
    public static VikingClan getClanForPos(ServerLevelAccessor levelAccessor, BlockPos pos) {
        if (levelAccessor instanceof ServerLevel serverLevel) {
            BlockPos anchorPos = isClanTerritoryDimension(serverLevel)
                    ? resolveVillageAnchor(serverLevel, pos)
                    : pos;
            return getClanForPos(serverLevel.getSeed(), anchorPos);
        }
        if (levelAccessor instanceof WorldGenLevel worldGenLevel) {
            return getClanForPos(worldGenLevel.getSeed(), pos);
        }
        return getClanForPos(0L, pos);
    }

    /**
     * Obtiene el clan asignado a la región de 512x512 bloques correspondiente a una posición y semilla.
     */
    public static VikingClan getClanForPos(long seed, BlockPos pos) {
        int regionX = pos.getX() >> REGION_SHIFT;
        int regionZ = pos.getZ() >> REGION_SHIFT;

        long hash = (seed ^ 0x517cc1b727220a95L) * 0x9E3779B97F4A7C15L
                + (long) regionX * 341873128712L
                + (long) regionZ * 132897987541L;
        hash = (hash ^ (hash >>> 30)) * 0xbf58476d1ce4e5b9L;
        hash = (hash ^ (hash >>> 27)) * 0x94d049bb133111ebL;
        hash = hash ^ (hash >>> 31);

        int index = Math.floorMod(hash, VikingClan.VALUES.length);
        return VikingClan.VALUES[index];
    }

    /**
     * Si la posición cargada pertenece a una {@code viking_village}, devuelve el mismo punto ancla
     * del centro de la pieza inicial que {@code StructureStart#placeInChunk} pasa al procesador.
     */
    private static BlockPos resolveVillageAnchor(ServerLevel level, BlockPos pos) {
        if (!level.isLoaded(pos)) {
            return pos;
        }
        StructureStart start = level.structureManager().getStructureWithPieceAt(
                pos,
                holder -> holder.is(VIKING_VILLAGE_STRUCTURE)
        );
        if (start.isValid() && !start.getPieces().isEmpty()) {
            BoundingBox startBox = start.getPieces().getFirst().getBoundingBox();
            BlockPos center = startBox.getCenter();
            return new BlockPos(center.getX(), startBox.minY(), center.getZ());
        }
        return pos;
    }
}
