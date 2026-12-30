package com.morkva.localmobcap;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(LocalMobCap.MOD_ID)
public final class LocalMobCap {
    public static final String MOD_ID = "localmobcap";

    public LocalMobCap(IEventBus modBus) {
        NeoForge.EVENT_BUS.register(new MobCapHandler());
    }
}
