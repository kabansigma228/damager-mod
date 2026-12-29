# Damager (Fabric)

Fabric mod project for Minecraft 1.21.11.

## Build
GitHub Actions builds the mod automatically on every push.
Open **Actions → Build mod → latest run → Artifacts** and download `damager-mod`.

## Important implementation notes
- One-slot block entity inventory.
- Screen handler with a single sword slot.
- Attacks living entities in a 1-block radius.
- Attack cadence is implemented with a 12/13-tick accumulator (average 12.5 ticks = 0.625 s).
- Uses vanilla player-attack damage/enchantment logic through a server-side fake-player-style attack adapter.

The attack adapter is intentionally isolated: exact vanilla attack internals can change between Minecraft versions. Review/test it against the exact Fabric API and Yarn mappings resolved by Gradle before publishing.
