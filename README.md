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
public class QuizFlow {

	private static final ItemStack ConfirmItem = new ItemStack(Material.GREEN_STAINED_GLASS_PANE);
	private static final ItemStack DenyItem = new ItemStack(Material.RED_STAINED_GLASS_PANE);

	/**
	 * Runs a quiz flow for the player with a list of questions of the given type.
	 * Returns the player's score, or -1 if the quiz was cancelled due to timeout.
	 */
	static int quiz(Ctx<JavaPlugin> ctx, QuizType type) {
		List<String> questions = ctx.plugin().getMyQuestions(type);
		boolean[] answers = new boolean[questions.size()];

		try {
			for (int i = 0; i < questions.size(); ++i) {
				String question = questions.get(i);
				answers[i] = confirm(ctx, question);
			}
		} catch (TimeoutException e) {
			// Timeout means the player did not respond in time and the quiz is cancelled.
			ctx.player().sendMessage(Component.text("You took too long to answer and timed out!"));
			return -1;
		}

		int score = ctx.plugin().validateQuizAnswers(answers);
		ctx.player().sendMessage(Component.text("Your score is: ").append(Component.text(score)));
		return score;
	}

	/**
	 * Shows a confirmation prompt with the given message.
	 * Returns true if player confirms, false if denies.
	 * Throws TimeoutException if player takes longer than 30 seconds to respond.
	 */
	static boolean confirm(Ctx<JavaPlugin> ctx, String message) throws TimeoutException {
		ctx.sync(() -> {
			var inv = ctx.player().getInventory();
			inv.setItem(0, ConfirmItem);
			inv.setItem(1, DenyItem);
			ctx.player().showTitle(Title.title(Component.text(message), Component.empty()));
		});

		try (var handle = ctx.subscribe(PlayerInteractEvent.class, Filter.isPlayer(ctx.player()))) {
			while (true) {
				var event = handle.awaitEvent(Duration.ofSeconds(30)); // Throws TimeoutException on timeout.
				if (event.getItem() == ConfirmItem) return true;
				if (event.getItem() == DenyItem) return false;
				// Ignore other events.
			}
		}
	}
}

```

A flow is actually used by calling:

```java
public class MyPlugin extends JavaPlugin {
	@Override
	public void onEnable() {
		var flow = Flow.create(this, QuizFlow::quiz);
		// Example: start the quiz for a player asynchronously
		Player player = ...;
		flow.forPlayer(player, QuizType.Normal).thenAccept(score -> {
			// You can handle the result asynchronously here if needed.
			getLogger().info("Player finished quiz with score: " + score);
		});
	}
}
```


### ⚠️ Notes
- Flow is blocking internally. It runs each interaction in its own async thread.

- Timeout support via awaitEvent(Duration) is available.

- Nested flows and exceptions are supported.

Built to stay sane while writing [Minecraft GeoGuessr](https://github.com/daniel-hammerle/MinecraftGeoguessr) (WIP).
