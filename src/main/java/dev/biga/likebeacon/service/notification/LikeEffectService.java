package dev.biga.likebeacon.service.notification;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;

import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Displays particles, titles, and sounds that accompany Like notifications.
 * All methods must be called on the server main thread.
 */
public class LikeEffectService {

    private static final Logger log = Logger.getLogger(LikeEffectService.class.getName());

    private static final double SPREAD = 0.3;
    private static final double Y_OFFSET = 2.5;
    private static final Title.Times MILESTONE_TITLE_TIMES = Title.Times.times(
            Duration.ofMillis(250), Duration.ofSeconds(2), Duration.ofMillis(500));

    private final FileConfiguration config;

    public LikeEffectService(FileConfiguration config) {
        this.config = config;
    }

    /** Shows the shared recipient effect once per delivered notification. */
    public void showReceivedLikeEffect(Player target) {
        if (!config.getBoolean("effects.received.enabled", true))
            return;
        showEffect(target, Particle.HEART, 3);
        showEffect(target, Particle.FIREWORK, 10);
    }

    /**
     * Shows a title and plays a sound to a player who reached a milestone. The
     * received-Like particles are already shown by the same Like's notification,
     * so none are added here.
     */
    public void showMilestoneEffect(Player player, Component title, Component subtitle) {
        if (!player.isOnline())
            return;
        if (config.getBoolean("effects.milestones.title", true))
            player.showTitle(Title.title(title, subtitle, MILESTONE_TITLE_TIMES));
        if (config.getBoolean("effects.milestones.sound", true))
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
    }

    // ── Internal helpers ─────────────────────────────────────────────────────

    private void showEffect(Player player, Particle particle, int count) {
        if (!player.isOnline())
            return;
        try {
            Location loc = player.getLocation().add(0, Y_OFFSET, 0);
            player.getWorld().spawnParticle(particle, loc, count, SPREAD, SPREAD, SPREAD, 0.0);
        } catch (Exception e) {
            log.log(Level.WARNING, "Failed to show particle effect for " + player.getName(), e);
        }
    }
}
