# CHANGELOG

---

## 26.4.1.11

- ✨ **Spike kills can now drop XP and player-only loot:** turn on the new `killsCountAsPlayerKills` setting, and mobs killed by spikes, or by landing on them, drop what they drop when a player kills them: XP, loot such as blaze rods, and sometimes the equipment they wear. It's off by default, so mob farms work as before. Gold and Diamond Spikes still never kill, whatever it's set to.
- 🐉 **Fixed the Ender Dragon breaking Obsidian Spikes:** it flew straight through them, but it can't break obsidian. Now it leaves them standing. It still breaks every other spike.
- ⚙️ The new setting is added to your config file the first time you start the game. Your other settings are kept, but on Fabric, Balm logs this as an error and keeps a copy of the old file as `simple_spikes-common.toml.bak1`.

---

## 26.4.1.10

- 🚧 **Choose mobs that walk around spikes:** datapacks and modpacks can add any mob, from Minecraft or another mod, to the new `simple_spikes:avoids_spikes` entity tag. Those mobs then walk around spikes the way pets and villagers do, even if `petsAndVillagersAvoidSpikes` is off. Use it to keep your iron golems off the spikes they guard, for example, with a gap of at least 3 blocks to walk through. It does nothing for slimes, which hop without looking. The tag is empty by default, so mobs and mob farms work as before.
- 🐛 **Fixed spikes set to 0 damage still doubling fall damage:** landing on them hurt as much as landing in a spike pit. Now it hurts as much as landing on any other block. With the default settings nothing changes.

---

## 26.4.1.9

- 🔥 **Wooden spikes are now furnace fuel:** a spike burns as long as a plank, enough for 1½ items. Like their planks, Crimson and Warped Spikes don't burn.
- 🛡️ **Choose mobs that spikes never hurt:** datapacks and modpacks can add any mob, from Minecraft or another mod, to the new `simple_spikes:immune_to_spikes` entity tag. Use it to let iron golems guard a base full of spikes, for example. The tag is empty by default, so spikes hurt the same mobs as before.
- 🐛 **Fixed spike pits hurting riders that spikes shouldn't hurt:** with `hurtPlayers`, `hurtPets` or `hurtVillagers` set to `false`, whoever landed on spikes while riding a horse or another mob still took the double fall damage. Now they take the damage of a normal fall. With the default settings nothing changes.

---

## 26.4.1.8

- 🏘️ **Fixed MineColonies citizens being treated like any other mob:** they walked straight onto spikes, and no setting kept them from getting hurt. Now they count as villagers, and so do visitors, mercenaries and villager-like mobs from other mods. `hurtVillagers` set to `false` keeps them all safe. MineColonies isn't out for this Minecraft version yet, so for now this only matters for other mods with villager-like mobs.
- 🏘️ **MineColonies citizens, visitors and mercenaries now walk around spikes,** through MineColonies' own `minecolonies:dangerousblocks` tag. That tag can't see the config, so they do this even if `petsAndVillagersAvoidSpikes` is off or spikes can't hurt them. Raiders still walk straight onto spikes. **This changes colonies where the only way somewhere leads over spikes:** citizens no longer take it.

---

## 26.4.1.7

- ⚡ **Fixed lightning not cleaning copper spikes:** it only made the particles. Now it cleans them the way it cleans copper blocks: the spike it strikes becomes like new, and some of the copper around it goes back one stage. **This changes farms where lightning strikes aged copper spikes:** the cleaned ones hit harder again. Waxed spikes stay as they are.
- 🐛 **Fixed hostile riders avoiding spikes:** the horses of a skeleton trap and the camels husks ride counted as pets, so they walked around spikes. The horses and camels hostile mobs ride now go straight onto spikes, like other hostile mobs, and `hurtPets` no longer protects them.
- 🐛 **Fixed spikes set to 0 damage still hitting:** mobs and players on them kept flashing red and making hurt sounds. Now standing on those spikes or touching them does nothing, and pets and villagers walk over them instead of around them.

---

## 26.4.1.6

- 🪚 **Cut spikes in a stonecutter:** Stone, Cobblestone, Deepslate, Blackstone and Prismarine Spikes can now be made one at a time, from 1 block each. That costs the same as crafting 3 from 3 blocks, which still works.
- 🐛 **Fixed copper spikes not taking honeycomb and axes the way copper blocks do:**
  - Dispensers can now wax them with honeycomb, so a farm can wax its own spikes.
  - Waxing and scraping now also work while you sneak.
  - With an axe in your main hand and a shield in the other, you now only scrape a spike while sneaking, so raising your shield no longer scrapes it by accident.
  - Players in adventure mode can no longer wax or scrape them.

---

## 26.4.1.5

- 🪨 **Six new spikes:**
  - **Bamboo** (½ heart), from 3 bamboo planks.
  - **Deepslate** and **Blackstone** (1 heart), from 3 cobbled deepslate or 3 blackstone.
  - **Prismarine** (1 heart, 2 when waterlogged), from 3 prismarine. It's made for drowned and guardian farms.
  - **Amethyst** (1½ hearts), from 3 amethyst shards around a block of amethyst. It chimes when it hits and glows softly, like an amethyst cluster.
  - **Obsidian** (1½ hearts), from 3 obsidian around a set of Iron Spikes. It's **blast-proof**, so creepers can't blow up your traps, and it needs a diamond pickaxe.
- 🟠 **Copper spikes now age like copper blocks:** from copper to exposed, weathered and oxidized. **Each stage hits softer:** 1½, 1¼, 1 and ¾ hearts. **This changes farms built with copper spikes:** they weaken over time unless you wax them. Servers can turn this off with `copperWeakensWithAge`.
- 🍯 **Wax copper spikes with a honeycomb** to stop them aging: use it on a placed spike, or craft a spike with a honeycomb. An axe scrapes off the wax, or one stage of age.
- 🔎 Tooltips now also show *Blast-proof* (obsidian and netherite), *Double damage when waterlogged* (prismarine) and *Weakens as it ages* (copper).
- ⚙️ The four new settings are added to your config file the first time you start the game. Your other settings are kept, but on Fabric, Balm logs this as an error and keeps a copy of the old file as `simple_spikes-common.toml.bak1`.

---

## 26.4.1.4

- 🧱 **Spikes now go on walls and ceilings.** Like a lightning rod, a spike points away from the face you place it against: up from a floor, down from a ceiling or out from a wall. Wall and ceiling spikes hurt whatever walks or jumps into their points. Standing on their back or their edge is safe.
- 💧 **Spikes can be waterlogged**, for drowned farms and anything else underwater. Place one in still water, or empty a water bucket onto it. A spike placed in flowing water stays dry, so it doesn't turn a water stream into a water source.
- 🕳️ **Spike pits:** landing on spikes that point up now deals double fall damage, like landing on pointed dripstone. Feather Falling protects from it, and it has its own death message, *"…fell onto spikes"*. Gold and diamond spikes add nothing, as they never kill, and slime spikes still take fall damage away. **This changes farms that drop mobs onto spikes from a height**: those mobs now take twice the fall damage. Servers can change the extra damage with `fallDamageMultiplier`, and 1 turns it off.
- 🗺️ Spikes already in your world load as they were: dry and pointing up.
- ⚙️ The new setting is added to your config file the first time you start the game. Your other settings are kept, but on Fabric, Balm logs this as an error and keeps a copy of the old file as `simple_spikes-common.toml.bak1`.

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