package com.turtle.anticobweb;

import com.turtle.anticobweb.core.AntiCobwebCore;

import org.bukkit.plugin.java.JavaPlugin;

public class AntiCobwebPlugin extends JavaPlugin {

    private AntiCobwebCore core;

    @Override
    public void onEnable() {
        core = new AntiCobwebCore(this);
        core.onEnable();
    }

    @Override
    public void onDisable() {
        if (core != null) {
            core.onDisable();
        }
    }
}
