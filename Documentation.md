# Soul Debt Documentation 📘

This document is a practical reference for players, server owners, and modpack creators.

It covers gameplay behavior, balancing logic, full config reference, recommended presets, and troubleshooting.

## 1. What Soul Debt Does 💀❤️

Soul Debt changes death consequences with a keep-inventory economy model.

- Inventory is restored after death.
- Death first consumes stored lives.
- If lives are insufficient, the player pays with random item loss and optionally XP loss.
- Lives can be recovered through a Wandering Trader offer (Soul Apple) and configurable mob drops.

Result: less frustration than classic full inventory drops, while keeping real risk and long-term pressure.

## 2. Gameplay Flow (Server Authoritative) ⚙️

When a player dies, Soul Debt runs a server-side sequence:

1. Capture full pre-death state (inventory, armor, offhand, selected slot, total XP).
2. Remove normal drops and (optionally) prevent XP orbs from spawning.
3. On clone/respawn, restore captured state.
4. Apply penalty logic.
5. If current lives >= 1, consume exactly 1 stored life.
6. Otherwise, remove random eligible items and optionally remove XP percentage.
7. Sync updated lives to client.
8. Send summary message and trigger visual/audio effect payload.

This design keeps the system predictable for multiplayer and avoids client-side desync exploitation.

## 3. Player Guide 🎮

### 3.1 Lives

- Lives are your first death protection currency.
- If you have at least 1 life, death consumes exactly 1 life instead of deleting items.
- Stored lives are capped internally at 10 and shown as blue borders on the vanilla heart bar.

### 3.2 Soul Apple Sources

- Wandering Trader can sell a marked enchanted golden apple (Soul Apple).
- Vanilla mobs killed by players can also drop marked Soul Apples, based on configurable tiers.
- Consuming it grants configurable lives, clamped to the internal 10-life cap.
- If the player already has 10 stored lives, the Soul Apple cannot be consumed.
- If only part of the configured grant fits, the message shows the real amount gained.
- The offer has configurable emerald cost, max uses, trader XP reward, and price multiplier.
- Mob drops are not affected by Looting.

### 3.3 Item Loss Rules

If a player has no usable lives:

- Random non-empty inventory slots are selected from main inventory, armor, and offhand.
- Protected items are excluded from selection.
- If remove_whole_stack = true, whole stacks are deleted.
- If remove_whole_stack = false, only one item from each selected stack is removed.

### 3.4 XP Rules

- XP orb drops from player death can be globally blocked.
- Additional XP penalty can be applied when the player dies without stored lives.
- XP loss is percentage-based over total XP points.

## 4. HUD and Effects ✨

Soul Debt includes a life HUD and event feedback system.

- Blue borders appear on the vanilla heart bar, one border per stored life.
- The borders follow vanilla heart movement, including low-health shake and regeneration heart jumps.
- Event pulse can temporarily animate the stored-life borders.
- Floating text can appear and rise over time.
- Sounds and particles are triggered per event type.

Event categories:

- Purchase success
- Purchase failed
- Life consumed on death
- Items lost on death
- XP lost on death
- Items and XP lost on death

## 5. Full Configuration Reference 🧩

Config file generated at:

- config/souldebt-server.toml

All options below are generated in `souldebt-server.toml`.

### 5.1 [death]

| Key | Type | Default | Range | Description |
| --- | --- | --- | --- | --- |
| items_removed_per_death | int | 1 | 1..40 | Number of random eligible slots penalized when player has no lives. |
| remove_whole_stack | boolean | true | true/false | If true, delete full selected stack. If false, remove exactly 1 item from stack. |
| enable_xp_loss_on_item_penalty | boolean | true | true/false | Enables XP penalty when the player dies without stored lives. |
| xp_loss_percent_on_item_penalty | int | 25 | 0..100 | Percent of total XP points removed when player has no lives and XP penalty is enabled. |
| block_player_xp_orb_drop_on_death | boolean | true | true/false | If true, player deaths do not spawn XP orbs. |
| affect_creative_players | boolean | false | true/false | If true, creative players are also punished by Soul Debt rules. |
| affect_spectator_players | boolean | false | true/false | If true, spectator players are also punished by Soul Debt rules. |

