package net.onewaycraft.oneWayLogger.module.death;

import net.onewaycraft.oneWayLogger.OneWayLogger;
import net.onewaycraft.oneWayLogger.module.AbstractLogModule;
import net.onewaycraft.oneWayLogger.storage.AsyncStorageWriter;
import net.onewaycraft.oneWayLogger.storage.LogType;
import net.onewaycraft.oneWayLogger.util.ComponentUtil;
import net.onewaycraft.oneWayLogger.util.JsonUtil;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class DeathModule extends AbstractLogModule {

    public DeathModule(OneWayLogger plugin, AsyncStorageWriter writer) {
        super(plugin, writer);
    }

    @Override
    public String getName() {
        return "death";
    }

    @Override
    public List<LogType> getLogTypes() {
        return List.of(LogType.DEATH);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        EntityDamageEvent lastDamage = player.getLastDamageCause();

        String cause = lastDamage != null ? lastDamage.getCause().name() : "UNKNOWN";
        String killerName = "";
        String killerType = "";
        String weapon = "";
        double finalDamage = lastDamage != null ? lastDamage.getFinalDamage() : 0;

        if (lastDamage instanceof EntityDamageByEntityEvent edbe) {
            Entity damager = edbe.getDamager();

            if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Entity shooter) {
                killerType = damager.getType().name();
                damager = shooter;
            }

            killerName = damager.getName();
            if (killerType.isEmpty()) {
                killerType = damager.getType().name();
            }

            if (damager instanceof Player killerPlayer) {
                ItemStack mainHand = killerPlayer.getInventory().getItemInMainHand();
                if (!mainHand.getType().isAir()) {
                    weapon = mainHand.getType().name();
                }
            }
        }

        String deathMsg = event.deathMessage() != null
                ? ComponentUtil.toPlainText(event.deathMessage())
                : "";

        int droppedExp = event.getDroppedExp();
        int dropsCount = event.getDrops().size();

        JsonUtil.Builder extra = JsonUtil.builder()
                .put("cause", cause)
                .put("killer", killerName)
                .put("killer_type", killerType)
                .put("weapon", weapon)
                .put("damage", String.format("%.1f", finalDamage))
                .put("message", deathMsg)
                .put("dropped_exp", String.valueOf(droppedExp))
                .put("drops_count", String.valueOf(dropsCount))
                .put("keep_inventory", String.valueOf(event.getKeepInventory()));

        log(LogType.DEATH, player, player.getLocation(), extra);
    }
}
