package com.mataflex.clan;

import com.mataflex.ValhallaEchoes;
import com.mataflex.clan.banner.ClanBannerHelper;
import com.mataflex.entity.MysticalVikingEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.MagmaBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Procesador de estructuras que adapta automáticamente los estandartes y contenedores
 * de una aldea vikinga al clan correspondiente a su semilla y centro de estructura,
 * y genera vikingos residentes y patrulleros de forma controlada y segura.
 */
public class ClanVillageProcessor implements StructureProcessor {

    public static final ClanVillageProcessor INSTANCE = new ClanVillageProcessor();
    public static final MapCodec<ClanVillageProcessor> MAP_CODEC = MapCodec.unit(() -> INSTANCE);

    /**
     * Máximo de residentes por sección de cabaña:
     * - Cabañas pequeñas y medianas (1 puerta: simple, big, blast) -> 1 residente.
     * - Cabaña social grande (puerta doble = 2 puertas) -> 2 residentes en total.
     */
    private static final int MAX_RESIDENTS_PER_HUT_SLICE = 2;

    /**
     * Probabilidad independiente por tramo de calle de generar 1 patrullero residente.
     */
    private static final float STREET_PATROL_SPAWN_CHANCE = 0.15F;

    /**
     * Probabilidad determinista por sección de cabaña con contenedores de colocar
     * como máximo 1 molde de estandarte del clan (evitando llenar cada cofre/barril).
     */
    private static final float CONTAINER_PATTERN_SLICE_CHANCE = 0.50F;

    private ClanVillageProcessor() {
    }

    @Override
    public StructureTemplate.StructureBlockInfo processBlock(
            @NonNull LevelReader level,
            @NonNull BlockPos offset,
            @NonNull BlockPos villageCenter,
            @NonNull BlockPos relativePos,
            StructureTemplate.@NonNull StructureBlockInfo transformedBlockInfo,
            @NonNull StructurePlaceSettings settings
    ) {
        BlockState state = transformedBlockInfo.state();

        // Reemplazar cualquier estandarte por el estandarte y patrón del clan del centro de la aldea
        if (ClanBannerHelper.isBannerBlock(state)) {
            long seed = extractSeed(level);
            VikingClan clan = ClanVillageManager.getClanForPos(seed, villageCenter);
            BlockState newBannerState = ClanBannerHelper.getClanBannerState(state, clan);
            CompoundTag newBannerNbt = ClanBannerHelper.applyClanPatternToBannerNbt(transformedBlockInfo.nbt(), clan);
            return new StructureTemplate.StructureBlockInfo(
                    transformedBlockInfo.pos(),
                    newBannerState,
                    newBannerNbt
            );
        }

        return transformedBlockInfo;
    }

