package com.morkva.localmobcap;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MobCapHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger("LocalMobCap");

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        MobCapConfig.loadAndDiscover(event);
    }

    @SubscribeEvent
    public void onEntityJoin(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (!(event.getEntity() instanceof Mob incoming)) return;

        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(incoming.getType());
        if (id == null) return;
        int cap = MobCapConfig.getCap(id);
        if (cap < 0) return;

        int count = 0;
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof Mob mob && mob.getType() == incoming.getType()) {
                count++;
                if (count >= cap) {
                    event.setCanceled(true);
                    return;
                }
            }
        }
    }
}
