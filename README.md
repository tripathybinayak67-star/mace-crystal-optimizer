# MaceCrystal Optimizer

Client-side prediction mod for high-ping Crystal, Mace, Wind Charge, and Spear PvP on Fabric (Minecraft 26.1 – 26.4).

## Features

- **Crystal break prediction**: Removes hit End Crystals locally after validating attack damage (including Weakness checks) so follow-up placements aren't blocked by server RTT.
- **Wind Charge self-boost prediction**: Predicts close-range floor/wall Wind Charge impulses locally and reconciles against the incoming `ClientboundAddEntityMotionPacket` to avoid double boosts.
- **Spear jab crystal clear**: Clears End Crystals intersected by `piercingAttack` spear jabs immediately on the client.
- **Mace smash fall sync**: Resets local fall distance on valid Mace smash attacks for cleaner Wind Charge follow-ups.
- **Zero Fabric API lock-in**: Runs on Fabric Loader `>=0.18.0` with any Fabric API version (or without Fabric API).

## Controls & Config

- Press **F8** in-game to toggle prediction on/off (configurable via `toggleKeyCode`).
- Config file is created at `config/macecrystal.json`.

## Building

Requires Java 25:

```bash
./gradlew build
```

Output JAR is placed in `build/libs/`.
