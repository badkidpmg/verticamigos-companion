# Verticamigos Companion Rename + Slide Stamina HUD Implementation Plan

> **For agentic workers:** Execute invasively inline in this session. Steps use checkbox syntax for tracking.

**Goal:** Rename the WindCharge Reset companion into Verticamigos Companion and add a configurable Mod Menu Slide stamina HUD.

**Architecture:** Keep existing WindCharge Reset velocity sync mixin. Reuse Slide 1.0.5's existing debug-state payload by forcing server sync from a server mixin and capturing the client payload in a client mixin. Pure HUD math lives in testable classes; rendering and Mod Menu/Cloth Config integration stay client-only.

**Tech Stack:** Java 21, Fabric Loom 1.16.3, Minecraft 1.21.1 Yarn `1.21.1+build.3`, Mod Menu 11.0.5 (compile-only), Cloth Config 15.0.140 (compile-only), JUnit 5.

**Spec:** `docs/superpowers/specs/2026-12-19-verticamigos-companion-slide-hud-design.md`

## Global Constraints

- Do not push, rename GitHub repo, create releases, or publish packwiz/vault changes until the user explicitly says so.
- Target Slide `1.0.5+1.21.1`; mixins targeting Slide use `remap = false`.
- Keep existing WindCharge Reset mixin behavior.
- No new companion networking protocol; reuse Slide's debug payload.
- Client-only Mod Menu/Cloth Config classes must not break dedicated server usage.

## Task 1: Rename project identity and add build dependencies

**Files:**
- Modify: `settings.gradle.kts`, `gradle.properties`, `build.gradle.kts`, `src/main/resources/fabric.mod.json`
- Create: `src/main/resources/verticamigoscompanion.mixins.json`
- Rename: `src/main/resources/windchargeresetfix.mixins.json` (remove)
- Rename: `src/main/java/com/verticamigos/windchargeresetfix/mixin/WindChargeResetFabricMixin.java` -> `src/main/java/com/verticamigos/companion/mixin/WindChargeResetFabricMixin.java`
- Modify: `.github/workflows/build.yml`, `README.md`

- [ ] Set root name `verticamigos-companion`, mod version `2.0.0`, archive `verticamigos-companion`, mod id `verticamigoscompanion`, name `Verticamigos Companion`, package `com.verticamigos.companion`.
- [ ] Add Modrinth Maven, Shedaniel Maven, Terraformers Maven, Maven Central. Add `modCompileOnly` for Slide `maven.modrinth:rJXt0lpH:1.0.5+1.21.1`, Mod Menu `11.0.5`, Cloth Config `15.0.140`, and JUnit Jupiter for tests.
- [ ] Keep WindCharge Reset mixin code unchanged except package declaration; move to `verticamigoscompanion.mixins.json`.
- [ ] Update release workflow artifact/title to Verticamigos Companion.

## Task 2: Pure HUD logic and tests

**Files:**
- Create: `src/main/java/com/verticamigos/companion/client/hud/SlideHudLogic.java`
- Create: `src/test/java/com/verticamigos/companion/client/hud/SlideHudLogicTest.java`

**Interfaces:**
- `SlideHudLogic.staminaFromFatigue(double fatigue): double` clamps `100 - fatigue` to `[0, 100]`.
- `SlideHudLogic.isBoostReady(double fatigue, double horizontalSpeed): boolean` returns `fatigue <= 0.001 && horizontalSpeed >= 3.0`.
- `SlideHudLogic.segmentFill(double stamina, int segmentIndex): float` returns fill fraction `[0, 1]` for 10-point segments 0-9.
- `SlideHudLogic.ContextualFade` class with `update(boolean relevant, double deltaSeconds): float` implementing 0.75s hold + 0.5s fade; `alpha` accessor.
- `SlideHudLogic.ALWAYS_IDLE_ALPHA = 0.55f`.

