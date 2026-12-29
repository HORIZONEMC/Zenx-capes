# ZENX Capes

Fabric client mod for Minecraft Java 1.21.11, Java 21. Designed to keep the client lightweight for mobile Java launchers.

## Current implementation

- Press **V** to open the ZENX Cape Gallery.
- Choose **ZENX Cyber Glitch**, **Violet Pulse**, or **Crimson**.
- Selection is saved locally in `config/zenx-capes.properties`.
- `/zenxcapes`, `/zenxcapes gallery`, `/zenxcapes select <id>`, and `/zenxcapes off` commands.
- Procedural 64x32 cape-atlas frame generation with deterministic, tick-based animation patterns.

## Work still required

- Connect generated frames to Minecraft's player cape renderer.
- Verify all three capes in a live 1.21.11 client, including elytra and cape visibility settings.
- Add a safe multiplayer sharing design. A client-only mod cannot force vanilla clients to display custom capes; shared visibility requires compatible clients and a server-side or agreed synchronization method.
- Test performance on low-memory Android/Pojav-style devices and publish a tested release JAR.

## Build

GitHub Actions builds with Gradle 9.2.1 and Java 21. Download the `zenx-capes-1.21.11` artifact from a successful workflow run.

This project uses original ZENX artwork. It does not grant or change official Minecraft cape ownership.
