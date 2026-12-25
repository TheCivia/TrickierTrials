package de.t14d3.trickiertrials;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTransformEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public class TrialDeathListener implements Listener {

    static final NamespacedKey KEY = new NamespacedKey("trickiertrials", "trialspawned");

    @EventHandler
    public void onMobDeath(EntityDeathEvent event) {
        if (event.getEntity().getPersistentDataContainer().has(KEY, PersistentDataType.INTEGER)) {
            event.getDrops().removeIf(item -> item.getType() != Material.BREEZE_ROD && item.getType() != Material.ROTTEN_FLESH && item.getType() != Material.BONE && item.getType() != Material.ARROW);
        }
    }

    // A conversion (zombie/husk -> drowned, husk -> zombie, skeleton -> stray, zombie villager
    // -> villager, piglin -> zombified) creates a new entity without the old PDC, while the
    // equipment is carried over. Without the tag the drop filter above would not apply.
    // SPLIT is left out: small slimes from a trial slime keep their vanilla slimeball drop.
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTransform(EntityTransformEvent event) {
        if (event.getTransformReason() == EntityTransformEvent.TransformReason.SPLIT) return;
        PersistentDataContainer source = event.getEntity().getPersistentDataContainer();
        Integer value = source.get(KEY, PersistentDataType.INTEGER);
        if (value == null) return;
        for (Entity transformed : event.getTransformedEntities()) {
            transformed.getPersistentDataContainer().set(KEY, PersistentDataType.INTEGER, value);
        }
    }
}