    @Override
    public @NonNull List<StructureTemplate.StructureBlockInfo> finalizeProcessing(
            @NonNull ServerLevelAccessor level,
            @NonNull BlockPos offset,
            @NonNull BlockPos villageCenter,
            @NonNull List<StructureTemplate.StructureBlockInfo> originalBlockInfos,
            @NonNull List<StructureTemplate.StructureBlockInfo> processedBlockInfos,
            @NonNull StructurePlaceSettings settings
    ) {
        if (processedBlockInfos.isEmpty()) {
            return processedBlockInfos;
        }

        Map<BlockPos, BlockState> pieceBlocks = new HashMap<>(processedBlockInfos.size());
        List<BlockPos> doorAnchors = new ArrayList<>();
        List<BlockPos> storageAnchors = new ArrayList<>();
        List<BlockPos> streetPaths = new ArrayList<>();
        List<Integer> eligibleContainerIndices = new ArrayList<>();
        int maxPieceY = Integer.MIN_VALUE;

        for (int i = 0; i < processedBlockInfos.size(); i++) {
            StructureTemplate.StructureBlockInfo info = processedBlockInfos.get(i);
            BlockPos blockPos = info.pos();
            BlockState state = info.state();
            pieceBlocks.put(blockPos, state);
            if (blockPos.getY() > maxPieceY) {
                maxPieceY = blockPos.getY();
            }

            if (state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER) {
                doorAnchors.add(blockPos);
            } else if (state.getBlock() instanceof BedBlock && state.getValue(BedBlock.PART) == BedPart.HEAD) {
                storageAnchors.add(blockPos);
            } else if (state.getBlock() instanceof ChestBlock || state.getBlock() instanceof BarrelBlock) {
                storageAnchors.add(blockPos);
                if (isEligiblePatternContainer(state, info.nbt())) {
                    eligibleContainerIndices.add(i);
                }
            } else if (state.is(Blocks.DIRT_PATH)) {
                streetPaths.add(blockPos);
            }
        }

        // Todas las piezas de una misma aldea usan el mismo centro de estructura (villageCenter) y semilla
        long seed = extractSeed(level);
        VikingClan clan = ClanVillageManager.getClanForPos(seed, villageCenter);
        List<StructureTemplate.StructureBlockInfo> resultInfos = processedBlockInfos;

        // 1. Insertar como máximo 1 molde de estandarte del clan por sección con contenedores (con probabilidad limitada)
        if (!eligibleContainerIndices.isEmpty()) {
            BlockPos firstContainerPos = processedBlockInfos.get(eligibleContainerIndices.getFirst()).pos();
            RandomSource containerRandom = settings.getRandom(firstContainerPos);
            if (containerRandom.nextFloat() < CONTAINER_PATTERN_SLICE_CHANCE) {
                int chosenIndex = eligibleContainerIndices.get(containerRandom.nextInt(eligibleContainerIndices.size()));
                StructureTemplate.StructureBlockInfo containerInfo = processedBlockInfos.get(chosenIndex);
                CompoundTag updatedNbt = addClanPatternItemToContainer(containerInfo.nbt(), clan);
                if (updatedNbt != null && updatedNbt != containerInfo.nbt()) {
                    resultInfos = new ArrayList<>(processedBlockInfos);
                    resultInfos.set(chosenIndex, new StructureTemplate.StructureBlockInfo(
                            containerInfo.pos(),
                            containerInfo.state(),
                            updatedNbt
                    ));
                }
            }
        }

        // 2. Generar residentes dentro de cabañas (anclados por puertas) o patrulleros en calles
        if (!doorAnchors.isEmpty()) {
            RandomSource hutRandom = settings.getRandom(doorAnchors.getFirst());
            int desiredCount = Math.min(doorAnchors.size(), MAX_RESIDENTS_PER_HUT_SLICE);
            BlockPos sortAnchor = !storageAnchors.isEmpty() ? storageAnchors.getFirst() : doorAnchors.getFirst();
            List<BlockPos> validSpots = findSafeInteriorSpawnSpots(pieceBlocks, maxPieceY, sortAnchor);

            int spawned = 0;
            List<BlockPos> chosenSpots = new ArrayList<>();
            for (BlockPos candidate : validSpots) {
                if (spawned >= desiredCount) {
                    break;
                }
                boolean tooClose = false;
                for (BlockPos existing : chosenSpots) {
                    if (existing.distSqr(candidate) < 4.0D) {
                        tooClose = true;
                        break;
                    }
                }
                if (tooClose) {
                    continue;
                }
                spawnResidentViking(level, candidate, clan, hutRandom);
                chosenSpots.add(candidate);
                spawned++;
            }
        } else if (storageAnchors.isEmpty() && !streetPaths.isEmpty()) {
            // Cada tramo de calle tira un dado independiente usando su propia posición (no el centro de la aldea)
            RandomSource streetRandom = settings.getRandom(streetPaths.getFirst());
            if (streetRandom.nextFloat() < STREET_PATROL_SPAWN_CHANCE) {
                BlockPos spawnPos = findSafeStreetSpawnSpot(level, pieceBlocks, streetPaths);
                if (spawnPos != null) {
                    spawnResidentViking(level, spawnPos, clan, streetRandom);
                }
            }
        }

        return resultInfos;
    }

    private static long extractSeed(LevelReader level) {
        if (level instanceof WorldGenLevel worldGenLevel) {
            return worldGenLevel.getSeed();
        }
        if (level instanceof ServerLevelAccessor serverLevelAccessor) {
            return serverLevelAccessor.getLevel().getSeed();
        }
        return 0L;
    }

    private static boolean isEligiblePatternContainer(BlockState state, CompoundTag nbt) {
        if (nbt == null || nbt.contains("LootTable")) {
            return false;
        }
        // Evitar contar dos veces un cofre doble
        if (state.getBlock() instanceof ChestBlock && state.getValue(ChestBlock.TYPE) == ChestType.RIGHT) {
            return false;
        }
        return true;
    }

    private static List<BlockPos> findSafeInteriorSpawnSpots(
            Map<BlockPos, BlockState> pieceBlocks,
            int maxPieceY,
            BlockPos anchor
    ) {
        List<BlockPos> spots = new ArrayList<>();

        for (Map.Entry<BlockPos, BlockState> entry : pieceBlocks.entrySet()) {
            BlockPos floorPos = entry.getKey();
            BlockState floorState = entry.getValue();

            if (!isSafeInteriorFloorBlock(floorState)) {
                continue;
            }

            BlockPos feetPos = floorPos.above();
            BlockPos headPos = floorPos.above(2);
            BlockState feetState = pieceBlocks.get(feetPos);
            BlockState headState = pieceBlocks.get(headPos);

            // Exigir aire explícito para pies/cabeza y un techo sólido de la pieza encima para evitar tejados y porches
            if (feetState != null && feetState.isAir()
                    && headState != null && headState.isAir()
                    && hasSolidRoofAbove(pieceBlocks, headPos, maxPieceY)) {
                spots.add(feetPos);
            }
        }

        // Priorizar espacios interiores cercanos al mobiliario/puerta de la cabaña
        spots.sort(Comparator.comparingDouble(spot -> spot.distSqr(anchor)));
        return spots;
    }