### 5.2 [messages]

| Key | Type | Default | Range | Description |
| --- | --- | --- | --- | --- |
| enable_client_chat_messages | boolean | true | true/false | If false, Soul Debt does not send chat messages to players. |

This option only suppresses chat messages. HUD borders, sync, sounds, particles, and gameplay rules remain active.

### 5.3 [trader_offer]

| Key | Type | Default | Range | Description |
| --- | --- | --- | --- | --- |
| enable_life_apple_offer | boolean | true | true/false | Enables native Wandering Trader Soul Apple offer. |
| life_apple_emerald_cost | int | 32 | 1..64 | Emerald cost for Soul Apple. |
| life_apple_lives_granted | int | 1 | 1..100 | Lives granted when consuming marked Soul Apple, clamped to the internal 10-life cap. Soul Apples cannot be consumed at 10 lives. |
| life_apple_max_uses | int | 3 | 1..64 | How many times a trader can sell the Soul Apple. |
| life_apple_xp_reward | int | 2 | 0..20 | Villager/trader XP reward per Soul Apple sale. |
| life_apple_price_multiplier | double | 0.05 | 0.0..5.0 | Offer price multiplier behavior. |

### 5.4 [life_apple_mob_drops]

| Key | Type | Default | Range | Description |
| --- | --- | --- | --- | --- |
| enabled | boolean | true | true/false | Enables Soul Apple drops from configured vanilla mobs killed by players. |
| common_mobs | list<string> | 10 mob IDs | minecraft IDs | Common tier mobs. |
| common_chance_percent | double | 1.0 | 0.0..100.0 | Drop chance for common tier. |
| common_amount | int | 1 | 0..64 | Soul Apples dropped when common tier succeeds. |
| medium_mobs | list<string> | 6 mob IDs | minecraft IDs | Medium tier mobs. |
| medium_chance_percent | double | 5.0 | 0.0..100.0 | Drop chance for medium tier. |
| medium_amount | int | 1 | 0..64 | Soul Apples dropped when medium tier succeeds. |
| strong_mobs | list<string> | 6 mob IDs | minecraft IDs | Strong tier mobs. |
| strong_chance_percent | double | 10.0 | 0.0..100.0 | Drop chance for strong tier. |
| strong_amount | int | 2 | 0..64 | Soul Apples dropped when strong tier succeeds. |
| elite_mobs | list<string> | 5 mob IDs | minecraft IDs | Elite tier mobs. |
| elite_chance_percent | double | 20.0 | 0.0..100.0 | Drop chance for elite tier. |
| elite_amount | int | 2 | 0..64 | Soul Apples dropped when elite tier succeeds. |
| boss_mobs | list<string> | 5 mob IDs | minecraft IDs | Boss/extreme threat tier mobs. |
| boss_chance_percent | double | 100.0 | 0.0..100.0 | Drop chance for boss tier. |
| boss_amount | int | 5 | 0..64 | Soul Apples dropped when boss tier succeeds. |

### 5.5 [protected_items]

| Key | Type | Default | Description |
| --- | --- | --- | --- |
| ids | list<string> | built-in critical IDs | Items in this list are never removed by random penalty. |

Soul Debt always merges this config with an internal critical protection list, so existing configs also protect high-value vanilla items, shulker boxes, and known Travelers Backpack/Sophisticated Backpacks item IDs.

## 6. Recommended Presets 🎚️

### 6.1 Casual / Adventure

Use for exploration-focused servers where death should hurt, but not stall progression.

```toml
[death]
items_removed_per_death = 1
remove_whole_stack = false
enable_xp_loss_on_item_penalty = false
xp_loss_percent_on_item_penalty = 0

[trader_offer]
life_apple_emerald_cost = 20
life_apple_lives_granted = 2
life_apple_max_uses = 5
```

