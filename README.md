# Auto Tool Switch

A client-side Minecraft Forge mod for **Minecraft 26.2** (Forge `26.2-65.1.0`, Java 25) that
automatically switches your hotbar to the right tool for what you're doing, then switches back
when you're done. Modeled after the behavior of the [AutoSwitch](https://github.com/dexman545/Fabric-Autoswitch)
Fabric mod, reimplemented natively for Forge.

## Features

- **Mining** — switches to the correct axe/pickaxe/shovel/hoe when you start breaking a block.
- **Combat** — switches to your best weapon (by attack damage, optionally including Sharpness)
  before you attack an entity.
- **Use actions** — switches tools for common right-click interactions: shearing sheep, tilling
  dirt/grass, stripping logs.
- Switches back to your original hotbar slot afterward (never fights a manual slot change).
- Only ever selects among your **existing hotbar slots** — items are never moved into the hotbar
  from your inventory, so there's no risk of item loss/duplication.

## Configuration

A commented config file is generated at `config/autotoolswitch-client.toml` on first run. It
controls, among other things:

- Which of mining / combat / use-actions to switch for
- Disabling switching while sneaking, in creative, or in multiplayer
- Preferring the lowest-tier tool that still works (to save your better tools' durability)
- Skipping tools that are depleted or about to break
- Switch / switch-back delay timing, and waiting for your attack cooldown before switching back
- Putting use-action tools in your offhand instead of your main hand

## Controls

- Keybind: **Toggle Auto Tool Switch** (unbound by default — set it in Controls)
- Chat command: `/autotoolswitch toggle`

## Building

Requires JDK 25.

```sh
./gradlew build       # builds the mod jar
./gradlew runClient   # launches a dev client with the mod loaded
```

## Status

Written against Forge 26.2-65.1.0's real source/decompiled classes, but not yet build-verified
end-to-end (no local JDK available at the time of writing). If `gradlew compileJava` turns up
issues, please open an issue.
