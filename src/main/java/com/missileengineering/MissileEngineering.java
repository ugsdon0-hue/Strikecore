package com.missileengineering;

import com.missileengineering.core.MissileConfig;
import com.missileengineering.core.ModCreativeTabs;
import com.missileengineering.core.ModItems;
import com.missileengineering.part.PartRegistry;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

/**
 * Entry point of the mod. Only wires things together; the real work lives in
 * the other packages (core, item, part, client, ...).
 */
@Mod(MissileEngineering.MODID)
public class MissileEngineering {
    public static final String MODID = "missileengineering";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MissileEngineering(IEventBus modEventBus, ModContainer modContainer) {
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.CREATIVE_TABS.register(modEventBus);

        // Missile parts are defined in JSON files (a "datapack registry").
        modEventBus.addListener(PartRegistry::registerDataPackRegistries);

        modContainer.registerConfig(ModConfig.Type.COMMON, MissileConfig.SPEC);
        LOGGER.info("Missile Engineering loaded (Stage 1: foundation)");
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
