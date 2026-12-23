# LikeBeacon

<p align="left">
  <img src="docs/assets/icon.png" alt="LikeBeacon icon" width="128">
</p>


LikeBeacon is a Minecraft Paper plugin for sharing appreciation in your community. Players can send a Like with a message, react to chat, and revisit positive moments in one shared feed.

![LikeBeacon plugin demo](docs/assets/demo.gif)

## What players can do

- **Send a Like** — thank another player with `/like <player> <message>`.
- **Like a chat message** — click the `[♡]` shown beside eligible messages.
- **React again from the feed** — open `/like feed` and click a heart on any direct Like or liked chat message.
- **Celebrate the community** — browse rankings with `/like ranking` and personal activity with `/like mine`.

The first Like on a chat message adds it to the shared feed. Messages nobody Likes are never stored. Successful Likes provide immediate feedback, notify the recipient, and can play heart and firework particles. Popular items and players are announced to the whole server; see [Notifications](#notifications) for who receives what.

## Book UI

The feed, rankings, and personal statistics use Minecraft's native book UI.

### Feed

`/like feed` brings direct Likes and liked chat messages together, with reaction counts and clickable hearts.

![Unified Like feed in the Minecraft book UI](docs/assets/book-feed.png)

### Rankings

`/like ranking` shows top receivers, top direct-Like senders, and the community's most-reacted items.

![Top Received ranking](docs/assets/book-ranking1.png)
![Top Givers ranking](docs/assets/book-ranking2.png)
![Popular Likes ranking](docs/assets/book-ranking3.png)

### Personal statistics

`/like mine` summarizes the Likes you have received, sent, and reacted to, plus your most-liked item and recent activity.

![Personal Like statistics summary](docs/assets/book-mine1.png)
![Recently received Likes](docs/assets/book-mine2.png)
![Recently sent Likes](docs/assets/book-mine3.png)

## Built for server communities

- Spam protection with a daily direct-Like limit and per-player-pair cooldown
- English and Japanese messages selected from each player's client locale
- Compatibility-minded chat integration that preserves existing formatting
- Clickable controls, with optional display codes for clients that cannot use chat click events
- SQLite persistence and `server-id` isolation for multi-server networks
- Configurable effects and aggregated notifications to reduce chat noise

## Installation

### Requirements

LikeBeacon is a Paper-only, server-side plugin. It does not currently support
Spigot, Bukkit, or Folia.

| Paper / Minecraft | Java runtime | Release-test coverage |
| --- | --- | --- |
| 1.21.4–1.21.11 | Java 21 | Paper 1.21.4 build 232 and Paper 1.21.11 build 132 |
| 26.3 | Java 25 | Paper 26.3 build 206 |

The 1.21.x support range is tested at its oldest and newest supported versions.
Versions outside the ranges above are not currently supported. The plugin JAR
is compiled for Java 21; Paper 26.3 itself requires Java 25 at runtime.

LikeBeacon has no required plugin dependencies. The SQLite JDBC driver is
included in the release JAR.

### Steps

1. Download the latest release JAR.
2. Copy it into the server's `plugins/` directory.
3. Start or restart the server.
4. Optionally edit `plugins/LikeBeacon/config.yml`, then restart or reload the plugin.

## Commands

All commands require `likebeacon.use`, which is granted to all players by default.

| Command | What it does |
| --- | --- |
| `/like <player> <message...>` | Send a direct Like |
| `/like #<code>` | Like a pending chat message or react to a feed item |
| `/like feed` | Open the shared feed |
| `/like ranking` | Open community rankings |
| `/like mine` | View your personal statistics |
| `/like log` | Show the five most recent feed items and their display codes in chat |
| `/like notify [on\|off]` | Show or change whether you see milestone announcements |

Tab completion includes subcommands, online players, and recent display codes after entering or selecting `#`. Subcommand names such as `feed` and `notify` take priority over player names, so a player with one of those names cannot receive a direct Like through `/like`.

### Permissions

| Permission | Default | Purpose |
| --- | --- | --- |
| `likebeacon.use` | Everyone | Use all `/like` commands |
| `likebeacon.limit.bypass` | Operators | Bypass the daily direct-Like limit |

## Configuration

LikeBeacon creates `plugins/LikeBeacon/config.yml` on first run. The defaults work without any setup; these options let server owners adjust moderation, presentation, and chat behavior.

### Limits and storage

| Key | Default | Purpose |
| --- | --- | --- |
| `server-id` | `default` | Keeps Like data separate between servers sharing a network |
| `limits.dailyDirectLikeLimit` | `20` | Direct Likes each player may send per UTC day |
| `limits.pairCooldownSeconds` | `60` | Seconds before a player may directly Like the same recipient again |
| `recent.bufferSize` | `100` | Recent feed items kept in memory after startup |
| `reason.maxLength` | `48` | Maximum direct-Like message length |

The daily limit can be bypassed with `likebeacon.limit.bypass`. Pair cooldowns reset when the server restarts.

### Presentation and notifications

| Key | Default | Purpose |
| --- | --- | --- |
| `item.prefix` | `""` | Optional prefix for direct-Like announcements and recipient notifications |
| `item.showDisplayCode` | `false` | Show reaction codes in regular messages and feedback |
| `effects.received.enabled` | `true` | Show heart and firework particles to players who receive a Like |
| `effects.milestones.title` | `true` | Show a title to a player who reaches a received-Like milestone |
| `effects.milestones.sound` | `true` | Play a sound to a player who reaches a received-Like milestone |
| `notifications.reactionAggregation.enabled` | `true` | Combine reactions to the same feed item into fewer notifications |
| `notifications.reactionAggregation.quietSeconds` | `3` | Send a batch after this many seconds without another reaction |
| `notifications.reactionAggregation.maxWaitSeconds` | `10` | Maximum time to wait before sending a batch |

Effects never affect text notifications.

### Milestone announcements

| Key | Default | Purpose |
| --- | --- | --- |
| `notifications.milestones.enabled` | `true` | Announce Like milestones for feed items and players |
| `notifications.milestones.minIntervalSeconds` | `60` | Minimum seconds between milestone announcements; announcements inside the interval are skipped |
| `notifications.milestones.item.thresholds` | `[5, 10, 20]` | Like counts that trigger an announcement when an item reaches exactly that value |
| `notifications.milestones.item.directMinThreshold` | `10` | Skip thresholds below this value for direct Likes, which are already announced when sent |
| `notifications.milestones.item.maxItemAgeHours` | `24` | Do not announce items older than this many hours; `0` removes the limit |
| `notifications.milestones.player.thresholds` | `[30, 100, 300, 1000]` | Total received Likes that trigger an announcement when a player reaches exactly that value |

Thresholds must be whole numbers of 2 or more; invalid values are ignored with a warning in the server log. A direct Like's count includes the sender's initial Like, matching the `[♡N]` count shown in the feed.

The defaults are tuned for servers with about 10–30 players and lean toward fewer announcements. An item can collect at most one Like per player, so item thresholds above your player count are never reached. Every player starts at zero when LikeBeacon is installed, so low player thresholds announce many players at once during the first days. Starting points for other sizes:

| Server size | `item.thresholds` | `player.thresholds` |
| --- | --- | --- |
| Up to 10 players | `[3, 5, 10]` | `[10, 30, 100]` |
| About 10–30 players (default) | `[5, 10, 20]` | `[30, 100, 300, 1000]` |
| More than 30 players | `[10, 20, 50]` | `[50, 200, 500, 2000]` |

### Chat Likes

| Key | Default | Purpose |
| --- | --- | --- |
| `chat.enabled` | `true` | Add Like controls to eligible chat messages |
| `chat.minLength` | `5` | Minimum plain-text message length eligible for a Like |
| `chat.pendingBufferSize` | `30` | Unliked chat messages retained temporarily in memory |
| `chat.maxStoredLength` | `100` | Maximum length stored after a chat message receives its first Like |

Stored chat text is limited to 1–100 user-perceived characters. Line breaks are replaced with spaces and truncated text ends with `…`.

Language is selected automatically from the player's Minecraft locale. `en_US` and `ja_JP` are included; all other locales fall back to English.

## Behavior notes

### Chat compatibility

LikeBeacon adds its control to the `ChatRenderer` already installed on Paper's `AsyncChatEvent`, so formatting from preceding chat plugins is preserved. Authors do not see a Like control on their own messages.

Paper cannot universally identify staff, party, guild, or local channels. If another plugin uses private channels or replaces the renderer later in the event pipeline, test the combination on your server or set `chat.enabled: false`.

Pending chat messages exist only in memory. The first reaction saves the message and reaction together in SQLite; messages that leave the pending buffer without a Like are never stored.

### Display codes

Clickable hearts work even when codes are hidden. For Bedrock/Geyser players or other clients that cannot use click events, enable:

```yaml
item:
  showDisplayCode: true
```

Players can then enter `/like #<code>` instead. `/like log` always shows codes, regardless of this setting.

Manual codes refer to the 100 most recent saved items on this server and currently buffered chat messages. Codes can be reused after leaving these windows; use `/like log` to find a current code. Clickable hearts identify the exact displayed item, so reusing a short code does not redirect a heart to another item.

![Display code shown next to a Like reaction control](docs/assets/display-code.png)

### Notifications

Every Like is confirmed to the player who sent it and delivered to its recipient. Other players hear about Likes only when a direct Like is sent or when an item or player reaches a milestone, so chat stays readable. The table shows who receives what for each event.

| Event | Player who Liked | Recipient | Everyone else |
| --- | --- | --- | --- |
| Direct Like sent | Confirmation | Notification | Announcement with `[♡]` |
| First Like on a chat message | Confirmation | Notification | — |
| Like on an existing feed item | Confirmation | Notification (can be grouped) | — |
| Item reaches a Like milestone | Announcement with `[♡N]` | — | Announcement with `[♡N]` |
| Player reaches a received-Like milestone | Announcement | Congratulation with title and sound | Announcement |

- **Grouping** — Likes on the same item that arrive close together are sent to the recipient as one notification. The player who Liked is always confirmed immediately. See [Presentation and notifications](#presentation-and-notifications).
- **Order** — Milestone announcements are sent after the recipient's notification for the same Likes.
- **Rate limit** — Milestone announcements are spaced by a minimum interval. Skipped announcements are not sent later, but the recipient's congratulation still is. See [Milestone announcements](#milestone-announcements).
- **Direct Like reactions** — For a direct Like from A to B, B is the recipient of later reactions; A is not notified.
- **Opting out** — Players can stop milestone announcements with `/like notify off`. Direct Like announcements still arrive, because they are how other players discover a Like and react to it. Confirmations, notifications for Likes they receive, and their own milestone congratulations also still arrive. The choice is saved per server.

![Notifications](docs/assets/notification.png)

### Statistics

- **Received** — reactions on the player's direct Likes and chat items
- **Sent** — direct Likes started by the player
- **Reacted** — reactions made by the player, including a direct Like's initial reaction

## Troubleshooting

### The `[♡]` control does not appear

Check that `chat.enabled` is `true`, that the message meets `chat.minLength`, and that you are viewing another player's message. If a chat plugin replaces the renderer or routes the message through a private channel, the plugins may not be compatible for that channel.

### A code no longer works

Only the latest `chat.pendingBufferSize` unliked messages remain available. When an older message leaves that buffer, its code may be reused and the message cannot be liked unless it had already entered the feed.

### Japanese text is garbled

Translation files are UTF-8. Check the server console and log encoding (for example, `-Dfile.encoding=UTF-8`) and the client or resource-pack font.

### Configuration changes are not applied

Restart the server or reload the plugin after editing `config.yml`.

### Where is Like data stored?

Data is stored in `plugins/LikeBeacon/likebeacon.db`. To reset it, stop the server and delete that file; LikeBeacon creates a new database on the next startup. Changing `server-id` selects a separate logical data set without deleting the existing one.

## Anonymous metrics

LikeBeacon uses [bStats](https://bstats.org/plugin/bukkit/LikeBeacon/34704) for anonymous environment and usage statistics such as plugin, server, Java, and operating-system versions and player count. It does not send player names or UUIDs, chat content, Like messages, `server-id`, or server addresses.

Server owners can disable bStats globally with `enabled: false` in `plugins/bStats/config.yml`. See the [bStats information for server owners](https://bstats.org/docs/server-owners).

## Development

Build the plugin with Java 21 or later:

```bash
./gradlew build
```

The shaded JAR, including the SQLite JDBC driver, is written to `build/libs/LikeBeacon-<version>.jar`.

For local testing, `./gradlew deployToTestServer` copies the JAR and a fresh config to `paper-test/plugins/`. Test each supported Paper line with the Java runtime shown in the compatibility table, and use at least two Minecraft accounts to exercise multiplayer interactions.

### Release

1. Update `version` in `gradle.properties` and merge the change into `main`.
2. Confirm that the `CI` workflow succeeds on `main`.
3. Open **Actions > Release > Run workflow**, select `main`, and enter the same version without the `v` prefix.
4. Edit the generated draft release notes and publish the draft manually.

The release workflow always creates a draft so that the release notes can be reviewed before anything is published. It runs the tests, builds both the standard JAR and the Shadow JAR, creates a `v<version>` tag and GitHub Release, and attaches only `LikeBeacon-<version>.jar` and its SHA-256 checksum. The standard JAR is intentionally not published because it does not bundle the plugin's runtime dependencies.

Publishing the GitHub release starts the marketplace workflow. That workflow verifies the release checksum, registers the GitHub Release Asset as Hangar's external download, and uploads the same verified JAR to Modrinth. See [release automation](docs/release-automation.md) for the required secrets, metadata, recovery procedure, and current prerelease policy.

Release notes are generated from merged pull requests and grouped according to `.github/release.yml`. Apply the `skip-changelog` label to omit a pull request from the notes.

## Support

Report bugs and request features through [GitHub Issues](https://github.com/biga816/likebeacon/issues). Bug reports should include the server and LikeBeacon versions, installed plugins, reproduction steps, and relevant logs.

## License

LikeBeacon is available under the [MIT License](LICENSE). Its release JAR also bundles bStats Metrics, SQLite JDBC, and SLF4J API; their licenses and attribution notices are documented in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md). Copies of LikeBeacon's license and the third-party notices are included in the JAR under `META-INF/`.