### 6.2 Default / Standard

Keeps original intended balance.

```toml
[death]
items_removed_per_death = 1
remove_whole_stack = true
enable_xp_loss_on_item_penalty = true
xp_loss_percent_on_item_penalty = 25

[trader_offer]
life_apple_emerald_cost = 32
life_apple_lives_granted = 1
life_apple_max_uses = 3
```

### 6.3 Hardcore / Survival Challenge

For high-risk progression loops and limited recovery windows.

```toml
[death]
items_removed_per_death = 3
remove_whole_stack = true
enable_xp_loss_on_item_penalty = true
xp_loss_percent_on_item_penalty = 40

[trader_offer]
life_apple_emerald_cost = 48
life_apple_lives_granted = 1
life_apple_max_uses = 1
```

## 7. Modpack Creator Notes 🧪

### 7.1 Integration Strategy

- Keep Soul Debt as the primary death-penalty authority.
- Avoid stacking with other mods that force their own keep-inventory or death rewrites without testing.
- If your pack has high loot volume, increase protected_items and/or disable whole-stack removal.
- Backpack-style storage items should be kept in protected_items to avoid deleting containers with contents.

### 7.2 Economy Tuning

- Soul Apple cost should track your emerald economy speed.
- In villager-heavy packs, consider increasing cost or reducing max uses.
- Tune life_apple_mob_drops tier chances and amounts to match your combat pace.
- `life_apple_lives_granted` can be above 1, but it is still clamped to 10 and cannot be used once the player is full.
- In combat-focused packs, tune Soul Apple access and item/XP penalties instead of changing the fixed 1-life death cost.

### 7.3 UX Tuning

- HUD, effects, the 10-life cap, and the 1-life death cost use fixed defaults and are no longer exposed in the generated server config.

## 8. Troubleshooting 🛠️

### 8.1 "Players still lose items unexpectedly"

Check:

- the player has no blue stored-life borders left on the vanilla heart bar.
- player mode settings (creative/spectator punishment).
- protected_items list does not include expected IDs.

### 8.2 "No Soul Apple appears on trader"

Check:

- enable_life_apple_offer = true
- trader spawned after config change
- no conflicting mod replacing trader offers globally

### 8.3 "HUD does not show"

Check:

- GUI not hidden in client settings
- local player is not in Creative or Spectator mode
- another HUD/resource-pack change is not replacing or covering the vanilla heart bar

### 8.4 "Soul Apple is not consumed"

Check:

- the player may already have 10 stored lives
- the item is a marked Soul Debt Soul Apple, not a regular enchanted golden apple
- client chat messages may be disabled, hiding the "stored lives are full" warning

### 8.5 "No Soul Apple drops from mobs"

Check:

- enabled = true in [life_apple_mob_drops]
- the mob is listed in one of the tier mob lists
- the mob was killed by a player
- chance_percent is high enough to observe during testing

## 9. FAQ ❓

### Is Soul Debt client-side or server-side?

Death handling and life accounting are server-authoritative. The HUD/effects layer is client presentation.

### Are normal player death drops used?

No. Soul Debt clears standard player drops and restores inventory from pre-death snapshot, then applies its own penalty rules.

### Can I disable XP orb drops but keep XP loss penalty?

Yes. Orb drop blocking and XP penalty when the player dies without stored lives are separate options.

### Can protected items include modded items?

Yes. Add full namespaced IDs, for example:

```toml
[protected_items]
ids = [
	"minecraft:totem_of_undying",
	"yourmod:legendary_blade"
]
```

## 10. Support and Feedback 🤝

Use your issue tracker / mod page comments to report:

- balance edge-cases,
- incompatible mod interactions,
- localization or documentation corrections.

For reports, include Minecraft version, NeoForge version, Soul Debt version, and your relevant config sections.
