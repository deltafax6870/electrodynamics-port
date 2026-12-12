# Electrodynamics for Minecraft 26.1.2

[**Optimization report, benchmark data, and plots**](optimization.md) · [Reproduction and contribution guide](CONTRIBUTING.md)

An unofficial modified compatibility port of [Electrodynamics](https://github.com/aurilisdev/Electrodynamics), originally created by Sebastian Siljuholtet Johansen (aurilisdev), with skip999 and upstream contributors. See the [original downloads and attribution](licenses/UPSTREAM.md) and unchanged [license](LICENSE.txt).

## Requirements

Minecraft **26.1.2**, NeoForge **26.1.2.126 or later within 26.1.2**, Java **25**, and Voltaic **1.2.4-port26.1.2.2** are required. Install the matching client and server builds. JEI is optional at runtime.

A Java 21 toolchain is also needed by the NeoForge build pipeline. With the matching Voltaic JAR available:

```sh
./gradlew -PvoltaicJar=<path-to-voltaic.jar> build
```

The build uses JEI 29.47.0.111 from its publisher Maven repository for compilation. `-PjeiJar=<path-to-jei.jar>` supplies the same API locally; `-PwithJei` enables it in development runs. Production JARs are written to `build/libs`.

## Native port behavior

All 652 original production Java source files remain included, alongside the native adapters. Machine recipes retain immutable item/fluid templates during datapack loading and recipe synchronization. Native resource handlers preserve the authored item policies, component metadata and sided block-energy rules, with rollback handled by the actual NeoForge transaction context.

Block-entity, projectile and world-overlay renderers extract detached geometry and submit it through the native render collector. Machine screens use native GUI extraction and keyboard events. Wire tinting preserves lit-state changes. The Rotary Unifier's invalid UV ranges have been moved inside the existing texture while retaining its model geometry and UV spans/orientation.

Armor checks compare equipped items directly, avoiding temporary lists and eager item stacks during mod initialization. Item/fluid recipe templates defer mutable stack creation until gameplay. Broad game-level memory, tick and frame-rate improvements remain unmeasured.

External energy integration retains Voltaic's default `compatibility.allowExternalPowerSources=false`; enable that setting if the pack should expose item energy capabilities to external power systems. The optional Mekanism bridge parked by upstream remains parked.

## Validation

A full production build passes. The isolated dedicated-server checks load 1,369 Electrodynamics recipes and verify item energy/fluid transfers, drill upgrade modifiers, nested rollback and sided battery-box storage. The isolated native client checks resolve all 711 item definitions and 35 standalone models, create a local scene, render actual machine/projectile/world geometry and open the battery-box GUI.

```sh
./gradlew -PvoltaicJar=<path-to-voltaic.jar> -PportNativeChecks runNativeCheckServer
./gradlew -PvoltaicJar=<path-to-voltaic.jar> -PportNativeChecks runNativeCheckClient
```

These opt-in fixtures are separate from production output. They use disposable local worlds under ignored `.local` directories; the server fixture binds to loopback on an ephemeral port. The client fixture requires a display; a virtual X display works. Recorded smoke and transaction coverage does not establish exhaustive compatibility with every downstream mod, shader pack, machine layout or multiplayer setup.
