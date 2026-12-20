Player Tracker RTP Filter — Minecraft 1.21.4 / Fabric
SOURCE PROJECT — not a compiled JAR.

Right Shift toggles HUD. It lists only client-visible player entities at least 1000 blocks from YOUR current position, showing name, main/off hand and armor.

Important: this is a distance filter, not a true spawn/RTP detector. It uses your current position because spawn coordinates and sector borders are unknown. It cannot discover distant players whose entities/equipment are not sent by the server. No teleport feature. It does not create 1000-chunk render distance.

Build with JDK 21 and Gradle; run `gradle build`. Output JAR is in build/libs. Fabric API for 1.21.4 is required.
