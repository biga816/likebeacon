package dev.biga.likebeacon.service.notification;

import java.util.UUID;
import java.util.logging.Logger;
import java.util.stream.Stream;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import dev.biga.likebeacon.model.FeedItem;
import dev.biga.likebeacon.service.milestone.BroadcastRateLimiter;
import dev.biga.likebeacon.service.milestone.MilestoneDetector;
import dev.biga.likebeacon.service.support.PlayerNameResolver;
import dev.biga.likebeacon.util.MessageFactory;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

/**
 * Notifies the author and the rest of the server when a Like milestone is reached.
 * All methods must be called on the server main thread.
 */
public final class MilestoneNotifier {

    private static final Logger log = Logger.getLogger(MilestoneNotifier.class.getName());

    private final MessageFactory messageFactory;
    private final LikeEffectService effectService;
    private final PlayerNameResolver playerNameResolver;
    private final MilestoneDetector detector;
    private final BroadcastRateLimiter rateLimiter;

    public MilestoneNotifier(MessageFactory messageFactory, LikeEffectService effectService,
            PlayerNameResolver playerNameResolver, MilestoneDetector detector, BroadcastRateLimiter rateLimiter) {
        this.messageFactory = messageFactory;
        this.effectService = effectService;
        this.playerNameResolver = playerNameResolver;
        this.detector = detector;
        this.rateLimiter = rateLimiter;
    }

    /**
     * Sends a reactable announcement to everyone except the author, when allowed
     * by item age and the server-wide interval. The author is not notified here
     * because the received notification already shows the total count.
     */
    public void notifyItemMilestone(FeedItem item, String initiatorName, long milestone) {
        UUID authorUuid = item.authorUuid();
        if (!detector.isBroadcastable(item, System.currentTimeMillis())) {
            log.fine(() -> "Skipping milestone announcement for old item " + item.itemId());
            return;
        }
        if (!rateLimiter.tryAcquire()) {
            log.fine(() -> "Skipping milestone announcement within minimum interval for item "
                    + item.itemId());
            return;
        }

        Component authorDisplay = text(playerNameResolver.resolve(authorUuid));
        Component initiatorDisplay = text(nameOrResolve(initiatorName, item.initiatorUuid()));
        everyoneExcept(authorUuid).sendMessage(messageFactory.buildItemMilestoneMessage(
                item, initiatorDisplay, authorDisplay, milestone));
    }

    /**
     * Congratulates a player whose received count reached a milestone and, when
     * allowed by the server-wide interval, announces it to everyone else.
     */
    public void notifyPlayerMilestone(UUID playerUuid, long milestone) {
        Player player = Bukkit.getPlayer(playerUuid);
        if (player != null) {
            Component count = text(Long.toString(milestone));
            player.sendMessage(messageFactory.notification(player.locale(),
                    "likebeacon.milestone.player.received", count));
            effectService.showMilestoneEffect(player,
                    Component.text("★ " + milestone).color(NamedTextColor.GOLD),
                    Component.translatable("likebeacon.milestone.player.subtitle", count)
                            .color(NamedTextColor.YELLOW));
        }

        if (!rateLimiter.tryAcquire()) {
            log.fine(() -> "Skipping milestone announcement within minimum interval for player "
                    + playerUuid);
            return;
        }

        everyoneExcept(playerUuid).sendMessage(messageFactory.buildPlayerMilestoneMessage(
                text(playerNameResolver.resolve(playerUuid)), milestone));
    }

    private static Audience everyoneExcept(UUID excludedUuid) {
        return Audience.audience(
                Stream.concat(
                        Bukkit.getOnlinePlayers().stream()
                                .filter(player -> !player.getUniqueId().equals(excludedUuid)),
                        Stream.of(Bukkit.getConsoleSender()))
                        .toList());
    }

    private String nameOrResolve(String name, UUID uuid) {
        return name != null ? name : playerNameResolver.resolve(uuid);
    }

    private static Component text(String value) {
        return Component.text(value).color(NamedTextColor.WHITE);
    }
}
