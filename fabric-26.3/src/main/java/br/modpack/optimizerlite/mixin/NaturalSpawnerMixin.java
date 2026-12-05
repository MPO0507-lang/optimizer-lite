package br.modpack.optimizerlite.mixin;

import br.modpack.optimizerlite.SpawnLimiter;
import br.modpack.optimizerlite.fabric.OptimizerLiteFabric;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Unico mixin do mod. Fabric nao tem evento para cancelar spawn natural.
 * Protecoes: config "required:false" + require=0 (se a assinatura nao bater, o mixin simplesmente
 * nao e aplicado, sem crash) e try/catch (nenhum erro aqui pode derrubar o jogo).
 * Roda ANTES de o mob ser criado (mais barato que cancelar depois).
 */
@Mixin(NaturalSpawner.class)
public abstract class NaturalSpawnerMixin {
    private static boolean optimizerlite$announced = false;

    /** No 26.x nao ha remapeamento, entao reflexao por nome funciona. Aceita campo ou metodo. */
    private static EntityType<?> optimizerlite$typeOf(Object data) {
        try {
            try {
                return (EntityType<?>) data.getClass().getMethod("type").invoke(data);
            } catch (NoSuchMethodException e) {
                return (EntityType<?>) data.getClass().getField("type").get(data);
            }
        } catch (Throwable t) {
            return null;
        }
    }

    @Inject(method = "isValidSpawnPostitionForType", at = @At("HEAD"), cancellable = true, require = 0)
    private static void optimizerlite$limit(ServerLevel level, MobCategory category, StructureManager structures,
                                            ChunkGenerator generator, MobSpawnSettings.SpawnerData data,
                                            BlockPos.MutableBlockPos pos, double distSq,
                                            CallbackInfoReturnable<Boolean> cir) {
        try {
            if (!optimizerlite$announced) {
                optimizerlite$announced = true;
                OptimizerLiteFabric.LOGGER.info("Spawn limiter ATIVO (mixin aplicado com sucesso).");
            }
            EntityType<?> type = optimizerlite$typeOf(data);
            if (SpawnLimiter.shouldBlock(level, category, type, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5)) {
                cir.setReturnValue(false);
            }
        } catch (Throwable ignored) {
            // nunca derrubar o jogo
        }
    }
}
