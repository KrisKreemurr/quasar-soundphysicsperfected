package com.redsmods.sound_physics_perfected;

import com.redsmods.sound_physics_perfected.config.Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// QUASAR: NeoForge-only entry point (upstream's Fabric/Forge branches removed on this fork).
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = SoundPhysicsPerfected.MOD_ID, dist = Dist.CLIENT)
public class SoundPhysicsPerfected {
    public static final String MOD_ID = "sound_physics_perfected";
    public static final Logger DEBUG_LOGGER = LoggerFactory.getLogger(MOD_ID);

    public SoundPhysicsPerfected(ModContainer container) {
        Config.CONFIG.load();
        container.registerExtensionPoint(IConfigScreenFactory.class, (modContainer, parent) -> Config.configScreen(parent));
    }
}
