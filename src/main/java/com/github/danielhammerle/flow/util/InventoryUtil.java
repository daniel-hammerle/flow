package com.github.danielhammerle.flow.util;

import com.github.danielhammerle.flow.Ctx;
import org.bukkit.inventory.Inventory;

public class InventoryUtil {
    public static void clear(Ctx<?> ctx, Inventory inventory) {
        ctx.sync(() -> {
            inventory.clear();
        });
    }


}
