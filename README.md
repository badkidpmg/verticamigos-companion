# Verticamigos Companion

Fabric companion mod for the Verticamigos pack. It bundles small fixes and quality-of-life additions for mods used by the pack.

Formerly named **WindCharge Reset Velocity Fix**. The mod id changed from `windchargeresetfix` to `verticamigoscompanion`; the WindCharge Reset fix is still included.

## Features

### WindCharge Reset velocity sync

WindCharge Reset applies its artificial velocity with `ServerPlayerEntity#addVelocity`, which only marks the entity as velocity-dirty. The entity tracker sends dirty velocity only for tracked players, so the player who triggered the reset often does not receive the upward velocity on the client.

This mod mixes into `WindChargeResetFabric#applyArtificialVelocity` and sets `Entity#velocityModified = true` after the velocity is applied. Vanilla then sends the velocity update to the owning player's connection as well, so the reset is applied on the client immediately.

Keep using `config/windchargereset.json` to tune the reset. Default values work fine; the only WindCharge Reset change this mod makes is fixing the client sync.

### Slide stamina HUD

Slide 1.0.5 tracks a hidden fatigue value from 0 to 100. This companion shows it as stamina (`100 - fatigue`) using a compact continuous-feeling gauge centered above the vanilla status bars, with a small stamina-bolt icon and subtle 10-point notches:

- The real fill snaps to the current stamina; a pale drain trail holds briefly and catches up, making slide costs readable at a glance.
- Fill is mint green above 50, amber from 20 to 50, and red below 20 with a low-stamina pulse.
- A normal slide drains 2 chunks; a boosted slide drains 4.
- When fatigue is 0 and horizontal speed is at least 3.0, the next slide will be boosted. The bar turns gold with a moving shimmer, a pulsing star, and a glowing icon only when that boost will actually trigger.
- Reaching full stamina gives a short recovery flash.
- The HUD reuses Slide's existing debug-state payload. The HUD itself adds no network protocol and only forces Slide's debug sync so the HUD gets exact values each tick.

### Slide sounds

- Sliding suppresses vanilla footstep sounds for sliding players.
- A looping vanilla Breeze slide sound plays for every sliding player with companion installed, with pitch and volume scaling with slide speed.
- Starting a boosted slide plays a custom springy bounce sound that nearby players with companion installed hear too.
- A successful slidejump kicks up surface block dust and soft white cloud puffs for nearby players.
- Slide jumps keep sprint active if you were sprinting when the slide started, with a brief grace window so Slide's pose and collision cannot cancel it.

### Air Puffers quieter sounds

- Air Puffers custom sounds (idle, charge, hurt) play at 65% of their normal volume for players with companion installed.
- Natural Air Puffers spawn weight is reduced to 10% of its original value (60 to 6) so they are much rarer.

### Gouge wallkick sprint

- A successful Gouge wallkick makes you sprint for 2 seconds (40 ticks), even without holding the sprint key.
- Starting a slide during the temporary sprint window does not cancel the sprint, and slide jumps restore the temporary sprint for 1 second (20 ticks).

### Glider dive

- While gliding, holding the sprint key and looking down more than 15° turns descent into forward speed.
- Diving waits 0.6 seconds after deployment for the opening animation, then ramps up and releases gradually over about 1.7 seconds.
- Extra speed fades back to normal glide speed after leveling out or releasing sprint; updrafts and elytra/creative flight are unaffected.
- The player pose tilts and tucks arms/legs with vertical descent speed so the body matches the dive.
- In first person, the camera follows the animated head position without changing aim pitch.
- Small cloud trail particles stream from both glider wing sides during the dive.

### Fish 'N' Ships sailboat turning fix

Fish 'N' Ships 1.1.2 adds its sail thrust on both sides. On the server that leaves the boat with 0.03 forward velocity after the base boat zeroes it; while turning, the entity tracker sees the changing velocity vector and sends it to clients every 10 ticks. The client applies the velocity update to the locally controlled sailboat, overwriting its real velocity and making it periodically nearly stop.

This companion skips the server-side sail thrust so server velocity stays zero like vanilla boats. The client-side sail physics is unchanged and working.

### MapStitch death pin

- Dying automatically adds a red `Death` pin at the death location in MapStitch, without consuming an atlas pin.

