# CHANGELOG

---

## 26.4.1.3

- 💎 **Netherite Spikes are now a smithing upgrade**, like netherite tools and armor: Diamond Spikes, a Netherite Upgrade Smithing Template and a netherite ingot make 1 Netherite Spike. The old recipe, 1 netherite ingot on 3 Diamond Spikes for 3 Netherite Spikes, is gone, so Netherite Spikes now cost far more.
- 🐕 Pets and villagers now walk around spikes instead of over them, as they do with cactus and sweet berry bushes. Other mobs, hostile ones included, walk exactly as before, so mob farms keep working. Servers can turn this off with `petsAndVillagersAvoidSpikes`.
- 🔎 Spike tooltips now show the damage per hit, and *Never kills*, *Ignores armor* or *Bouncy* where it applies.
- ⚙️ Added a config: damage per hit for each material, whether spikes hurt players, pets and villagers, and whether sneaking protects you, as it does on magma blocks. The defaults keep spikes working as before. Edit it in the mod's config screen or in `config/simple_spikes-common.toml` (Fabric) or `config/simple_spikes-local.toml` (NeoForge). On a server, the server's settings apply to everyone, and tooltips show the server's damage.

---

## 26.4.1.2

- 🔊 Spikes now prick like a sweet berry bush: players hear the berry-bush hurt sound when a spike hits them. Mobs keep their own hurt sounds.
- 💬 Reworded two death messages for players killed while fleeing a mob: *"…stepped on spikes while trying to escape …"* and *"…was pierced by a spike while trying to escape …"*.
- 📖 Spike recipes now show up in the recipe book as soon as you pick up one of their ingredients.
- 🗂️ The creative tab now lists spikes from weakest to strongest: the wooden spikes, then stone, copper, iron, gold, diamond, netherite and slime.
- 🏷️ Added the `simple_spikes:spikes` block and item tags, so datapacks and other mods can find every spike.
- 🧹 Behind the scenes: all spikes now share one block class, and their models, recipes, loot tables, tool tags and names are generated from one list, with a test that fails the build if a spike is missing any of them. Addons that used the old per-material spike classes should switch to `SpikeBlock` or the new tag.

---

## 26.4.1.1

- ⬆️ Updated to Minecraft 26.4.1 (requires Java 25). Uses the same Balm as 26.4.
- ⏸️ Still no Forge build until Balm's Forge support can register blocks again. Fabric and NeoForge are available.

---

## 26.4.0.2

- 🐛 Fixed **Cobblestone Spikes** having no recipe and dropping nothing when mined. They're crafted like Stone Spikes, from 3 cobblestone.
- 🐛 Fixed spikes knocking mobs around: every hit made the mob hop and pushed it in a random direction, so mobs bounced off spike floors.
- 🐛 Fixed **Gold** and **Diamond Spikes** hitting a mob that's already down to ½ heart, which kept it flashing red and making hurt sounds.
- 🐛 Fixed **Netherite Spikes** burning up in lava as an item.
- 🐛 Each wooden spike now takes after its own planks: it shows its wood's color on maps, Cherry, Crimson and Warped Spikes make their wood's sounds, and Crimson and Warped Spikes no longer catch fire from lava.
- 🔥 Overworld wooden spikes now burn, like planks.
- 🐛 The tips of the spikes can now be targeted: aiming at them no longer selects the block behind.
- 🐛 Explosions no longer drop every spike they destroy, matching vanilla blocks.
- 🧹 Removed a leftover config file option, a broken Discord link in Mod Menu and other leftovers from the mod template.

---

## 26.4.0.1

- ⬆️ Updated to Minecraft 26.4 and Balm 26.4 (requires Java 25).
- 🐛 Fixed recipes, loot tables and mining tool tags not loading.
- ⏸️ No Forge build for this version until Balm's Forge support can register blocks again. Fabric and NeoForge are available.

---

## 21.5.0

- ⬆️ Updated to Minecraft 1.21.5.
- ➕ Added Balm as a required dependency.
- 🌐 Added multi-loader support for Fabric, Forge, and NeoForge.

---

- ➕ Introduced **Cherry Spikes** block.
- ➕ Introduced **Pale Oak Spikes** block.
- ➕ Introduced **Cobblestone Spikes** block.
- 🐛 Corrected discolored pixels in the **Crimson Spikes** item texture.
- 🐛 Restored proper axe-mining speed for all wooden spike variants.