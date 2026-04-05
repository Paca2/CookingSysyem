package com.cooking;

import io.th0rgal.oraxen.api.OraxenItems;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class CuttingBoardListener implements Listener {

    private final RecipeManager recipeManager;
    private final Map<UUID, Integer> clicks = new HashMap<>();
    private final Map<UUID, Integer> maxClicks = new HashMap<>();

    public CuttingBoardListener(RecipeManager recipeManager) {
        this.recipeManager = recipeManager;
    }

    @EventHandler
    public void onClick(PlayerInteractEvent e) {

        if (e.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        if (e.getClickedBlock().getType() != Material.BARRIER) return;

        Inventory inv = Bukkit.createInventory(null, 27, "도마");

        inv.setItem(14, new ItemStack(Material.BARRIER));

        ItemStack cook = new ItemStack(Material.LIME_DYE);
        ItemMeta meta = cook.getItemMeta();
        meta.setDisplayName("요리하기");
        cook.setItemMeta(meta);

        inv.setItem(22, cook);

        e.getPlayer().openInventory(inv);
    }

    @EventHandler
    public void onInvClick(InventoryClickEvent e) {

        if (!e.getView().getTitle().equals("도마")) return;

        Player p = (Player) e.getWhoClicked();

        if (e.getClickedInventory() == p.getInventory()) return;

        int slot = e.getSlot();

        if (slot != 10 && slot != 11 && slot != 12 && slot != 22) {
            e.setCancelled(true);
            return;
        }

        Bukkit.getScheduler().runTaskLater(
                CookingSystem.get(),
                () -> updatePreview(e.getInventory()),
                1
        );

        if (slot == 22) {

            e.setCancelled(true);

            List<String> items = getInputs(e.getInventory());

            String recipe = recipeManager.matchRecipe(items);

            if (recipe == null) return;

            clicks.putIfAbsent(p.getUniqueId(), 0);

            maxClicks.putIfAbsent(
                    p.getUniqueId(),
                    new Random().nextInt(4) + 2
            );

            clicks.put(
                    p.getUniqueId(),
                    clicks.get(p.getUniqueId()) + 1
            );

            if (clicks.get(p.getUniqueId()) >= maxClicks.get(p.getUniqueId())) {

                ItemStack result = OraxenItems.getItemById(recipe).build();

                p.getInventory().addItem(result);

                clearInputs(e.getInventory());

                clicks.remove(p.getUniqueId());
                maxClicks.remove(p.getUniqueId());
            }
        }
    }

    private void updatePreview(Inventory inv) {

        List<String> items = getInputs(inv);

        String recipe = recipeManager.matchRecipe(items);

        if (recipe == null) {

            inv.setItem(14, new ItemStack(Material.BARRIER));
            return;
        }

        inv.setItem(
                14,
                OraxenItems.getItemById(recipe).build()
        );
    }

    private List<String> getInputs(Inventory inv) {

        List<String> list = new ArrayList<>();

        for (int slot : Arrays.asList(10, 11, 12)) {

            ItemStack item = inv.getItem(slot);

            if (item == null) continue;

            String id = OraxenItems.getIdByItem(item);

            if (id != null)
                list.add(id);
        }

        return list;
    }

    private void clearInputs(Inventory inv) {

        inv.setItem(10, null);
        inv.setItem(11, null);
        inv.setItem(12, null);
    }
}