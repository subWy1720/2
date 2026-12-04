package net.mcreator.watchoutbro;

import com.mojang.blaze3d.platform.Window;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Draws a full-screen warning image while a Creeper is close to the player. */
public class WatchoutbroClient implements ClientModInitializer {
	public static final String MODID = "watchoutbro";

	private static final Identifier OVERLAY =
			Identifier.fromNamespaceAndPath(MODID, "textures/screens/watchoutbro.png");
	private static final int TEX_W = 1920;
	private static final int TEX_H = 1046;
	/** Same box as the original mod: AABB.ofSize(pos, 12, 12, 12), i.e. +/-6 blocks. */
	private static final double BOX_SIZE = 12.0;

	@Override
	public void onInitializeClient() {
		HudElementRegistry.attachElementBefore(
				VanillaHudElements.CHAT,
				Identifier.fromNamespaceAndPath(MODID, "overlay"),
				WatchoutbroClient::extract);
	}

	private static void extract(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft mc = Minecraft.getInstance();
		Player player = mc.player;
		if (player == null || mc.level == null) return;
		if (!creeperNearby(mc, player)) return;

		Window window = mc.getWindow();
		int w = window.getGuiScaledWidth();
		int h = window.getGuiScaledHeight();
		graphics.blit(RenderPipelines.GUI_TEXTURED, OVERLAY, 0, 0, 0, 0, w, h, TEX_W, TEX_H, TEX_W, TEX_H);
	}

	private static boolean creeperNearby(Minecraft mc, Player player) {
		AABB box = AABB.ofSize(new Vec3(player.getX(), player.getY(), player.getZ()), BOX_SIZE, BOX_SIZE, BOX_SIZE);
		return !mc.level.getEntitiesOfClass(Creeper.class, box).isEmpty();
	}
}
