package br.modpack.optimizerlite;

import java.util.ArrayDeque;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/**
 * Junta itens soltos identicos que estao perto uns dos outros (raio maior que o do vanilla).
 * NUNCA apaga itens: a quantidade do item removido e somada ao item que fica.
 * Ignora itens arremessados por jogadores/entidades e itens com delay de pickup.
 */
public final class ItemMerger {
    private record Pending(ItemEntity item, long due) {}

    private static final ArrayDeque<Pending> QUEUE = new ArrayDeque<>();
    private static final int MAX_QUEUE = 4096;
    private static final int DELAY_TICKS = 12;   // espera o pickup delay natural (10) acabar
    private static final int BUDGET = 64;        // maximo de tentativas por tick
    private static long tick = 0;

    private ItemMerger() {}

    public static void enqueue(ItemEntity item) {
        if (QUEUE.size() < MAX_QUEUE) QUEUE.add(new Pending(item, tick + DELAY_TICKS));
    }

    /** Chamar uma vez por tick do servidor. */
    public static void tick() {
        tick++;
        Cfg.poll();
        if (!Cfg.itemMerge()) { QUEUE.clear(); return; }
        int budget = BUDGET;
        while (budget-- > 0) {
            Pending p = QUEUE.peek();
            if (p == null || p.due() > tick) break;
            QUEUE.poll();
            try { process(p.item()); } catch (Throwable ignored) { /* nunca derrubar o servidor */ }
        }
    }

    private static void process(ItemEntity item) {
        if (item.isRemoved() || !item.isAlive() || item.hasPickUpDelay() || item.getOwner() != null) return;
        if (!(item.level() instanceof ServerLevel level)) return;

        ItemStack mine = item.getItem();
        if (mine.isEmpty() || mine.getCount() >= mine.getMaxStackSize()) return;

        double r = Cfg.itemMergeRadius();
        AABB box = item.getBoundingBox().inflate(r);

        ItemEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (ItemEntity other : level.getEntitiesOfClass(ItemEntity.class, box,
                o -> o != item && o.isAlive() && !o.hasPickUpDelay() && o.getOwner() == null)) {
            ItemStack theirs = other.getItem();
            if (!ItemStack.isSameItemSameComponents(mine, theirs)) continue;
            if (theirs.getCount() + mine.getCount() > theirs.getMaxStackSize()) continue;
            double d = other.distanceToSqr(item);
            if (d < bestDist) { bestDist = d; best = other; }
        }
        if (best != null) {
            best.setItem(best.getItem().copyWithCount(best.getItem().getCount() + mine.getCount()));
            item.discard();
        }
    }
}
