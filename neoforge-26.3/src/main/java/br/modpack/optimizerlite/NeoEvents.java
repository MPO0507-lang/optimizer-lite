package br.modpack.optimizerlite;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = OptimizerLite.MODID)
public class NeoEvents {

    /** So spawn NATURAL. Spawner, ovo, comando, structure etc. passam direto. */
    @SubscribeEvent
    public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        if (event.getSpawnType() != EntitySpawnReason.NATURAL) return;
        Mob mob = event.getEntity();
        ServerLevel level = event.getLevel().getLevel();
        if (SpawnLimiter.shouldBlock(level, mob.getType().getCategory(), mob.getType(),
                event.getX(), event.getY(), event.getZ())) {
            event.setSpawnCancelled(true);
        }
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk()) return;
        if (event.getEntity() instanceof ItemEntity item && event.getLevel() instanceof ServerLevel && Cfg.itemMerge()) {
            ItemMerger.enqueue(item);
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        ItemMerger.tick();
    }
}
