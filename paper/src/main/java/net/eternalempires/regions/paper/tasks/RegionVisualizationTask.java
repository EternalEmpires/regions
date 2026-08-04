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

package net.eternalempires.regions.paper.tasks;

import com.google.inject.Singleton;
import net.eternalempires.regions.paper.command.RegionCommand;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Singleton
public class RegionVisualizationTask implements Runnable {

    private final Particle.DustOptions dust;

    public RegionVisualizationTask() {
        this.dust = new Particle.DustOptions(
                Color.fromRGB(22, 212, 76), 3);
    }

    @Override
    public void run() {
        RegionCommand.VISUALIZING.keySet().removeIf(uuid -> Bukkit.getPlayer(uuid) == null);

        RegionCommand.VISUALIZING.keySet().forEach(uuid -> {
            Player player = Bukkit.getPlayer(uuid);

            if (player == null) {
                RegionCommand.VISUALIZING.remove(uuid);

                return;
            }

            RegionCommand.VISUALIZING.get(uuid).forEach(region -> {
                List<Block> border = new ArrayList<>();

                region.getParts().forEach(part -> {
                    for (int x = part.getStartX(); x <= part.getEndX(); x++) {
                        for (int z = part.getStartZ(); z <= part.getEndZ(); z++) {
                            Block block = Bukkit.getWorld(part.getWorld()).getBlockAt(x, 80, z);

                            border.add(block);
                        }
                    }
                });

                border.stream().filter(block -> {
                    return Stream.of(BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST, BlockFace.NORTH_EAST,
                            BlockFace.NORTH_WEST, BlockFace.SOUTH_EAST, BlockFace.SOUTH_WEST).anyMatch(blockFace -> !border.contains(block.getRelative(blockFace)));
                }).forEach(block -> {
                    Location location = block.getLocation().add(.5, 0, .5);

                    location.setY(block.getWorld().getHighestBlockYAt(block.getLocation()));

                    for (int y = player.getLocation().blockY() - 6; y < player.getLocation().blockY() + 6; y++) {
                        location.setY(y);

                        player.spawnParticle(Particle.REDSTONE, location, 1, dust);
                    }
                });
            });
        });
    }
}
