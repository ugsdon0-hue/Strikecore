package com.missileengineering.core;

import com.missileengineering.MissileEngineering;
import com.missileengineering.item.TabletItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MissileEngineering.MODID);

    /** The tablet: no durability, no fuel, no charging - it never wears out. */
    public static final DeferredItem<TabletItem> TABLET = ITEMS.registerItem(
            "tablet",
            TabletItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE));

    private ModItems() {
    }
}
