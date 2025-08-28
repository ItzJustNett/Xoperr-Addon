package com.xoperr.addon;

import com.xoperr.addon.modules.RandomTimerCombat;
import com.xoperr.addon.modules.AutoAttack;
import com.xoperr.addon.modules.AutoLog;
import com.xoperr.addon.modules.FireworkFaker;
import com.xoperr.addon.modules.ElytraSwapper;
import com.mojang.logging.LogUtils;
import meteordevelopment.meteorclient.addons.GithubRepo;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.hud.HudGroup;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;
import org.slf4j.Logger;

public class XoperrAddon extends MeteorAddon {
    public static final Logger LOG = LogUtils.getLogger();
    public static final Category CATEGORY = new Category("Xoperr");
    public static final HudGroup HUD_GROUP = new HudGroup("Xoperr");

    @Override
    public void onInitialize() {
        LOG.info("Initializing Xoperr Addon");

        // Core modules
        Modules.get().add(new RandomTimerCombat());
        Modules.get().add(new AutoAttack());
        Modules.get().add(new AutoLog());
        Modules.get().add(new FireworkFaker());
        Modules.get().add(new ElytraSwapper());
    }

    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(CATEGORY);
    }

    @Override
    public String getPackage() {
        return "com.xoperr.addon";
    }

    @Override
    public GithubRepo getRepo() {
        return new GithubRepo("Xoperr", "xoperr-addon");
    }
}
