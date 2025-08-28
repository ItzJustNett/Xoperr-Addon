# Meteor Addon Step-by-Step Guide

## What You Need
- The meteor-addon-template folder (which you already have)
- IntelliJ IDEA or VS Code

## Step 1: Rename Your Project

**1.1 Edit settings.gradle:**
- Open `settings.gradle` file
- Find this line: `rootProject.name = "meteor-addon-template"`
- Change it to: `rootProject.name = "combat-addon"`

**1.2 Edit fabric.mod.json:**
- Go to `src/main/resources/fabric.mod.json`
- Change these lines:
```json
"id": "meteor-addon-template",
"name": "Meteor Addon Template",
```
To:
```json
"id": "combat-addon",
"name": "Combat Addon",
```

**1.3 Rename package folders:**
- Go to `src/main/java/com/example/addon/`
- Right-click on `example` folder → Refactor → Rename to `combat`
- Your path should now be: `src/main/java/com/combat/addon/`

## Step 2: Create Your Combat Module

**2.1 Create the module file:**
- Right-click on `modules` folder (src/main/java/com/combat/addon/modules/)
- New → Java Class
- Name it: `RandomTimerCombat`
- Copy the combat code from the first artifact and paste it
- Change the package line at the top to: `package com.combat.addon.modules;`

**2.2 Update AddonTemplate.java:**
- Open `AddonTemplate.java` in src/main/java/com/combat/addon/
- Find the `onInitializeClient()` method
- Add this line inside it:
```java
Modules.get().add(new RandomTimerCombat());
```
- Add this import at the top:
```java
import modules.com.xoperr.addon.RandomTimerCombat;
```

## Step 3: Build and Install

**3.1 Build the addon:**
- Open terminal in your project folder
- Type: `./gradlew build` (Mac/Linux) or `gradlew build` (Windows)
- Wait for "BUILD SUCCESSFUL"

**3.2 Find and install:**
- Go to `build/libs/` folder
- Copy the `.jar` file (not the `-dev.jar` one)
- Put it in your `.minecraft/mods/` folder

**3.3 Test it:**
- Start Minecraft with Meteor Client
- Press Right Shift to open Meteor GUI
- Go to Combat tab
- Find "Random Timer Combat"
- Click to configure, then toggle on

## What Each Setting Does:
- **Range**: How far it can attack (4.5 blocks is good)
- **Min Delay**: Fastest attack speed in milliseconds
- **Max Delay**: Slowest attack speed in milliseconds
- **Players Only**: Only attack players, not mobs

## Recommended Settings:
- Range: 4.0
- Min Delay: 100
- Max Delay: 250
- Players Only: true (for PvP)

## If Something Goes Wrong:
- **"Module not found"**: Check step 2.2 registration
- **Build fails**: Make sure you're in the right folder
- **Game crashes**: Try lower range (3.0) first
