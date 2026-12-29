# Changelog

# 1.5
## Big Config Changes
- Renamed and split the main config file `soulsweapons.json` into more files for more clarity and easier navigation
    - Everything is in the `soulsweapons` folder
    - `weapon_config.json` contains lines for weapon stats & abilities, disabling of use and recipes and so on regarding weapons and some items, it will still act as "the main" config file so i.e shield parry and chungus tonic lines will still be here
    - `armor_config.json` contains lines for armor items instead
    - `gun_config.json` contains lines for gun items and silver bullets
    - `enchantment_config.json` contains lines for enchantments, even for guns and weapons (even though most enchant stuff is handled by datapacks in 1.21.1 and up)
    - `entity_stats_config.json` will contain config lines for entity stats values such as frost/bleed/posture buildup, damage, reduction, max values, etc.
    - Renamed `soulsweapons_boss_config.json` into `entity_config`, it will now contain all entity related config lines (excluding entity stats such as frost/bleed buildup), moved the rest of entity related config lines (such as spawnweight, can chungus barter, etc.) from the previous main config to this one
    - Added `returning_knight_config.json` which holds all lines regarding the Returning Knight boss fight
      - Other bosses still have lines in entity config, but future updates will also add configs for the specific bosses just like here for Returning Knight
    - `client_config` still holds client related lines like turning huds on and off
    - `chungus_tonic_whitelist` still holds the list of entities the Chungus Tonic may turn other entities into

## Updated dependencies
- Ranged Weapon API requirement has gone from version 2.1.1 -> 3.0.0
- Fabric loader version has gone from 0.16.14 -> 0.19.5