    private static boolean hasSolidRoofAbove(Map<BlockPos, BlockState> pieceBlocks, BlockPos headPos, int maxPieceY) {
        for (int y = headPos.getY() + 1; y <= maxPieceY; y++) {
            BlockState aboveState = pieceBlocks.get(new BlockPos(headPos.getX(), y, headPos.getZ()));
            if (aboveState == null || aboveState.isAir() || aboveState.getBlock() instanceof LeavesBlock) {
                continue;
            }
            if (!aboveState.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static boolean isSafeInteriorFloorBlock(BlockState state) {
        if (state.isAir()
                || state.is(Blocks.DIRT_PATH)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.SNOW_BLOCK)
                || state.getBlock() instanceof CampfireBlock
                || state.getBlock() instanceof FireBlock
                || state.getBlock() instanceof MagmaBlock
                || state.getBlock() instanceof LeavesBlock
                || state.getBlock() instanceof FenceBlock
                || state.getBlock() instanceof WallBlock
                || state.getBlock() instanceof DoorBlock
                || state.getBlock() instanceof BedBlock
                || state.getBlock() instanceof ChestBlock
                || state.getBlock() instanceof BarrelBlock) {
            return false;
        }
        // Usar EmptyBlockGetter.INSTANCE porque los bloques de la pieza aún no se han colocado en el mundo
        return state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
    }

    private static BlockPos findSafeStreetSpawnSpot(
            ServerLevelAccessor level,
            Map<BlockPos, BlockState> pieceBlocks,
            List<BlockPos> streetPaths
    ) {
        int size = streetPaths.size();
        int mid = size / 2;
        for (int delta = 0; delta < size; delta++) {
            int idx = (mid + delta) % size;
            BlockPos candidate = streetPaths.get(idx).above();
            if (isPassableForSpawn(level, pieceBlocks, candidate)
                    && isPassableForSpawn(level, pieceBlocks, candidate.above())) {
                return candidate;
            }
        }
        return null;
    }

    private static boolean isPassableForSpawn(
            ServerLevelAccessor level,
            Map<BlockPos, BlockState> pieceBlocks,
            BlockPos pos
    ) {
        BlockState planned = pieceBlocks.get(pos);
        if (planned != null) {
            return planned.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty()
                    && planned.getFluidState().isEmpty();
        }
        BlockState existing = level.getBlockState(pos);
        return existing.getCollisionShape(level, pos).isEmpty()
                && existing.getFluidState().isEmpty();
    }

    private static void spawnResidentViking(
            ServerLevelAccessor level,
            BlockPos spawnPos,
            VikingClan clan,
            RandomSource random
    ) {
        MysticalVikingEntity viking = ValhallaEchoes.MYSTICAL_VIKING.create(
                level.getLevel(),
                EntitySpawnReason.STRUCTURE
        );
        if (viking == null) {
            return;
        }

        viking.setClan(clan);
        viking.setPersistenceRequired();
        viking.snapTo(
                spawnPos.getX() + 0.5D,
                spawnPos.getY(),
                spawnPos.getZ() + 0.5D,
                random.nextFloat() * 360.0F,
                0.0F
        );
        viking.finalizeSpawn(
                level,
                level.getCurrentDifficultyAt(spawnPos),
                EntitySpawnReason.STRUCTURE,
                null
        );
        level.addFreshEntityWithPassengers(viking);
    }

    private static CompoundTag addClanPatternItemToContainer(CompoundTag originalNbt, VikingClan clan) {
        if (originalNbt == null || originalNbt.contains("LootTable")) {
            return originalNbt;
        }

        CompoundTag nbt = originalNbt.copy();
        ListTag itemsList = nbt.getListOrEmpty("Items").copy();

        String itemId = BuiltInRegistries.ITEM.getKey(clan.getBannerPatternItem()).toString();
        boolean alreadyPresent = false;
        boolean[] occupiedSlots = new boolean[27];

        for (int i = 0; i < itemsList.size(); i++) {
            CompoundTag itemTag = itemsList.getCompoundOrEmpty(i);
            int slot = itemTag.getByteOr("Slot", (byte) 0) & 255;
            if (slot >= 0 && slot < occupiedSlots.length) {
                occupiedSlots[slot] = true;
            }
            if (itemId.equals(itemTag.getStringOr("id", ""))) {
                alreadyPresent = true;
            }
        }

        if (!alreadyPresent) {
            // Buscar el centro del cofre (slot 13) o el primer slot libre
            int targetSlot = !occupiedSlots[13] ? 13 : -1;
            if (targetSlot == -1) {
                for (int s = 0; s < occupiedSlots.length; s++) {
                    if (!occupiedSlots[s]) {
                        targetSlot = s;
                        break;
                    }
                }
            }

            if (targetSlot != -1) {
                CompoundTag patternItemTag = new CompoundTag();
                patternItemTag.putByte("Slot", (byte) targetSlot);
                patternItemTag.putString("id", itemId);
                patternItemTag.putInt("count", 1);
                itemsList.add(patternItemTag);
                nbt.put("Items", itemsList);
            }
        }

        return nbt;
    }

    @Override
    public @NonNull MapCodec<? extends StructureProcessor> codec() {
        return MAP_CODEC;
    }
}
