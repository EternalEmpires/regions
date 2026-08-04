/*
 * ETERNAL EMPIRES SOURCE-AVAILABLE LICENSE v1.0
 *
 * Copyright (c) 2026 Jonas Schnell, holder of the "Eternal Empires" trademark.
 * All rights reserved.
 *
 * "Software" means the code, assets, and documentation in this repository.
 * "Contribution" means anything You submit to this or a related Eternal
 * Empires repository. "Official Project" means the Eternal Empires
 * Minecraft server and anything it or its trademark holder officially
 * operates or authorizes in writing.
 *
 * You may view, use, copy, and modify the Software only for private,
 * non-commercial purposes on closed test/development systems not accessible
 * to the public. Any other use, including public servers, commercial use,
 * paid or ad-monetized services, or running a Minecraft server other than
 * the Official Project, is not permitted. Commercial use is reserved
 * exclusively for the Official Project.
 *
 * By submitting a Contribution, You grant the trademark holder an exclusive,
 * worldwide, perpetual, irrevocable, transferable, and sub-licensable right
 * to use, modify, distribute, and commercially exploit the Contribution, to
 * the fullest extent permitted by law, and confirm You hold the rights to
 * grant this. The Contribution becomes part of the Software and is governed
 * by these same terms; no part of the Software may be used, extracted, or
 * licensed on different terms merely because it originates from a
 * Contribution rather than from the trademark holder.
 *
 * "Eternal Empires" and its branding remain the trademark holder's property;
 * this license grants no right to use them beyond describing the Software's
 * origin.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND. TO THE
 * MAXIMUM EXTENT PERMITTED BY LAW, THE TRADEMARK HOLDER AND CONTRIBUTORS
 * ARE NOT LIABLE FOR DAMAGES ARISING FROM THE SOFTWARE, EXCEPT WHERE CAUSED
 * BY INTENT, GROSS NEGLIGENCE, OR RESULTING IN PERSONAL INJURY.
 *
 * This license terminates automatically upon breach; You must then stop
 * using the Software and destroy all copies. Governed by German law,
 * excluding conflict-of-law rules.
 */

package net.eternalempires.regions.paper.command;

import com.google.inject.Singleton;
import net.eternalempires.multilanguage.api.language.Language;
import net.eternalempires.multilanguage.api.language.LanguageProvider;
import net.eternalempires.regions.api.region.Region;
import net.eternalempires.regions.api.region.RegionProvider;
import net.eternalempires.regions.paper.util.BukkitUtil;
import org.bukkit.entity.Player;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.Permission;

import java.util.*;

@Singleton
public class RegionCommand {

    @Command("region")
    @Permission("regions.command.region")
    public static void region(Player player) {
        Language language = LanguageProvider.getInstance().getLanguageByPlayer(player.getUniqueId());

        player.sendMessage(
                language.getTranslation("regions.message.region")
                        .asComponent()
        );
    }

    @Command("region info")
    @Permission("regions.command.region.info")
    public static void info(Player player) {
        Language language = LanguageProvider.getInstance().getLanguageByPlayer(player.getUniqueId());

        List<Region> regions = BukkitUtil.getRegionsAt(player.getLocation());

        if (regions.isEmpty()) {
            player.sendMessage(language.getTranslation("regions.message.region.no-regions")
                    .replace("{x}", player.getLocation().getBlockX())
                    .replace("{y}", player.getLocation().getBlockY())
                    .replace("{z}", player.getLocation().getBlockZ())
                    .asComponent());

            return;
        }

        player.sendMessage(
                language.getTranslation("regions.message.region.info.header")
                        .replace("{amount}", regions.size())
                        .replace("{x}", player.getLocation().getBlockX())
                        .replace("{y}", player.getLocation().getBlockY())
                        .replace("{z}", player.getLocation().getBlockZ())
                        .asComponent()
        );

        regions.forEach(region -> {
            player.sendMessage(
                    language.getTranslation("regions.message.region.info.region")
                            .replace("{id}", region.getId())
                            .replace("{priority}", region.getPriority())
                            .replace("{parts}", region.getParts().size())
                            .asComponent()
            );
        });

        player.sendMessage(
                language.getTranslation("regions.message.region.info.footer")
                        .asComponent()
        );
    }


    public static final Map<UUID, List<Region>> VISUALIZING = new HashMap<>();

    @Command("region visualize")
    @Permission("regions.command.region.visualize")
    public static void visualize(Player player) {
        Language language = LanguageProvider.getInstance().getLanguageByPlayer(player.getUniqueId());

        List<Region> regions = BukkitUtil.getRegionsAt(player.getLocation());

        if (regions.isEmpty()) {
            player.sendMessage(language.getTranslation("regions.message.region.no-regions")
                    .replace("{x}", player.getLocation().getBlockX())
                    .replace("{y}", player.getLocation().getBlockY())
                    .replace("{z}", player.getLocation().getBlockZ())
                    .asComponent());

            return;
        }

        visualize(player, regions.get(0).getId());
    }

    @Command("region visualize <regionId>")
    @Permission("regions.command.region.visualize")
    public static void visualize(Player player, @Argument("regionId") String regionId) {
        Language language = LanguageProvider.getInstance().getLanguageByPlayer(player.getUniqueId());

        if (regionId.length() != 24) {
            player.sendMessage(language.getTranslation("regions.message.region.no-region").replace("{id}", regionId).asComponent());

            return;
        }

        Region region = RegionProvider.getInstance().getRegionById(regionId);

        if (region == null) {
            player.sendMessage(language.getTranslation("regions.message.region.no-region").replace("{id}", regionId).asComponent());

            return;
        }

        List<Region> visualizing = VISUALIZING.getOrDefault(player.getUniqueId(), new ArrayList<>());

        if (visualizing.contains(region)) {
            visualizing.remove(region);

            player.sendMessage(
                    language.getTranslation("regions.message.region.visualize.stop")
                            .replace("{id}", region.getId())
                            .asComponent()
            );
        } else {
            visualizing.add(region);

            player.sendMessage(
                    language.getTranslation("regions.message.region.visualize.stat")
                            .replace("{id}", region.getId())
                            .asComponent()
            );
        }

        VISUALIZING.put(player.getUniqueId(), visualizing);
    }
}
