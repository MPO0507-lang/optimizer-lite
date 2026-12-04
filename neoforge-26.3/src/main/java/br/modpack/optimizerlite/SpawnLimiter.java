package br.modpack.optimizerlite;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Decide se um spawn NATURAL deve ser pulado. So olha mobs ja existentes; nunca remove nada. */
public final class SpawnLimiter {
    private SpawnLimiter() {}

    public static boolean shouldBlock(ServerLevel level, MobCategory cat, EntityType<?> type,
                                      double x, double y, double z) {
        if (type != null) {
            String id = BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
            if (Cfg.isBlocked(id)) return true;
        }

        int cap;
        if (cat == MobCategory.MONSTER) cap = Cfg.monsterCap();
        else if (cat == MobCategory.CREATURE) cap = Cfg.creatureCap();
        else return false;
        if (cap <= 0) return false;

        double r = Cfg.checkRadius();
        AABB box = AABB.ofSize(new Vec3(x, y, z), r * 2, r * 2, r * 2);
        int count = level.getEntitiesOfClass(Mob.class, box,
                m -> m.getType().getCategory() == cat && !m.isPersistenceRequired()).size();
        return count >= cap;
    }
}
