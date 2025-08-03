# Flow

Flow is a minimal library that lets you write *multi-step, event-driven Spigot interactions* using simple, procedural code — without callbacks, global state, or spaghetti logic.

Instead of managing listener lifecycles manually, you define your interaction as a function, and `Flow` handles the rest.

### 🌊 Why Flow?

Spigot plugins are notoriously verbose when it comes to multi-step player interactions.  
Flow turns that complexity into readable, sequential logic — the way it should be.

### 🚀 Features

- ✅ Write multi-step player interactions like normal functions
- ✅ Event listeners are automatically scoped and cleaned up
- ✅ Use `awaitEvent()` instead of callbacks
- ✅ Seamless `sync`/`nonBlocking` execution on the main thread
- ✅ Makes your plugin logic clean, modular, and fun to write

---

### ✨ Example

```java
public static @Nullable Vector makeGuess(Ctx<GeoGuessr> ctx, GeoGuessrMap map, Projection proj, int playerIdx) {
    ctx.sync(() -> {
        var inv = ctx.player().getInventory();
        inv.setItem(0, Item.ConfirmationPane);
        inv.setItem(1, Item.ExitItem);
    });

    try (var handler = ctx.subscribe(PlayerInteractEvent.class, Filter.isPlayer(ctx.player()))) {
        while (true) {
            var event = handler.awaitEvent();

            if (event.getItem() == Item.ConfirmationPane) {
                return ctx.player().getLocation().toVector();
            }

            if (event.getItem() == Item.ExitItem) {
                return null;
            }
        }
    }
}
```
