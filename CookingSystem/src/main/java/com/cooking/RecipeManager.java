package com.cooking;

import io.th0rgal.oraxen.api.OraxenItems;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.*;

public class RecipeManager {

    private final Map<String, List<String>> recipes = new HashMap<>();

    public RecipeManager(CookingSystem plugin) {

        File file = new File(plugin.getDataFolder(), "cutting_board.yml");

        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);

        for (String key : yaml.getKeys(false)) {

            List<String> ingredients = yaml.getStringList(key + ".ingredients");

            recipes.put(key, ingredients);
        }
    }

    public String matchRecipe(List<String> inputs) {

        for (Map.Entry<String, List<String>> entry : recipes.entrySet()) {

            List<String> recipeItems = entry.getValue();

            if (inputs.containsAll(recipeItems) && recipeItems.containsAll(inputs)) {

                return entry.getKey();
            }
        }

        return null;
    }
}