- [ ] Write failing tests for clamp, boost boundary values, segment fill edges, contextual hold/fade timing, and alpha bounds.
- [ ] Implement logic and run `./gradlew test`.

## Task 3: Client config and Mod Menu screen

**Files:**
- Create: `src/main/java/com/verticamigos/companion/config/SlideHudMode.java`
- Create: `src/main/java/com/verticamigos/companion/config/CompanionConfig.java`
- Create: `src/main/java/com/verticamigos/companion/config/CompanionConfigManager.java`
- Create: `src/main/java/com/verticamigos/companion/client/ModMenuIntegration.java`
- Create: `src/main/java/com/verticamigos/companion/client/CompanionConfigScreen.java`
- Create: `src/main/resources/assets/verticamigoscompanion/lang/en_us.json`

**Interfaces:**
- `SlideHudMode { CONTEXTUAL, ALWAYS_VISIBLE, HIDDEN }` default `CONTEXTUAL`.
- `CompanionConfigManager.load()`, `get()`, `save()`, `setConfig(...)`; config path `config/verticamigos-companion.json`.
- `ModMenuIntegration implements ModMenuApi` returning Cloth Config screen factory.

- [ ] Load config in client initializer; save JSON with defaults when missing, fallback with warning on parse failure.
- [ ] Cloth Config enum dropdown for `slide.hudMode` with descriptions; saving updates runtime config and writes file.
- [ ] Keep Mod Menu/Cloth classes compile-only; metadata includes modmenu/cloth config as optional/suggested and no server requirement.

## Task 4: Slide sync mixins, HUD state, and renderer

**Files:**
- Create: `src/main/java/com/verticamigos/companion/mixin/SlideControllerMixin.java`
- Create: `src/main/java/com/verticamigos/companion/mixin/SlideClientMixin.java`
- Create: `src/main/java/com/verticamigos/companion/mixin/InGameHudMixin.java`
- Create: `src/main/java/com/verticamigos/companion/client/SlideHudState.java`
- Create: `src/main/java/com/verticamigos/companion/client/SlideStaminaHud.java`
- Create: `src/main/java/com/verticamigos/companion/client/VerticamigosCompanionClient.java`

**Interfaces:**
- `SlideControllerMixin` @Inject TAIL into `slide.core.SlideController.tickPlayer(slide.api.IPlayerAccess, slide.core.SlideState)` sets `state.debugHudRequested = true`.
- `SlideClientMixin` @Inject HEAD into Slide client payload lambda `lambda$onInitializeClient$0(Lslide/network/SlidePackets$DebugStatePayload;)V`, calls `SlideHudState.update(payload.fatigue(), payload.horizontalSpeed(), payload.active())`.
- `SlideHudState` stores latest values and exposes `hasData()`, `fatigue()`, `horizontalSpeed()`, `active()`, `reset()`.
- `SlideStaminaHud.render(DrawContext)` draws bar using `CompanionConfigManager.get().slide.hudMode` and fade state.
- `InGameHudMixin` @Inject TAIL into `InGameHud.render`, delegates to `SlideStaminaHud.render`.
- `VerticamigosCompanionClient implements ClientModInitializer`, loads config at client init.

- [ ] Implement state capture and rendering with 10 segments, mint/red/gold colors, pulsing gold marker, contextual fade and always-visible modes.
- [ ] Ensure server/client mixins are listed in correct environments in mixin config.
- [ ] Build and verify mixin refmaps/targets and run `./gradlew build`.

## Task 5: Delayed publication preparation

**Files:**
- Modify: `README.md`, vault note and packwiz metadata only when publication is allowed.

- [ ] Document rename, config, behavior, and dependencies in companion README and vault note after local verification.
- [ ] Do not push, call `gh repo rename`, create GitHub release, or update published packwiz/vault until user says publish.
- [ ] Record exact deferred publish commands (repo rename, push/tag/release v2.0.0, packwiz file replacement, vault note/link rename, vault sync) in final report.
