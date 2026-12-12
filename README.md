# WindCharge Reset Velocity Fix

A tiny Fabric companion mod for [WindCharge Reset](https://modrinth.com/mod/windcharge-reset) that makes the reset's upward velocity actually reach the player who triggered it.

## The problem

WindCharge Reset 2.0 for Minecraft 1.21.1 applies its artificial velocity with `ServerPlayerEntity#addVelocity(...)`.

For a server player, that call only marks the entity as *velocity-dirty*. Vanilla's entity tracker sends dirty velocity updates to **other nearby players**, not to the tracked player's own client. The result is that the server consumes the wind charge and changes the player's velocity, but the owning client keeps falling as if nothing happened.

That is why increasing `minUpwardVelocity` in the WindCharge Reset config alone may not produce a visible boost.

## The fix

This mod mixes into `WindChargeResetFabric#applyArtificialVelocity` and sets `Entity#velocityModified = true` after the velocity is applied. Vanilla then sends the velocity update to the owning player's connection as well, so the reset is applied on the client immediately.

It does not modify or replace the WindCharge Reset jar, and it has no config of its own.

## Requirements

- Minecraft 1.21.1
- Fabric Loader 0.16.0 or newer
- Java 21
- [WindCharge Reset](https://modrinth.com/mod/windcharge-reset) 2.0 (Fabric)

## Installation

1. Install Fabric Loader for Minecraft 1.21.1.
2. Put `windchargereset-velocity-fix-1.0.0.jar` and WindCharge Reset in the `mods/` folder.
3. Install it on the server, or in the singleplayer instance. Clients do not need this mod, but having it installed is harmless.

Keep using `config/windchargereset.json` to tune the reset. Default values work fine; the only change this mod makes is fixing the client sync.

## Building from source

```bash
./gradlew build
```

The mod jar is written to `build/libs/`.

## Compatibility

The mixin targets the private method `applyArtificialVelocity` in `com.windchargereset.fabric.WindChargeResetFabric`. It was written and tested against the 1.21.1 Fabric build of WindCharge Reset 2.0. If WindCharge Reset changes that method in a future version, the mixin may need an update.

## License

MIT. See [LICENSE](LICENSE).