### Mino++ default table rules and rendering

- Newly placed Mino++ tables use Mino++'s default rules with Wild +4 Free Use enabled.
- Existing tables keep their saved rules; the other six rule toggles keep Mino++'s defaults.
- Adds `minopp:mino_table` to MoreCulling's `#moreculling:dont_cull` block tag, so faces beneath the table are not culled into an x-ray hole.

## Configuration

Configure through **Mod Menu** with Cloth Config. The config file is `config/verticamigos-companion.json`:

```json
{
  "slide": {
    "hudMode": "contextual"
  }
}
```

`slide.hudMode` options:

- `contextual` (default): visible while sliding, while stamina is below 100, or for 2 seconds after the last slide even when a boosted slide is ready. Holds for 0.75s, then fades over 0.5s.
- `always_visible`: always shows the bar. Dimmed when full and idle, full opacity while relevant.
- `hidden`: turns the Slide HUD off.

The HUD is client-side only. Mod Menu and Cloth Config are optional client dependencies; the pack already includes both.

## Requirements

- Minecraft 1.21.1
- Fabric Loader 0.18.0 or newer
- Java 21
- [WindCharge Reset](https://modrinth.com/mod/windcharge-reset) (for the velocity sync fix)
- [Slide!](https://modrinth.com/mod/slide) 1.0.5+1.21.1 (for the stamina HUD)
- [Crouch Cushion](https://modrinth.com/mod/crouch-cushion) (for landing feedback)
- [Gouge](https://modrinth.com/mod/gouge) 1.8.5 (for wallkick sprint)
- [Gliders](https://modrinth.com/mod/gliders) 1.1.8 (for glider diving)
- [Fish 'N' Ships](https://modrinth.com/mod/fish-n-ships) 1.1.2 (for the sailboat turning fix)
- [MapStitch](https://modrinth.com/mod/mapstitch) 1.3.2+1.21.1 (for death pins)
- [Mino++](https://modrinth.com/mod/minopp) 1.5.0+1.21.1 (for default table rules)
- [Fabric API](https://modrinth.com/mod/fabric-api) (for wallkick sprint sync)
- [Mod Menu](https://modrinth.com/mod/modmenu) and [Cloth Config](https://modrinth.com/mod/cloth-config) (for the config screen)

### Crouch Cushion feedback

- When Crouch Cushion actually reduces fall damage, companion plays a soft custom cushion thump with slight pitch variation.
- The cushioned landing kicks up a small surface dust puff and a precise ring of small pale dust particles around your feet.
- Sound and particles are triggered server-side, so nearby players hear and see them too.

## Versioning

Releases use `2.MINOR.PATCH`: minor versions (`2.1.0`, `2.2.0`) add support for a new mod, while patch versions fix existing behavior.

## Build

```bash
./gradlew build
```

The remapped mod jar is written to `build/libs/verticamigos-companion-2.5.0-test.jar`. Unit tests cover the HUD logic, sound scaling, Air Puffers volume and spawn weight scaling, feedback states, Crouch Cushion reduction math, Glider dive logic, and Mino++ default rules.

## Compatibility

The WindCharge Reset mixin targets the private method `applyArtificialVelocity` in `com.windchargereset.fabric.WindChargeResetFabric` in the 1.21.1 Fabric build of WindCharge Reset 2.0. The Slide mixins target Slide 1.0.5+1.21.1. The Crouch Cushion feedback hook mirrors Crouch Cushion 1.0.0's `LivingEntity#damage` condition. The Gouge sprint hook targets `wallKick` in Gouge 1.8.5's `net.gouge.physics.ClimbMoves`. The Air Puffers volume hook redirects `SoundInstance#getVolume` inside vanilla `SoundSystem` for sound IDs in the `air_puffers` namespace. The Mino++ hook sets table rules after `BlockEntityMinoTable` construction in MinOpp 1.5.0+1.21.1. The companion also adds `minopp:mino_table` to MoreCulling's `#moreculling:dont_cull` tag to stop faces beneath the table from being culled. The Fish 'N' Ships hook skips `moveWithSailDown` on the server in Fish 'N' Ships 1.1.2's `SailboatEntity`, preventing server velocity packets from overwriting the client sailboat's speed while turning. If any mod changes those internals in a future version, its mixin or tag may need an update.
