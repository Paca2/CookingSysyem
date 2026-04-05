package com.cooking;

import org.bukkit.plugin.java.JavaPlugin;

public class CookingSystem extends JavaPlugin {

    private static CookingSystem instance;
    private RecipeManager recipeManager;

    @Override
    public void onEnable() {

        instance = this;

        saveDefaultConfig();
        saveResource("cutting_board.yml", false);

        recipeManager = new RecipeManager(this);

        getServer().getPluginManager().registerEvents(
                new CuttingBoardListener(recipeManager),
                this
        );

        getLogger().info("CookingSystem enabled");
    }

    public static CookingSystem get() {
        return instance;
    }
}