## Additions
- Added the Large Sword of Moonlight (from Demon's Souls)
    - It deals purely magic damage, therefore bypassing regular armor
    - Attacks will go through shields
    - Deal bonus damage against undead mobs
    - Attacks apply Magic Frailty, a new effect that increases the magic damage taken for the entity that has it
    - Use to block just like a shield, additionally reduce magic damage taken while blocking by 80%
- Added the Dragon-Hunter's Great Katana (from Elden Ring: Shadow of the Erdtree)
    - Being a great katana the attack speed is lower than a traditional one with it being 1.2
    - Will apply bleed
    - Great katanas have a unique moveset with Better Combat based on the moveset in Elden Ring
    - Deal increased damage against dragon mobs
    - Use to slice the air, shooting out a wave that goes through walls, particles left behind by the slash explode after a short delay
- Added system for Oriented Bounding Boxes (rotatable hitboxes) for future boss and weapon attacks
    - More of a technical addition that should make boss attacks more accurate and interesting
    - Can be seen by pressing F3 + B for those bosses that have it like Returning Knight

## Changes
### Weapons
- Dragonbane bonus damage against dragons per level 5 -> 6
- Reworked the Forlorn Scythe
    - It now shoots Night Skulls instead of Wither Skulls, with the amount increased by 2 for every 3rd level (will shoot 3 at lvl 3-5, 5 at lvl 6 but config needs to be changed for that since max level is 5)
    - Every 3rd shot makes the middle skull charged
    - Night Skulls always despawn after 30 ticks
    - Explosions no longer destroy blocks, this can be enabled in the config again
    - Explosion power increased from 1 to 2, charged skulls have 3
    - Charged skulls also leave behind a cloud of Decay, but it will not affect the user or teammates of the user
    - Night Skulls have no drag unlike the Wither Skulls, therefore using it while other skulls are in the air will **no longer** detonate those previous skulls
    - Config lines have been renamed to include night_skull instead of wither_skull, lines for damage and velocity has also been added

### Bosses
- Tripled the range for Day Stalker and Night Prowler melee attacks to trigger (only trigger, not the range to deal damage)
- Old Champion's Remains has a new Battle Cry sound
- Bosses that previously reduced their cooldowns or increased attributes due to nearby attacking mobs now only increase based on players that has damaged the boss during the fight
  - This means if your friend attacks the boss once and then leaves or dies, the fight will still be harder as if your friend was in the fight constantly
- Bosses now preserve phase transitions across loading
  - This means that if you die to the boss that is in phase 2, quit the world or just deload it in any way, it will no longer revert back to phase 1
- Bosses now heal when idle and there are no players within 48 blocks after a short delay
  - They will still calculate how much healing they would receive when not loaded, so upon loading them they will heal that amount again
  - This functionality and values can be changed in config, naturally
- Night Prowler's Night Skulls during the Eclipse attack now shoot charged skulls every 3rd wave, only these will spawn clouds of Decay and will deal more damage
  - Damage is 10 for regular, 14 for charged
  - Explosion power is 2 for regular, 4 for charged
  - Duration increased from 4 to 5 seconds of the cloud
  - Added config line `night_prowler_eclipse_skulls_destroy_blocks` to `soulsweapons_boss_config.json` which is true by default
  - Added config lines for changing amount of waves before skulls are charged, damage and explosion power
- Bosses with phase 2 now preserve this phase even when quitting out or if all players died instead of reverting to phase 1
- Reworked the Returning Knight boss fight
    - All config lines are now in `returning_knight_config.json`
      - All lines no longer start with `returning_knigh_` since they are in that file and no longer needs specification
    - To summon the boss you now need to use 4 Lost Souls on the Old Moon Altar, which now only spawns particles when lost souls are loaded in it, the 4th one will spawn the boss
    - The boss can now jump up blocks
    - Improved the reflection of projectiles
        - The owner of the reflected projectile will NOT be set to the boss so that weird interactions with for example tridents will be avoided
    - Added config lines for each attack with damage, weight (chance, more likely to happen the bigger the number), cooldowns, etc.
        - Attacks with special cooldown above 0 will become special abilities and will only trigger if the special cooldown is also done along with regular attack cooldown, i.e Eruption and Children of the Grave are both special attacks by default so only one of them happen before setting the special cooldown, making both attacks rarer after each-other
    - Added a config line to change the animation speed of the boss
        - All attacks should match the new animation speed, such as hitbox/damage timings, and death & spawn timers
    - First time aggro will always trigger Children of the Grave attack
    - Attacks that spawn eruptions or pillars will spawn a warning particle "!" to indicate that the attack is coming here
      - Can be disabled in `entity_config.json` with the line `can_bosses_spawn_warning_particles` as it will be used when reworking future bosses too
    - The boss is more prone to picking ranged attacks if you are far enough away to make it not be able to do melee attacks
    - The boss will finish the current attack its performing even if the target is lost in some way, like hiding behind walls, dying, quitting or switching between gamemodes
      - This will apply to future bosses too when they are reworked, but only applies to Returning Knight for now
    - The boss will stop chasing if the target is close enough
    - Implemented Oriented Bounding Boxes for Returning Knight attacks where applicable
    - Obliterate attack:
        - Now has a rotatable hitbox which should make the attack more accurate and land exactly where the mace currently is, no more inconsistent attacks where the attack lands behind the boss!
        - This means that the attack won't land just on the selected target, the hitbox will run along the whole mace as it travels to the ground
        - The attack now also destroys all blocks in the maces path (can be disabled in config with the line `EntityConfig.can_bosses_break_blocks` or setting gamerule mob griefing to false)
        - The attack will adjust its hitbox to max 2 blocks downwards if the target is under the boss
    - Eruption attack:
        - Now properly only warns entities within range of the attack with the door breaking sound
    - Mace of Spades (3 New attacks):
        - Now has a rotatable hitbox just like Obliterate, making the attack more accurate and dodgeable
        - The Obliterate parts of the attack (not the swipes) can also summon Remnants upon killing mobs with it
        - Added 3 new variations of the attack and changed the first one slightly:
            - Mace of Spades 1: Original
                - Adjusted the animation slightly to aim more downwards with the swing
                - Damage for the Obliterate part of the attack increased 25 -> 30
            - Mace of Spades 2: Left-and-right
                - One-handed swipes to the left and right before an Obliterate smash
            - Mace of Spades 3: Swipes only
                - One-handed swipes left and right, then two hands to the left again, following up with a more charged swipe back to the right that also knocks targets hit up and slows them
            - Mace of Spades 4: Spin-and-thrust
                - One-handed swipe to the left, then spins 360 degrees swiftly around himself before thrusting forwards, knocking targets hit back and crippling them
    - Seismic Wave (New attack):
        - Grinds Nightfall along the ground, spawning a wide wave of delayed eruptions down the targets path relative to the boss, then when the boss slams the mace into the ground the eruptions explode
    - Added a Phase 2 with completely new attacks:
      - Obliterate (Shadow Mace):
        - The mace of the shadow also lands after a brief delay, having its own hitbox along with summoning dark pillars outward in a circle upon colliding with the ground
      - Obliterate (Fakeout):
        - Charges up the mace a bit longer while the shadow prepares for a long spin attack
        - The knight obliterates the ground, quickly following up with another obliterate right after
        - The shadow spins the mace around while shooting Shadow Orbs while the knight obliterates away
      - Mace of Spades 1 (Original):
        - The shadow's mace follows the same path of the main mace after a delay, having its own hitbox
        - Smash attack also summons dark pillars out in a circle
      - Mace of Spades 2 (Left-and-right):
        - The shadow's mace follows the same path of the main mace after a delay, having its own hitbox
        - Smash attack also summons dark pillars out in a plus shape (+)
      - Mace of Spades 3 (Swipes + Spin):
        - The main mace follows the original Mace of Spades 3 attack, doing swipes back and forth with a charged at the end
        - The shadow mace does the Mace of Spades 4 path, doing the spin and ending with the thrust
        - The spin also shoots out Shadow Orbs from the mace
      - Children of the Grave + Eruption:
        - The knight charges up Eruption like before by tapping the mace into the ground 2 times, while the shadow charges up the Children of the Grave summon attack
        - At the end of the Eruption tapping, both the shadow and the knight trigger at the same time
        - 4 Powerful Elite Remnants are then summoned around, with tons of eruptions spawning around with a slight delay
          - These Remnants are favored by the knight, wielding Elite Soul Ingot Helmets as well as the rest of the Soul Ingot armor set
          - They will back-off to try to eat a golden apple if they are close to dying, then re-enter to fight
            - Since Remnants are undead, Regeneration has no effect on them, they will instantly heal 50% of their max health instead when done eating
            - Cooldown for healing is 300 ticks, which is 15 seconds, this can be changed in the config
          - They will not take damage from the knight and shadow's attacks
          - They have increased health and base damage compared to regular Remnants
          - The boss will only do this ability if no Elite Remnant is alive and tied to the boss
        - This attack will go on a separate cooldown after the last Elite Remnant is killed for 300 ticks so that the boss doesn't instantly summon new ones right after you finish off the last
      - Dark Circle (Unbreakable + Blinding Reflection):
        - The knight slams his chest, preparing to slam the ground
        - The shadow does a ritual with its mace, spawning Darkness Orbs in a circle many blocks away
        - Upon the slam of the knight, all nearby entities hit are affected with Slowness and Darkness, and the Darkness Orbs charge inward towards the knight
        - Mobs hit by the shadow orbs while having the Darkness effect take increased damage, turning the darkness into Blindness, those that didn't have it are affected with Darkness instead
      - Bullet Hell:
        - At 50% health, the boss will enter an invulnerable state, shooting Darkness Orbs continuously and periodically summoning shadow pillars around itself in a star shape (*) where the pillars follow the arms out

## Bugfixes
- Fixed a bug preventing Night Prowler from using the Trinity attack
- Fixed a bug causing Edges of Night swords to have much smaller hitbox than intended
- Fixed a crash due to item stacks not being set on some projectiles and entities like the "death spirals" that Night Prowler spawns
- Fixed a bug where Night Shade copies would still display the death-light when they weren't supposed to, and they (the copies) would not kill themselves if the real one died
- Bosses now ignore camera frustum culling so that geckolib animations are more synced, this means bosses are rendered even when not looking at them, so the fights might be slightly more costly performance wise
- Frost Giants' AOE smash attack no longer damages teammates
- Fixed crash due to Withered Wabbajack projectile trying to use particles from other mods which the game didn't like
- Fixed crash due to Withered Tall Flowers trying to turn into other tall flowers from other mods that didn't have a "second block part" which the withered tall flower assumed
- Fixed issues where the withered ground would break tall grass and flowers instead of replacing them properly, making a loud breaking noise and possibly duplicating the flowers
- Bosses with phase 2 transitions now properly resume them if interrupted due to deloading like player dies or quits the world
- Fixed a bug where Fallen Icons reflected projectiles (from the Unbreakable attack in phase 2 which summons an "Absorbed projectiles orb" above the target that shoots reflected projectiles after Fallen Icon stores them) would not despawn
  - Added a safeguard timer at 100 ticks
  - Improved the copying of the projectile, now copies its actual NBT data
---------------
# 1.4.11
- Fixed an exploit allowing unauthorized damage to entities anywhere in the world
  - Thanks to Or Sahar for responsibly reporting this issue

# 1.4.8
- Fixed crash on servers with some other forge mods (if using Sinytra connector)
- Fixed bug causing Excalibur to shoot the user

# 1.4.7
- Fixed a bug preventing some mods' custom tooltip to show on items

# 1.4.6 (Only 1.20.1)
- Fixed shield parries not working visually

# 1.4.5 (Only Forge 1.20.1)
- Fixed crash due to Ranged Weapon API forge patch not being properly builtin as intended (Forge only)

# 1.4.4
- Fixed a bug causing Returning Knight and Fallen Icon to destroy indestructible blocks around them
- Fixed an issue with ability system and mixins regarding compatability with other mods if using Sinytra Connector

# 1.4.3
- Fixed bug causing explosions spawned by Silver Bullets with Explosive Rounds enchant to kill items, inspired by vao211's pull request
    - Due to this, Explosive Rounds can no longer destroy blocks (config line for it has been removed), make issues about it on github if you want it back
- Fixed a bug causing Silver Bullets that bypass invulnerability frames to trigger Posture Break damage

# 1.4.2
- Fixed bug causing Galeforce Cloudburst to target oneself
- Fixed a bug causing the game to crash due to item stacks not being set properly
- Fixed a bug causing the game to crash when two players attacked one-another with Aftershock and Infectious abilities on their armor causing the abilities to infinitely trigger eachother recursively
- Upgrading weapons with negative limitation abilities (such as Sealed Potential on Holy Moonlight Greatsword) to level 5 removes the limitation, this is the case for:
    - Holy Moonlight Greatsword
    - Bluemoon Greatsword
    - Dark Moon Greatsword
    - Master Sword
    - Added config lines to change this level cap for this removal to trigger
- Gatling Gun bullets now bypasses invulnerability frames
    - Added config lines for all the guns to toggle this
    - Phantom Trace bullets does not go through invulnerability frames
- Blunderbuss bullets now also bypass invulnerability frames
    - Phantom Trace bullets does not go through invulnerability frames
    - Reduced damage and increased cooldown since more bullets can now hit the same target
        - Damage per bullet: 13 -> 8
        - Damage per bullet per level: 3.5 -> 2.0
        - Bonus bullets shot per level: 0.8 -> 0.4
        - Minimum cooldown: 20 -> 50
        - Cooldown: 80 -> 200
        - Bullets needed: 2 -> 3
        - Bullets needed with infinity: 2 -> 3
- Adjusted damage per level for Hunter Pistol: 2.5 -> 3.0
- Adjusted damage per level for Hunter Cannon: 6.0 -> 9.0

# 1.4.1
- REI now properly cycles the twinkling titanite upgrade recipe output instead of having one fixed item as the result when previewing the recipe
- Reduced the permafrost amplifier Rime Spectre would apply, added addition to the frost bar instead
- Fixed a bug making returning projectiles (like Leviathan Axe and Mjølnir) despawn after 1200 ticks instead of returning to the user
- Fixed mobs randomly spinning while pathfinding
- Fixed bugs with ability items preventing vanilla use even if the item had no ability overriding the default use
- Fixed a bug preventing the user from reducing posture, bleed and frost buildup if the resistances were high enough
- Fixed a bug preventing Darkmoon Greatsword from being used
- Fixed a bug preventing Moonveil from being used while standing
- Fixed a bug preventing items from being consumed when used on Blackstone Pedestal to summon bosses
  - Added config lines in the boss config to enable/disable the consumption of the item
- Fixed a bug preventing Day Stalker from spawning flames during the "Decimate" attack in phase 2
- Day Stalker and Night Prowler can no longer move during phase transition

# 1.4
Most of this update has been refactoring the code so that any weapon in the future can have any ability if compatible. This is in preparation for a system
kind of like "Ashes of War" from Elden Ring, where you can add the abilities you want to different weapons (if compatible). 
This also means there might be new bugs with certain weapons I failed to catch, so do report them if you find any.
Due to this restructuring, there aren't that many new additions compared to older big updates, except for the new upgrading system I hope you'll enjoy!

### Additions
- Added Sword of the Nightlord
  - Switching to this weapon makes it apply a random on-hit effect post hit: bleed, poison, chain lightning, wither, permafrost, fire, cripple (slow & weakness & mining fatigue), magic damage, and lastly blight & decay
  - Attacking targets having either one of these effects deals bonus damage
  - Switching to this weapon gives you the Potency effect, making certain weapons (like this one) deal bonus damage for a few seconds
- Added Frost Buildup mechanic & entity stats
  - Leviathan Axe, Dark Moon Greatsword, Sword of the Nightlord (given right ability) and Frostmourne all apply Frost Buildup
  - Permafrost effect applies gradual Frost
  - At max Frost, Icicle AOE Explosion is triggered, damaging the main entity and others around it. Instead of the buildup being set to 0, it enters a cooldown state, gradually reducing the buildup from the max amount and where additional buildup added during cooldown is ignored
  - ```max_frost_buildup```, ```frost_buildup_resistance``` and ```frost_damage_resistance``` have been added as options in the ```entitystats``` file
- Changed Permafrost effect slightly
  - Taking fire damage now removes Permafrost effect
  - Permafrost icicle explosion now damages nearby players too (not the main inflicter), and will no longer target allies of the inflicter
  - Increased the icicle explosion spread range slightly
- Added a new upgrading system with the Smithing Table
  - A new item Twinkling Titanite has been added, use it to upgrade items' stats, like damage and attack speed for melee and ranged weapons, or armor values for armor
  - These bonuses are added as recipes with the type `"soulsweapons:smithing_item_upgrade"`, therefore making it possible to create own stat files for specific items or overwrite old ones
  - Items can be upgraded max 5 times, but can be changed in config
  - Added REI compatability for this system too
  - The bonuses depend on the item, for example bows and crossbows get ranged damage and draw speed, mining tools get mining efficiency and attack damage, armor gains armor and armor toughness, and so on... (default is just damage and attack speed for other items)
  - Weapons will now have ability damage, cooldowns, etc. scale off of "Upgrade Level" instead of enchants, therefore, config lines previously dictating what enchants made the weapons scale have been removed and replaced with _per_level instead
  - Many weapons have new bonuses based on the upgrade level, such as:
    - Moonlight Greatsword (and pure variant) shoot more projectiles based on upgrade level (3-7), and so does Bluemoon and the Master Sword
    - Holy Moonlight Greatsword have more pillars summoned based on level
    - Guns now gain infinity at upgrade level above 2
    - and more!
- Daggers now deal increased damage when performing the Posture Break critical hit, currently only Mehrunes Razor does this with 100% increase
- Soul Reaper summons get bonus health and attack damage based on the soul amount up to a max amount, can be changed in config
  - Soulmass' beam attack and sacrifice AOE explosion now scale off of generic attack damage attribute (which is increased by Soul Reaper)
- Overhauled the ability system on the legendary weapons. Also moved away from off-hand ability triggers since Better Combat doesn't allow off-handing heavy weapons. Many abilities have therefore changed to be either triggered when sneaking or with the keybind ability trigger
- Dragon Staff and Whirligig Sawblade has reduced cooldown based on the time used
- Veil of Fire effect no longer sets the user on fire (since it was kinda irritating to have constant fire on the HUD)
- Moved all boss config lines over to a new config file named `soulsweapons_boss_config.json`
- Added the Soul of Cinder status effect, another version of Strength that is only granted when the player is on fire, right now only through Guinsoo's Rageblade
- Lich Bane now always deal the bonus magic damage, regardless of % health left
- Changed Cape of Chaos
  - Ability keybind toggles whether the ground should be withered or not
  - The wither effect no longer applies to allies of the user
  - Removed config line chaos_cape_wither_ground in favor of the "disable use" one for the item
- Kraken Slayer Crossbow no longer scales off of Quick Charge due to the new upgrade system
- Enabled crafting for the Kraken Slayer Bow
- Added Echo effect, damage taken with it is saved then done back upon removal of it (damage is not applied if removed via commands or other abilities like via the Skofnung Stone)
- Added Resonance ability to Lich Bane, apply Echo effect post hit as long as the entity neither has it from before and the item is not on cooldown
- Added compatability with Soul Fire'd mod, Blazing Blade ability now scales off of Soul Fire Aspect and applies Soul Fire if the weapon has the enchantment

### Bugfixes
- Fixed a bug causing the posture loss, bleed and frost ui bars to overflow
- Fixed a bug causing weapons with dynamically changing attack damage and speed (i.e. Draugr during nightime, Mjølnir when raining, etc.) to have other attributes removed (like range from Better Combat)
- Fixed a bug causing Mehrunes Razor to deal less bonus missing health damage
- Fixed bugs preventing Rime Spectre from taking magic damage
- Rime Spectre emerges from the ground when not attacking anything
- Fixed bug preventing mobs from having the Decay effect
- Fixed a bug causing config line for projectile immunity for some bosses to not recognize full namespace
  - It now recognizes tags, full and only part of namespaces, such as "#minecraft:arrows" for tags and regular namespaces like "soulsweapons:moonlight_projectile" and "moonlight_projectile" will work

# 1.3.2
- Fixed bug preventing mobs from dropping items

# 1.3.1 - 1.21.1 Specific changes
- Entity groups have been changed to be tags, therefore config lines such as ```decaying_king_group_type = "UNDEAD"``` have been removed.
  - If you want to make a boss a different group, make a tag for that group and add the boss to it
  - The same goes for if you want to remove a boss from a tag, simply add a "remove" list like how there exists one for "values"
- Config lines determining whether bosses are undead or not have been renamed to ```_has_inverted_heal_and_harm``` for clarity as that is the effect in game the line had
- Config lines regarding max velocity of projectiles shot out of bows and crossbows have been changed to ```_bonus_velocity``` and their values have been changed due to this, config reset is advised
- Updated config values referring to Sweeping Edge enchant boosting damage or reducing cooldowns due to mojang changing the id from ```sweeping``` to ```sweeping_edge```, delete of the config and relaunch to create a new one is recommended
- Due to enchantments being datapacks, some config lines regarding enchants have been changed:
  - Lines for enchant levels have been removed
  - Lines for disabling enchants only disable the functionality of the enchants, they can still be acquired despite not working

## 1.3.1
- Fixed a bug preventing Chungus Potions from being crafted
  - Recipes for the Splash and Lingering has been changed due to this
- Fixed compatibility issue with Create mod and the Chungus Potions, they can now be inserted and extracted from fluid tanks correctly
- Splash Chungus Potions now have random particle colors
- Added config lines for how many bullets are needed in the inventory for guns with infinity to shoot
- Fixed bug causing Tonitrus to not have any cooldown
- Fixed missing translation of cauldrons filled with Purified Blood


## 1.3
### Important: All config files have been moved to "soulsweapons" folder inside config folder
- The original config is now inside config/soulsweapons/soulsweapons.json together with the other files like _client.json and _chungus_tonic_whitelist.json

### New additions
- Added Dragonbane, a new katana from Skyrim having the Chain Lightning ability builtin and does 20 bonus damage to dragon entities, can be made with Netherite ingots or Dragon Bones from Ice & Fire (accepted material is inside soulsweapons:dragonbane_material item tag)
- Added Supernova, a spiky mace that does bonus durability damage to armor, has a chance to inflict fire post hit and has passive firethorns effect while holding it
  - Using it spawns Flame Pillars a short path leaving behind pools of Molten Metal that sets the targets in it on fire, disables shields and does 100 durability damage to it
  - Calculated Fall detonation spawns Flame Pillar ripples outwards with the amount based on fall distance
- Added Mehrunes' Razor, a new dagger that has a chance to deal bonus damage equal to the missing health of the target, with an additional very small chance to instantly kill the target
  - There is a blacklist of entities in the config that will make the razor unable to instakill those entities
- Added Tonitrus, a mace from Bloodborne which you can use to give yourself the new Stormveil effect, making you apply Chain Lightning post hit and immune to Lightning damage, using it again with the effect makes you summon a lightning strike on the target post hit, then removing the Stormveil effect
- Added the Stormveil effect, making the wearer immune to Lightning damage and has a chance to inflict thorns lightning damage on targets hitting the wearer
- Added Bloodlust, a katana from Dark Souls 3 applying large amounts of bleed buildup and can be used to damage yourself, but also give you Strength 2 and Bloodthirsty effects, targets suffering Blood Loss around you while having this weapon in hand also gives you Strength
  - Bleed buildup is a part of the reworked bleed system, more on that later in the log
- Added the new Blight Carrier gun enchantment, making Silver Bullets apply stacking Blight effect on targets, increasing their damage taken based on their armor amount
- Added the new Frostsilver gun enchantment, making Silver Bullets apply strong Permafrost effect if the target Posture Breaks
  - Hitting a target with Posture Break effect while having Permafrost triggers the Ice Explosion early and removes the effect (together with the Posture Break since it triggers)
    - Note: Permafrost & other damage over time effects still trigger Posture Breaks!
- Added the new Phantom Trace gun enchantment, guns now fire additional copies of the main bullet that fly off after a delay, they do 50% damage, but has all other effects the main bullet has
  - Bullets with this enchant are rendered with a cyan overlay
- Added the new Tether gun enchantment, making Silver Bullets drag the target towards you if outside a certain range
- Added the new Ricochet gun enchantment, granting Silver Bullets the ability to bounce off of blocks with bounce amount based on enchant level
  - On contact with a block, the bullets will bounce off and:
    - have its speed reduced to max 1.5 speed
    - first try to target the mob the owner last attacked
    - if no mob was attacked recently, it will target the closest mob around it
    - if no mob is close, it will bounce off a random direction
  - A gun cannot have both Ethereal & Ricochet enchant

### Item changes
#### Guns:
- Guns can no longer have bow enchants, and Punch & Flame no longer affects guns and Silver Bullets (Power & Infinity still work)
- Infinity on guns makes them properly only need 1 bullet to fire and doesn't consume it either
- Changed the use animation of guns
- Adjusted the position of the Gatling Gun when using in first person (now centered more)
- Adjusted the particle spread of the guns
- Adjusted Chain Lightning enchantment to do damage scaling off of the damage to the projectile instead of a constant value
  - Due to this the config line ```chain_lightning_enchant_damage_per_level``` has been replaced with ```chain_lightning_enchant_damage_mod_per_level```
- Bullets with Ethereal enchant are now rendered translucent
- Bullets now spawn Soul Fire Flame particles upon de-spawn
- Explosive Rounds enchantment no longer breaks blocks around the target hit with the explosion
  - Added config line to toggle this (when on, the explosion counts as a mob, so gamerule doMobGriefing can also be used to turn off)
- Added config lines for the max enchant levels for all enchants (where it matters)
- The max age of bullets has been reduced from 100 -> 60 (ticks) (ethereal makes it 25 like before)
  - For cannonballs: 100 -> 60 (ticks) with Ethereal enchant, 300 -> 120 (ticks) otherwise
- Buffed Posture Loss applied by all guns
  - Blunderbuss: Base 25 -> 30 (per bullet), Bonus per enchant level 2 -> 3
  - Hunter Cannon: Base 60 -> 120, Bonus per enchant level 60 -> 50
  - Hunter Pistol: Base 30 -> 50, Bonus per enchant level 7 -> 10
  - Gatling Gun: Base 9 -> 10, Bonus per enchant level 1 -> 3

#### Armor:
- Hallowheart makes the wearer completely immune to Wither effect at all times instead of just under 50% health
- Arkenplate also gives Magic Resistance 2 under 50% health
- Enhanced Arkenplates Mirror ability triggers at under 50% health instead of 33%
- Soul Robes set gives Magic Resistance 4 instead of 2 (80% reduced magic damage)
- Armor that grants effects no longer display potion particles
- Some armor sets give posture and bleed resistances (more on what that entails in the "Reworked Mechanics" section)
  - Arkenplate & Enhanced Arkenplate: 
    - Bleed buildup resistance: 100
    - Bleed damage resistance: 60
  - Chaos Helmet: 
    - Bleed buildup resistance: 60
    - Bleed damage resistance: 40
  - Forlorn Armor (full set): 
    - Posture loss buildup resistance: 140
    - Base posture increase: 80
    - Bleed buildup resistance: 200
    - Bleed damage resistance: 100
  - Soul Ingot Armor (full set): 
    - Bleed buildup resistance: 25
    - Bleed damage resistance: 15
  - Hallowheart & Enhanced Hallowheart: 
    - Posture loss buildup resistance: 25
    - Bleed buildup resistance: 40

#### Weapons:
- Added Ice and Fire dragons to the tag Dragon's Scourge ability checks to apply bonus damage (Dragonslayer Swordspear and Heap of Raw Iron have this ability)
- Added new Withered Wabbajack on entity hit effects:
  - Chance to launch the target in the air with random launch power
  - Chance to apply Chungus Tonic effect on the target, turning it into a random entity
  - Adjusted how the chances for the effects are calculated with weights
- Calculated Fall ground explosion no longer damages mobs on the same team as the user (like tamed mobs)
- Kirkhammer now applies Slowness 2 and Posture Loss on targets hit in the Calculated Fall explosion
- Excalibur has a new ability called Lightbringer, making the wielder immune to Darkness and Blindness, while instead gaining Speed, Strength and Night Vision when applied with those effects
- Leviathan Axe has a smoother spin animation
- Added Szombie's models of Leviathan Axe & Mjölnir as a built-in resourcepack for those weapons
- Heap of Raw Iron only gives Bloodthirsty effect with max amplifier 3, and the ticks before damage is capped at each 20th tick instead of being lower and lower the higher amplifier is
  - Bloodthirsty effect now increases bleed applied by the items: bleed = amplifier * originalBleed * 0.75
- Ultra Heavy weapons now apply Posture Loss on their own without the need for Stagger enchant
  - Posture Loss bonus modifier for those weapons when having Stagger enchant has been reduced from 2 to 0.9 due to this
  - Kirkhammer applies 40
  - Darkin Blade applies 30
  - Heap of Raw Iron applies 30
  - Featherlight applies 20
  - Nightfall applies 40
  - Supernova applies 35

### Bosses
- Changed Night Prowler's Darkness Rise attack to spawn delayed Blackflame Snake explosions instead of applying continuous Decay effect
- Night Prowler will heal from projectiles at under 50% health instead of 16.7%
- Changed Day Stalker attacks
    - No longer heals when empowered, gains Speed II instead
    - Sky High ability summon waves of Flame Pillars on landing
    - Air Combustion attack has bigger radius
    - Getting hit by a projectile under 50% health makes Day Stalker retaliate by spawning an Air Combustion on the attacker
    - Buffed the range of Flames Edge attack
    - Flames Reach summons a Flame Pillar on the slam part of the attack if in phase two
    - Overheat attack will now summon Flame Pillar lines at the left & right of the original line 4 times with delay, resulting in 9 lines in total
    - Chaos Storm now spawns pools of Molten Metal if in phase two, damaging mobs in it and setting them on fire
- Changed Fallen Icon 2nd phase attacks
  - Thrust attack now has 3 other follow-up attacks: A ground slam, a sword swipe and a blinding light ground slam with his fist, spawning projectiles only with Hard difficulty on (unlike the real Blinding Light attack which always does this in phase 2)
  - Increased the trigger range for Blinding Light attack and expanded the hitbox slightly
  - Sword of Light now shoots wider projectiles that go through entities and walls, with the last slam & big projectile being replaced with the old Moonfall attack, summoning pillars of light along a path
  - Moonfall now summons 7 lines of light pillars every 45th degrees (except at 180 degrees) instead of just 1 ahead of the boss
  - Moonveil attack now starts with the Fallen Icon leaping towards its main target, then the AOE explosion triggers as he pierces the ground with his sword, with an additional delayed AOE coming after a short while like before
  - Core Beam has bigger range to trigger, higher explosion power and no longer destroys blocks
  - Heavy Swing attack summons a wider projectile that also goes through walls and entities

### Bugfixes
- Fixed a bug causing guns not to find stacks of Silver Bullets in inventory even though the player has enough, and now decrements correct amount as well
- Fixed a bug causing Posture Break to apply debuffs upon being cleared that don't ever wear off

### Reworked Mechanics
- Reworked Posture Loss mechanic
    - Instead of max posture loss being flat 200 per entity, it now scales off of the size of the entity with a base posture unit the entity has
    - Entities have a posture loss resistance, reducing the amount of posture loss applied, or increase it if the value is negative
    - The base posture unit is universal in the config, but you can override this by making an "entitystats" datapack json file
    - The higher the base posture unit, the higher the max posture for the entity is, the base posture unit attribute gotten from some armor items also increase this
    - Entity stats files contain values such as bleed & posture loss buildup resistance, max posture loss, base posture loss unit for that entity and so on
    - The files representing the entities must be named after the entity and must be placed inside the folder "entitystats" inside the namespace the mob is from
    - Example: for the entity returning_knight, it needs to be inside data/soulsweapons/entitystats/returning_knight.json, while for the zombie it would be in data/minecraft/entitystats/zombie.json
    - Additionally, Posture Loss is reduced at a slower rate, being each 8th tick instead of 4th
    - Hitting an entity now displays the targets posture loss as its own bar
    - Added a client config where you can disable HUD elements, such as the target posture loss bar, or the players bleed/posture loss bars
    - Some bosses are more easily posture broken, while others are harder to break
    - As listed above, the guns have their posture loss applied buffed
    - Some armor sets give posture resistances (can be changed in config)
    - Posture Break now deals 5% of the targets max health as bonus damage
      - Added config lines for Posture Break damage
      - Base value was reduced to 2 against players and 6 against other mobs
- Reworked Bleed effect
    - It now works as a buildup, dealing damage as soon as the bar is filled up (just like in the Souls series), max bleed is still 200
      - Max bleed can be universally changed in config, but can also be changed for just one entity in the entitystats file with the line max_bleed
    - Skofnung when empowered now applies 60 bleed value with the bleed effect
    - Whirligig Sawblade applies 25 bleed each tick
    - Old Champion's Remains applies 100 bleed on some of the attacks that previously only applied the effect
    - Bleed buildup resistance reduces the buildup and is universally at 0, but can be changed for each entity by making an entity stats file mentioned above
    - Moonveil applies 25 bleed post hit
    - The damage is universally 6 + 10% max hp of the target, but this amount also varies depending on the mob's bleed damage resistance
    - Some bosses in the mod are weaker to bleed, while others are stronger against it
    - Some armor sets give bleed damage and buildup resistances (can be changed in config)
- Bosses and some mobs are now weaker/stronger against bleed and posture loss
  - Decaying King: Higher posture loss resistance; Very high bleed buildup resistance, but very low bleed damage resistance
  - Returning Knight: Weak to posture loss; Extremely high bleed resistance (both buildup and damage)
  - Old Champion's Remains: Very weak to posture loss; Extremely high bleed resistance
  - Frenzied Shade: Weak to posture loss; Immune to bleed
  - Fallen Icon: Weak to posture loss; Immune to bleed
  - Monarch of Chaos: Slightly resistant to posture loss; Immune to bleed
  - Day Stalker: Very high resistance against posture loss; Weak to bleed
  - Night Prowler: Highly resistant to posture loss; Slightly stronger against bleed
  - Withered Demon: Mildly resistant to posture loss; Very weak to bleed


### Config changes
- Added velocity config lines for moonlight projectiles
- Added config lines for Lunar Herald amplifier and duration applied by the Lunar Ring (moonstone_ring)
  - Also changed config line ```moonlight_ring_projectile_cooldown``` to ```moonstone_ring_projectile_cooldown``` for consistency
- All int values in the config have been changed to floats
  - If you tried to change an int value to a float on a line that would not accept it (like 9 -> 9.5 on the Darkin Blade weapon damage line), the config would reset due to it thinking the value is invalid. To avoid confusion and reset, all previous int (whole number) lines has been changed to float, so decimals can be used for them. Most of them will still ignore the decimals like before.
- Added options to always see the item tooltip in the client config

### Keybind changes
- Switched a few keybinds, I still encourage to switch these to a button that fits better for you
  - Parry: RIGHT ALT -> R
  - Return Freyr Sword: R -> Z
  - Stationary Freyr Sword: Z -> RIGHT ALT
- Added keybinds for showing item tooltip info and lore, these are unbound by default and when unbound will by default use SHIFT and CONTROL to display like usual
  - NOTE: Binding them to keys WILL override other keybinds so for example setting either to TAB will override the "show player list" function



## 1.2.4
- Fixed a bug that removed original paper recipe
- Fixed a bug preventing Day Stalker from using OVERHEAT attack
- Fixed a bug preventing Night Prowler from using BLADES REACH and RIPPLE FANG attacks
- Fixed a bug causing Excalibur's Sonic Boom ability to auto target armor stands


- Crucible Sword has reduced cooldown in the Nether
- Chungus Staff now can be used to shoot Charged Chungus heads (which are primed TNT) that go through walls and explode after 15 ticks. Pressing ability keybind gives the user Haste and Speed like the old use ability
- Silver Bullets no longer have gravity, but ticks before respawning has been reduced from 200 to 100
- Added the new Ethereal Ammunition gun enchantment, making Silver Bullets go through walls, but they last only 25 ticks
- Added the new Explosive Rounds gun enchantment, making Silver Bullets explode on contact with entities
- Added the new Chain Lightning gun enchantment, making Silver Bullets damage mobs near the main target hit with soul infused lightning
- Added the new Curse of Misfire enchantment, adding a chance to cause an explosion on the user each Silver Bullet fired


- Added info to Demon Chunks that they can be used to summon the Decaying King when used on a Blackstone Pedestal
- Added info to the Draugr that it can summon the Old Champion for a re-fight when used on an Old Moon Altar
- Added info/hint to the Lost Soul that it can be used on the Old Moon Altar
- Added info to the Essence of Eventide that it can be used on the Old Moon Altar to summon the Fallen Icon


- Old Champion's Remains now bounce off projectiles after 3 consecutive projectile hits
  - Melee attacks reset the counter
  - The amount of hits before growing immune can be changed with config line ```old_champions_remains_max_projectile_hits_before_immune```
- Removed the darkness effect from Frenzied Shade's shadow orb attack
- Copies of the Frenzied Shade now die when the main one does
- Added boss music to Old Champion's Remains and Frenzied Shade and disc of the Champion's song
- Returning Knight now only uses the summon attack if no healer is alive
  - It will no longer summon healers under 50%, instead increasing the Remnant spawn amount
  - Obliterate attack will summon two Remnants instead of one if under 50% health, and will spawn regardless if the target that died was undead or not
  - Added config line for the summon attack cooldown
- Added hurt sounds to Day Stalker and Night Prowler (phantom sounds for now)
- Soulmasses can now be healed by using Lost Souls on it (items inside the common lost_soul tag)


- Added config lines for entity health and armor for entities that didn't have it already and changed values of some, the config has to be deleted and re-generated for these changes to take effect
  - Mobs/Entities:
    - Dark Sorcerer: Health 10, Bonus Armor 0 (unchanged)
    - Evil Forlorn: Health 15 -> 30, Bonus Armor 0 (unchanged)
    - Familiar Ghost: Health 10, Armor 0 (unchanged)
    - Forlorn: Health 15 -> 30, Bonus Armor 0 (unchanged)
    - Frost Giant: Health 50, Armor 8 (unchanged)
    - Moderately Sized Chungus: Health 14, Armor 0 (unchanged)
    - Remnant: Health 10 -> 20, Bonus Armor 0 (unchanged)
    - Rime Spectre: Health 10, Bonus Armor 0 (unchanged)
    - Soulmass: Health 50 -> 75, Armor 4 -> 10 (unchanged)
    - Sword of Freyr: Health 50 (unchanged), Armor 0 -> 10
    - Sphere of Warmth: Health 20, Armor 0 (unchanged)
    - Withered Demon: Health 80 (unchanged), Armor 0 -> 2
  - Bosses:
    - Decaying King: Health 500 -> 600, Armor 5 -> 10
    - Returning Knight: Health 400 -> 500, Armor 8 -> 15
    - Old Champion's Remains: Health 200 -> 300, Armor 5 -> 10
    - Frenzied Shade: Health 100 -> 150, Armor 0 -> 2
    - Monarch of Chaos: Health 400 -> 450, Armor 4 (unchanged)
    - Fallen Icon: Health 500 -> 550, Armor 20 (unchanged)
    - Day Stalker: Health 500 -> 600, Armor 10 -> 15
    - Night Prowler: Health 400 -> 500, Armor 10 (unchanged)


- Fabric only: Made it compatible with Epic Fight mod in case someone downloads the fabric version and uses Sinytra Connector with Epic Fight

## 1.2.3
- Fixed a bug preventing other weapons such as axes from disabling shields
- Increased the durability of Forlorn Scythe to be on par with the other legendary weapons
- Added compatibility with Terramity, Lost Souls from that mod will work with this mods interactions and recipes
  - Added it to the c:lost_soul (fabric) / forge:lost_soul tags, so if any other mods have similar items, they can be added into that tag through a datapack
- Forge specific: Fixed bug delaying custom keybind inputs if bound to mouse buttons

## 1.2.2
- All custom bows/crossbows' arrows apply custom effects from tipped arrows (can be disabled in config for each weapon)
- Galeforce ability doesn't need an arrow in inventory to shoot, won't consume one either and arrows can have custom effects, but they can't be picked up
- Added missing recipe to turn Chungus Emerald Blocks back into Chungus Emeralds
- Changed NightProwler ECLIPSE attack
  - It now summons a portal above itself
  - No longer shoots 3 skulls together
  - Spawns skulls randomly from the summoned portal with shorter interval between
  - These skulls may be hard to see, so added a config line ```night_prowler_eclipse_skulls_glow``` to make them glow if the player wishes so
- Fixed bug where ShadowOrbs would collide with each-other
- Removed custom hold animations for some weapons due to messing with Sinytra Connector and forge
- Weapons saving to the item NBT generate a new NBT if it doesn't exist already
- Dragon Staff Vigorous Fog ability heals tamed entities, including those not owned by the user based on config line ```dragon_staff_vigorous_fog_heal_tamed_entities_owned_by_others```
  - Added config line ```dragon_staff_vigorous_fog_damage_and_heal``` to change heal and damage by the ability
- Fixed bug where Holy Moonlight Greatsword and Night's Edge abilities would not spawn entities when standing on 1 block thick ground
- Fixed bug where Night Prowler would be stuck in the sky in phase 2
- Added config lines for each boss that contains a list of all status effects the boss is immune to (for example ```chaos_monarch_status_effect_blacklist```)
- Made the fabric version of this mod compatible with Epic Fight mod
- Made the mod compatible with Rat's Arsenal mod

## 1.2.1

### Bug Fixes
- Added missing translation for Purified Blood fluid block
- Replaced chungus tonic blacklist with whitelist in config to avoid crashes due to attempting to turn into other mods' entities (new config file called soulsweapons_chungus_tonic_whitelist)
- Fixed a bug where Glass Vials did not appear in inventory after using a Blood Vial in the first hotbar slot
- The Withered Wabbajack now looks at the luck attribute of the player instead of luck effect (additionally reworked all it's code)
- Chaos Crown and Chaos Helmet gives the player value to the luck attribute instead of an effect, this value can be changed in the config

## 1.2

### Important:

*   Updated fabric loader to 0.16.10 and geckolib to 4.7

### New Stuff:

*   Added Dark Moon Greatsword from Elden Ring
    *   Apply Permafrost post hit to mobs hit
    *   Use ability keybind to give yourself Frost Moon effect
    *   While having Frost Moon effect, use the blade to shoot out moonlight projectiles that apply Permafrost
*   Added Frost Moon effect, makes you immune to Permafrost, freezing and powdered snow
*   Made entities inside the freeze\_immune\_entity\_types tag immune to Permafrost and added Frost Giant and Rime Spectre to it
*   Added Purified Blood fluid, standing in it gives regeneration, using glass bottles on it will consume the fluid and give you potion of healing
*   Added Glass Vials, crafted with 5 glass
*   Added Blood Vials, gained by using glass vials on Purified Blood in a cauldron, using it will heal the user instantly by 3 hearts
*   Added new functionality to Crimson Obsidian:
    *   Standing on it damages the entity with hotFloor damage type, just like magma blocks
    *   If the entity is not a skeleton and the damage was successful, blood is stored in the block
    *   When a cauldron is under this block and enough blood is stored, Purified Blood will drip down into the cauldron, filling it up
*   Added Glaive of Hodir
    *   Attacking mobs grants stacks of Blade Dance effect
    *   Taking damage reduces stacks of Blade Dance by 1
    *   At 5 stacks of Blade Dance, gain Resistance 2 and Absorption 3 with 10 seconds cooldown
    *   Use the glaive to throw out a spectral glaive, passing through blocks and mobs, damaging and applying 125 posture loss to each mob it flies through
*   Added Blade Dance effect
    *   When the effect is added, each stack of Blade Dance increases attack speed and damage of the held “Blade Dance” weapon, only certain weapons are accepted (so far only affects the Glaive of Hodir)
*   Added Moonveil from Elden Ring
    *   Use to shoot out a wide horizontal moonlight wave, or shoot a vertical wave if crouching
*   Added Excalibur, crafted with Echo Shards
    *   Turn 30% of damage taken into damage to the stack instead
    *   Upon taking lethal damage and while holding the sword, there is a 30% chance to negate all damage and cause an explosion instead, knocking back enemies
    *   Use to shoot a sonic boom towards your last target hit if within 40 blocks range, else target the closest entity within 16 blocks
*   Changed the model of the Fallen Icon, gave it a changing texture based on the phase and made some of the animations smoother (some timings of the attacks have been changed due to this)
    *   Particles will now spawn on the sword instead of around the Fallen Icon itself
*   Added new Fallen Icon attacks and changed some aspects
    *   Added boss music (song made by NoRestForWicked), can be turned off with the music volume slider in options
    *   It no longer starts the fight with Unbreakable
    *   Heavy Swing: Charge up a heavy attack that shoots a large horizontal moonlight projectile. The sword does not have a hitbox here
    *   Unbreakable & Repulse: Unbreakable attack has been changed to give shorter Nausea, Slowness and Weakness, and the amplifier of Weakness has been reduced from 2 to 1. This attack no longer only triggers at the start of the fight, it can now randomly trigger throughout. In phase 2, the boss will only do this attack if recently hit by a projectile. The projectile is then “absorbed” (or copied rather), so the next time this attack occurs, an orb will spawn above the target that will shoot out 3 times the amount of projectiles that the boss had absorbed.
    *   Archimedean Spiral: The boss will charge up a heavy ground slam which will then cause ruptures outwards in multiple archimedean spirals pattern
*   Trick Weapons can now be made with datapacks
    *   Creating a new json file inside soulsweapons/trickweapons/item\_mappings.json and listing item ids mapped to another determines what the item will turn into, making it a trick weapon. A “replace” value needs to be specified first (like in tags) which is false by default, setting it to true will disable other trick weapons (including the default ones).
    *   An example file looks like this: {“replace”: false, “minecraft:apple”: “soulsweapons:chungus\_emerald”} This will map apples to chungus emeralds, turning apples into chungus emerald in game by pressing the switch trick weapon keybind.
    *   NB! If you want the custom trick weapons to give you the advancement, then they need to be included inside the trick\_weapons.json tag inside soulsweapons/tags/item folder
*   Added Simon’s Bowblade, a trickweapon that switches between a bow and blade form. They both deal increased damage against undead, while the bow has 5 ticks extra pull time (1.2 sec to pull fully) and applies 30 posture loss on entity hit too
*   Added Chungus Emerald blocks
*   Changed Chungus music disc recipe to be a circle instead of all slots filled
*   Moderately Sized Chunguses can now be in an “aggressive state” where their eyes are red, nothing will stop them from attacking you
*   Moderately Sized Chunguses can spawn everywhere as long as a monolith is within vicinity (no longer just forests)
*   Added Chungus bartering
    *   Use a Chungus Emerald on a Moderately Sized Chunguses, it will then consume it to give you an item based on a data pool
    *   The pool contains lots of useless items with high chances and overpowered items with extremely low chances
    *   The chunguses can also pick up the emeralds instead of you having to right click them
    *   Trading with them increases the chance for them to turn into Bosnian Big Chungus (based on the meme from r/comedynecrophilia), if in that state it will not give back an item when traded with, has 50 health and will drop 200 experience when killed (chunguses can also randomly spawn in this state with 1% chance)
    *   Chunguses in aggressive states will not be able to be bartered with
    *   Chunguses has a 5% chance to spawn as a Dream Chungus, they will only barter back between 1 and 8 (inclusive) Blaze Rods or Ender Pearls
*   Added new effect Chungus Tonic
    *   If the player has it, Moderately Sized Chunguses will no longer attack you given they are not in an aggressive state
    *   If any other entities has it, they will turn into a completely random entity (including projectiles, minecarts, etc) for 15 seconds, then turn back into a regular Moderately Sized Chungus
*   Added Chungus Tonic potion item, splash potion and lingering potion, all can be crafted with different recipes, the tonics will give Haste 3, Saturation and Chungus Tonic effect
    *   Potions are crafted with a Chungus Emerald into water bottles, you can right click any entity to make them instantly drink the potion instead of you
    *   Splash Potions are crafted with a Chungus Emerald Block into Chungus Tonic potions
    *   Lingering potions are crafted with dragons breath into Chungus Tonic Splash potions
*   Invading Forlorn no longer spawn on these blacklisted blocks to avoid overcrowding and awkward spawn positions (such as stuck in trees): Warped Wart, Warped Stems, Warped Nylium, Shroomlight, Crimson Stems, Nether Wart Block, Basalt blocks
*   Nerfed generation rate of Moonstone and Verglas ores
    *   Moonstone: Discard on air chance: 0 -> 0.75, min height -63 -> -80
    *   Verglas: Discard on air chance: 0 -> 0.75, max height 120 -> 300, ore count per chunk 48 -> 50
*   Added Chungus Staff, gives the user Chungus Tonic effect while in the inventory, using it gives the player speed and haste 3, use it on a Moderately Sized Chungus tames it. Can be acquired through chungus bartering
*   Translucent weapons can be right clicked to turn invisible in third person view
*   Advancements are now datagenned and some got changed to be goals instead of challenges or tasks (this might break progress for them), also added a few new ones:
    *   Infuse the Hallowheart
    *   Infuse the Arkenplate
    *   Craft all the different moonlight weapons (comes before all weapons advancement)
    *   Craft the Glaive of Hodir
    *   Kill the Warden after crafting the Excalibur
*   Added Frozen Lightning, it will now spawn when Mjolnir and the Leviathan Axe collide. It can be killed after 10 strikes, resulting in a big explosion and additional lighting
*   Soulbound weapons now drop to the ground if the owner dies mid-flight. The soulbound entity is also saved across death and respawn, meaning if you die while it travels back to you, calling it back at your respawn point/after respawning makes it travel to you (despite that link being previously broken in older versions)
*   Dragonslayer Swordspear and Heap of Raw Iron now have the “Dragon’s Scourge” ability, dealing bonus damage to dragons/entities inside the common tag “dragons.json” (damage is done past other calculations and is added flat regardless of attack speed)
*   Monarch of Chaos will now drop a “Recipe Page”, an item that details how to acquire Blood Vials
*   Holy Moonlight Pillars, Blackflame Explosions and Flame Pillars summon way fewer particles and now instead has an entity model

### Bug Fixes:

*   Chungus Monolith blocks now drop when mined
*   Soul harvesting weapons harvest dead mobs that died from the sweeping
*   Fixed a bug where this mod would overwrite damage bonuses from other mods
*   Fixed a bug where no cooldown was applied to Bluemoon Shortsword in creative
*   Fixed a bug where disabling parry ability on shields wouldn’t remove the tooltip
*   Night Prowlers Blackflame Snake attack now spawns particles on client instead of server, reducing packet info being sent which caused crashes
*   Fixed a bug where enchants (like smite and sharpness) did not increase the damage of moonlight projectiles
*   Fixed a bug where Mjolnir wouldn’t spawn it’s own share of special effects and lighting when colliding with the Leviathan Axe
*   Fixed a bug causing Soulbound weapons to enter the dead players inventory, therefore disappearing
*   Moonlight/Bluemoon Shortsword now work with controllers when using the Controllable mod
*   (Potentially) fixed EXCEPTION\_ACCESS\_VIOLATION crash caused by different bosses

### Config changes:

*   Added lines for Dark Moon Greatsword values (damage, attack speed, etc)
*   Added lines for Glaive of Hodir values (damage, attack speed, etc)
*   Added lines for Excalibur values (damage, attack speed, etc) and a line for if it should inform the player if no target is within range of the ability
*   Added lines for Simon’s Bowblade values (damage, attack speed, etc)
*   Added lines for how much Blood Vials should heal, duration and amplifier of regeneration
*   Added line for whether the ability on Translucent Weapons can be used or not
*   Added attack speed and damage lines for all Translucent Weapons
*   Added disable recipe lines for all Translucent Weapons
*   Added line for whether Chungus Tonics can be used or not
*   Added line for how many ticks should pass until the entity should turn into a Moderately Sized Chungus when affected by Chungus Tonic
*   Added blacklist for entities that other entities affected by Chungus Tonic CANNOT turn into
*   Added lines for Chungus Staff (damage, attack speed, can be disabled, is fireproof)
*   Added line to disable chungus bartering
*   Replaced righteous\_undead\_bonus\_damage line with similar lines for each unique undead bonus trick weapon with name in front instead, for example Ludwig’s Holy Blade has ludwigs\_holy\_greatsword\_righteous\_undead\_bonus\_damage (so each weapon has its own line)
*   Added lines for moonlight projectile damage for each moonlight weapon, in other words bluemoon, moonlight and pure swords no longer use the same config line, they have each their own
*   Changed config lines for \_enchant\_reduces\_cooldown\_id to \_ids and it will now take in an array of strings instead of just a singular string, meaning you can write as many enchant ids as you want, but only the highest level of them all will still be the only one that counts, not all combined. For example, if the list contains “damage” and “unbreaking” and the items has unbreaking 3 and smite 4, then the cooldown level is 4
*   Added lines for disabling respawn mechanics for bosses (mainly regarding blocks), for example using Demon Chunk on Blackstone Pedestal to respawn the Decaying King. To disable Day Stalker and Night Prowler, disable the use of the Chaos Orb item instead
*   Added line for “Dragon’s Scourge” bonus damage for Dragonslayer Swordspear and Heap of Raw Iron
*   Added lines to disable ground withering effect by the Monarch of Chaos and the Cape of Chaos (chaos\_cape\_wither\_ground and chaos\_monarch\_wither\_ground)