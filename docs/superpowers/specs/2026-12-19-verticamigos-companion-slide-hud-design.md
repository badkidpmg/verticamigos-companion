# Verticamigos Companion: Rename and Slide Stamina HUD Design

Date: 2026-12-19
Status: Approved

## Intent

Expand the `windcharge-reset-companion` project into `verticamigos-companion`, a shared companion mod for the Verticamigos pack. This first pass keeps the existing WindCharge Reset velocity fix and adds a visible, intuitive stamina HUD for Slide 1.0.5.

## Why

Slide tracks a hidden `movementFatigue` value from 0 to 100. Higher fatigue linearly reduces slide power from x1.0 to x0.24. Each normal slide adds 20 fatigue; a boosted slide adds 40. Recovery is 1.5/tick on ground, half while falling, and paused while sliding. At fatigue <= 0.001 and horizontal speed >= 3.0, the next slide is boosted (+12% power, costs 40 instead of 20).

Slide already sends these values in its debug-state payload, but only after its unbound debug HUD keybind is enabled. Its debug HUD shows raw text. Players therefore cannot see why slides feel weak or when a boosted slide is available.

## Goals

- Rename the project, mod identity, artifact, GitHub references, packwiz metadata, and vault note to `verticamigos-companion` / `Verticamigos Companion`.
- Preserve the existing WindCharge Reset `applyArtificialVelocity` velocity sync fix.
- Render Slide stamina as `100 - fatigue` using 10 segments of 10 points, centered above the vanilla status bars.
- Show normal segments in mint/green, low stamina (below 20) in red, and a gold bar plus a pulsing marker only when a boosted slide will actually trigger.
- Support three client HUD modes:
  - `Contextual` (default): visible while sliding, stamina < 100, or boost eligible. When none apply, hold 0.75s then fade over 0.5s.
  - `Always visible`: same bar always visible; subtle alpha when full and idle, full opacity when relevant.
  - `Hidden`: bar off.
- Make the mode configurable through Mod Menu using Cloth Config, persisted in client `config/verticamigos-companion.json`.
- Hold all publication steps (push, GitHub repo rename, release, packwiz publish) until the user explicitly asks.

## Non-goals

- No changes to Slide's mechanics, constants, input handling, or built-in debug HUD behavior.
- No configurable HUD position, scale, colors, or fade timings in this pass.
- No new companion network protocol.
- No tweaks to other pack mods in this pass.
- No server-side gameplay configuration.

## Constraints

- Minecraft 1.21.1, Fabric Loader, Java 21.
- Target Slide `1.0.5+1.21.1`; mixin targets use `remap = false` because Slide is not remapped.
- Mod Menu `11.0.5` is client-only; Cloth Config `15.0.140` is already in the pack.
- Companion must remain usable on a dedicated server without client-only Mod Menu classes.
- Existing WindCharge Reset mixin behavior must not regress.

## Approaches

### A. Reuse Slide's debug-state sync (chosen)

Server mixin sets `SlideState.debugHudRequested = true` after `SlideController.tickPlayer`, so Slide sends its existing `DebugStatePayload` each tick. Client mixin captures the payload before Slide's debug HUD enabled check and stores fatigue, horizontal speed, and active state. Companion renders its own HUD from those exact values.

Pros: exact mod calculations, no new packet type or protocol, least code. Cons: tied to Slide 1.0.5 internals, small payload per tick, and server-side companion is required for sync.

### B. Own companion sync packet

Companion adds its own S2C payload and server tick mixin reads `SlideState`.

Pros: explicit protocol, can sync only when needed. Cons: more code, more failure points, no gameplay benefit for this pack.

### C. Client-side prediction

Estimate fatigue locally from observed slides.

Pros: no network. Cons: drifts from server state and cannot reliably match boosted slides; rejected.

## Chosen implementation decisions

- Use package `com.verticamigos.companion`; mod id `verticamigoscompanion`; mod name `Verticamigos Companion`; artifact `verticamigos-companion`; version `2.0.0`.
- Keep WindCharge Reset mixin in the new package and common mixin config.
- Server mixin requests Slide debug sync each tick.
- Client mixin captures `SlidePackets.DebugStatePayload` at the start of Slide's client payload handler lambda.
- HUD state stores latest payload values on the client thread. Boost readiness uses the same thresholds as Slide: `fatigue <= 0.001` and `horizontalSpeed >= 3.0`.
- Rendering uses a client mixin on `InGameHud` render tail, drawing segments with vanilla `DrawContext.fill`; no custom textures or fonts.
- Contextual visibility uses a single timer: relevance sets timer to 1.25s; irrelevant drains it; alpha is `clamp(timer / 0.5, 0, 1)`, producing a 0.75s hold and 0.5s fade. Hidden renders nothing. Always visible uses alpha 0.55 when full and idle, otherwise 1.0.
- Config is loaded at client init and saved by the Mod Menu screen. Missing config creates defaults. Invalid JSON falls back to defaults with a log warning.
- Mod Menu integration is registered through the `modmenu` entrypoint and built with Cloth Config. Mod Menu and Cloth Config are compile-only dependencies; the config screen class is only loaded when Mod Menu opens it. Fabric API is not required by companion.
- Mod Menu and Cloth Config metadata use suggested/optional dependencies, avoiding server startup failure when client-only Mod Menu is absent.

## What's left to the builder

- Implement rename across Gradle, sources, resources, README, CI workflow, packwiz metadata, and vault note when publication is allowed.
- Add pure HUD logic tests covering stamina conversion, boost readiness thresholds, segment fill, and contextual visibility timing.
- Build and verify the remapped jar and run unit tests.
- Prepare publication steps (GitHub repo rename, push, tag/release, packwiz update, vault sync, commits) but execute none until the user asks.
