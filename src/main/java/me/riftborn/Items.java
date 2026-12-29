
package me.riftborn;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Collections;
import java.util.Arrays;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class Items {

    private final RiftbornPlugin plugin;

    private final NamespacedKey type;
    private final NamespacedKey recipe;
    private final NamespacedKey upgradeRecipe;

    private final Map<String, NamespacedKey> weaponRecipes =
            new LinkedHashMap<>();

    public Items(RiftbornPlugin plugin) {
        this.plugin = plugin;

        type = new NamespacedKey(plugin, "item");
        recipe = new NamespacedKey(plugin, "reroll_core");
        upgradeRecipe = new NamespacedKey(plugin, "rift_upgrader");

        for (String id : List.of(
                "void_reaver",
                "bloodfang",
                "stormbreaker",
                "soul_harvester")) {

            weaponRecipes.put(
                    id,
                    new NamespacedKey(plugin, "weapon_" + id)
            );
        }
    }

    public ItemStack riftFocus(Player owner) {

        ItemStack item = make(
                Material.AMETHYST_SHARD,
                "rift_focus",
                "Riftbound: " + plugin.data().rift(owner).title,
                NamedTextColor.LIGHT_PURPLE,
                "Your bound Rift focus",
                "Hold this item to channel your Rift",
                "Bound to you permanently",
                "Cannot be dropped or stored by another player"
        );

        ItemMeta meta = item.getItemMeta();

        meta.getPersistentDataContainer().set(
                new NamespacedKey(plugin, "rift_owner"),
                PersistentDataType.STRING,
                owner.getUniqueId().toString()
        );

        item.setItemMeta(meta);

        return item;
    }

    public boolean isRiftFocus(ItemStack item) {
        return "rift_focus".equals(idOf(item));
    }

    public boolean isRiftFocus(ItemStack item, Player owner) {

        if (!isRiftFocus(item) || !item.hasItemMeta()) {
            return false;
        }

        String id = item.getItemMeta()
                .getPersistentDataContainer()
                .get(
                        new NamespacedKey(plugin, "rift_owner"),
                        PersistentDataType.STRING
                );

        return owner.getUniqueId().toString().equals(id);
    }

    public boolean isHoldingRiftFocus(Player player) {

        return isRiftFocus(
                player.getInventory().getItemInMainHand(),
                player
        ) || isRiftFocus(
                player.getInventory().getItemInOffHand(),
                player
        );
    }

    public void ensureRiftFocus(Player player) {

        for (ItemStack item : player.getInventory().getContents()) {
            if (isRiftFocus(item, player)) {
                return;
            }
        }

        ItemStack focus = riftFocus(player);

        int slot = 7;

        ItemStack existing =
                player.getInventory().getItem(slot);

        if (existing == null || existing.getType().isAir()) {
            player.getInventory().setItem(slot, focus);
            return;
        }

        Map<Integer, ItemStack> leftovers =
                player.getInventory().addItem(focus);

        if (!leftovers.isEmpty()) {
            player.getWorld().dropItemNaturally(
                    player.getLocation(),
                    existing
            );

            player.getInventory().setItem(slot, focus);
        }
    }

    public void refreshRiftFocus(Player player) {

        for (int i = 0;
             i < player.getInventory().getSize();
             i++) {

            ItemStack item =
                    player.getInventory().getItem(i);

            if (isRiftFocus(item, player)) {
                player.getInventory().setItem(
                        i,
                        riftFocus(player)
                );
            }
        }

        ensureRiftFocus(player);
    }

    public ItemStack shard() {
        return make(
                Material.ECHO_SHARD,
                "shard",
                "Rift Shard",
                NamedTextColor.LIGHT_PURPLE,
                "Right-click to absorb"
        );
    }

    public ItemStack core() {
        return make(
                Material.HEART_OF_THE_SEA,
                "core",
                "Rift Reroller",
                NamedTextColor.AQUA,
                "Right-click for a new Rift"
        );
    }

    public ItemStack upgrader() {
        return make(
                Material.NETHER_STAR,
                "upgrader",
                "Rift Upgrader",
                NamedTextColor.GOLD,
                "Right-click to upgrade your Rift to Tier II"
        );
    }

    public ItemStack weapon(String id) {

        return switch (id) {

            case "void_reaver" -> make(
                    Material.NETHERITE_SWORD,
                    "weapon_" + id,
                    "Void Reaver",
                    NamedTextColor.DARK_PURPLE,
                    "Right-click: Rift dash and void burst",
                    "A custom Riftborn weapon"
            );

            case "bloodfang" -> make(
                    Material.NETHERITE_SWORD,
                    "weapon_" + id,
                    "Bloodfang",
                    NamedTextColor.DARK_RED,
                    "Right-click: Blood lunge and lifesteal",
                    "A custom Riftborn weapon"
            );

            case "stormbreaker" -> make(
                    Material.NETHERITE_AXE,
                    "weapon_" + id,
                    "Stormbreaker",
                    NamedTextColor.YELLOW,
                    "Right-click: Lightning slam",
                    "A custom Riftborn weapon"
            );

            case "soul_harvester" -> make(
                    Material.NETHERITE_HOE,
                    "weapon_" + id,
                    "Soul Harvester",
                    NamedTextColor.AQUA,
                    "Right-click: Reap nearby souls",
                    "A custom Riftborn weapon"
            );

            default -> make(
                    Material.BARRIER,
                    "unknown",
                    "Unknown Weapon",
                    NamedTextColor.RED,
                    "Invalid weapon"
            );
        };
    }

    public void discover(Player player) {

        player.discoverRecipe(recipe);
        player.discoverRecipe(upgradeRecipe);

        for (NamespacedKey key : weaponRecipes.values()) {
            player.discoverRecipe(key);
        }
    }

    private ItemStack make(
            Material material,
            String id,
            String name,
            NamedTextColor color,
            String... hints) {

        ItemStack item = new ItemStack(material);

        ItemMeta meta = item.getItemMeta();

        meta.displayName(
                Component.text(name, color)
                        .decoration(TextDecoration.ITALIC, false)
        );

        meta.lore(
                Arrays.stream(hints)
                        .map(hint ->
                                Component.text(hint, NamedTextColor.GRAY)
                        )
                        .toList()
        );

        meta.setEnchantmentGlintOverride(true);

        meta.getPersistentDataContainer().set(
                type,
                PersistentDataType.STRING,
                id
        );

        item.setItemMeta(meta);

        return item;
    }

    public String idOf(ItemStack item) {

        if (item == null || !item.hasItemMeta()) {
            return null;
        }

        return item.getItemMeta()
                .getPersistentDataContainer()
                .get(type, PersistentDataType.STRING);
    }

    public void registerRecipe() {

        Bukkit.removeRecipe(recipe);
        Bukkit.removeRecipe(upgradeRecipe);

        for (NamespacedKey key : weaponRecipes.values()) {
            Bukkit.removeRecipe(key);
        }

        ShapedRecipe reroller =
                new ShapedRecipe(recipe, core());

        reroller.shape("ENE", "NCN", "ENE");

        reroller.setIngredient('E', Material.ECHO_SHARD);
        reroller.setIngredient('N', Material.NETHERITE_INGOT);
        reroller.setIngredient('C', Material.END_CRYSTAL);

        Bukkit.addRecipe(reroller);

        ShapedRecipe upgrader =
                new ShapedRecipe(upgradeRecipe, upgrader());

        upgrader.shape("NEN", "ESE", "NEN");

        upgrader.setIngredient('N', Material.NETHERITE_BLOCK);
        upgrader.setIngredient('E', Material.ECHO_SHARD);
        upgrader.setIngredient('S', Material.NETHER_STAR);

        Bukkit.addRecipe(upgrader);

        addWeaponRecipe(
                "void_reaver",
                new String[]{"ANA", "ECR", "ANA"},
                'A', Material.ANCIENT_DEBRIS,
                'N', Material.NETHERITE_INGOT,
                'E', Material.ECHO_SHARD,
                'C', Material.END_CRYSTAL,
                'R', Material.RESPAWN_ANCHOR
        );

        addWeaponRecipe(
                "bloodfang",
                new String[]{"BNA", "HSH", "ANB"},
                'B', Material.BEACON,
                'N', Material.NETHERITE_INGOT,
                'A', Material.ANCIENT_DEBRIS,
                'H', Material.HEART_OF_THE_SEA,
                'S', Material.NETHER_STAR
        );

        addWeaponRecipe(
                "stormbreaker",
                new String[]{"LNL", "CEC", "ANA"},
                'L', Material.LIGHTNING_ROD,
                'N', Material.NETHERITE_BLOCK,
                'C', Material.END_CRYSTAL,
                'E', Material.ECHO_SHARD,
                'A', Material.ANCIENT_DEBRIS
        );

        addWeaponRecipe(
                "soul_harvester",
                new String[]{"WAW", "ENE", "ASA"},
                'W', Material.WITHER_SKELETON_SKULL,
                'A', Material.ANCIENT_DEBRIS,
                'E', Material.ECHO_SHARD,
                'N', Material.NETHERITE_INGOT,
                'S', Material.NETHER_STAR
        );
    }

    private void addWeaponRecipe(
            String id,
            String[] shape,
            Object... ingredients) {

        ShapedRecipe recipe =
                new ShapedRecipe(weaponRecipes.get(id), weapon(id));

        recipe.shape(shape);

        for (int i = 0; i < ingredients.length; i += 2) {

            recipe.setIngredient(
                    (Character) ingredients[i],
                    (Material) ingredients[i + 1]
            );
        }

        Bukkit.addRecipe(recipe);
    }

    public Map<String, NamespacedKey> weaponRecipes() {
        return Collections.unmodifiableMap(weaponRecipes);
    }
}
