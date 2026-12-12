package com.missileengineering.part;

import com.missileengineering.MissileEngineering;
import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;

/**
 * Registers the "part" datapack registry. The same codec is used to send the parts
 * from the server to connected players, so every client sees the server's parts.
 */
public final class PartRegistry {
    public static final ResourceKey<Registry<PartDefinition>> KEY =
            ResourceKey.createRegistryKey(MissileEngineering.id("part"));

    private PartRegistry() {
    }

    public static void registerDataPackRegistries(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(KEY, PartDefinition.CODEC, PartDefinition.CODEC);
    }

    public static Optional<Registry<PartDefinition>> find(RegistryAccess access) {
        return access.registry(KEY);
    }

    /** Language key: part.<namespace>.<path>, e.g. part.missileengineering.solid_rocket_motor */
    public static Component displayName(ResourceLocation id) {
        return Component.translatable("part." + id.getNamespace() + "." + id.getPath());
    }
}
