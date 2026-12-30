# Local Mob Cap

Server-side NeoForge 1.21.1 mod. Java 21.

At server startup it scans the entity type registry and writes every registered non-MISC entity type to `config/localmobcap.json`. Each entry is a per-dimension cap for loaded `Mob` entities of that exact type. New entity types are appended automatically on the next server start.

- `70` = default maximum
- `0` = block all new entities of this type
- `-1` = unlimited

Edit the JSON while the server is stopped, then restart. Existing mobs above a newly lowered limit are not removed; additional joins are blocked until the loaded count falls below the limit.

The counter is per dimension and counts currently loaded mobs, not entities in unloaded chunks. It does not kill or despawn existing mobs.

Build with JDK 21: `gradle build` (or add the Gradle wrapper from the official NeoForge 1.21.1 MDK). Output: `build/libs/localmobcap-1.0.0.jar`.
