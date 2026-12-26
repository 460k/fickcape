Flick Cape - Fabric, Minecraft 1.21.11

Build without installing anything (GitHub):
  1. Unzip. Make a new GitHub repository.
  2. Upload the CONTENTS of the flickcape folder, including the hidden .github folder.
  3. Open the Actions tab, wait for "build", download the "flickcape" artifact.
Or with Java 21 and Gradle 9.2+ installed: run "gradle build" (jar is in build/libs).

Install: put the jar (not one ending in -sources) in your mods folder with Fabric Loader.
Fabric API is not needed.

Tuning: edit config/flickcape.json, then restart the game.
