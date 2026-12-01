# SworldCraft — RunePurse

Minecraft Java 26.3 · NeoForge 26.3.0.102 · JDK 25

Mettre le JAR dans mods/ sur le client et le serveur. En solo, le dossier mods/ du client suffit.

1. `/give @s runepurse:rune_coin 5`
2. Faire un clic droit dans le vide avec la pièce en main.
3. `/money` affiche le solde, en dollars.

Chaque activation encaisse toute la pile en main et ajoute 1 $ par pièce. Le solde est enregistré avec les données du joueur dans le monde et conservé après une mort. Pour cette première version, un opérateur distribue les pièces avec /give.

Compiler sous Windows avec `./gradlew.bat build` et un JDK 25. Le JAR est produit dans build/libs/.