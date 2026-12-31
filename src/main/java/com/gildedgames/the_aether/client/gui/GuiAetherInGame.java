package com.gildedgames.the_aether.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderBlockOverlayEvent;
import net.minecraftforge.client.event.RenderBlockOverlayEvent.OverlayType;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import com.gildedgames.the_aether.client.overlay.AetherOverlay;
import com.gildedgames.the_aether.items.ItemsAether;
import com.gildedgames.the_aether.player.PlayerAether;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class GuiAetherInGame extends Gui {

	private Minecraft mc;
	private java.lang.ref.WeakReference<net.minecraft.entity.player.EntityPlayer> cachedPlayer;
	private java.lang.ref.WeakReference<PlayerAether> cachedPlayerAether;

	public GuiAetherInGame(Minecraft mc) {
		super();
		this.mc = mc;
	}

	private PlayerAether getCachedPlayerAether() {
		net.minecraft.entity.player.EntityPlayer ep = this.mc.thePlayer;
		if (ep == null) {
			this.cachedPlayer = null;
			this.cachedPlayerAether = null;
			return null;
		}
		if (this.cachedPlayer != null && this.cachedPlayer.get() == ep && this.cachedPlayerAether != null) {
			PlayerAether cached = this.cachedPlayerAether.get();
			if (cached != null) {
				return cached;
			}
		}
		PlayerAether resolved = PlayerAether.get(ep);
		if (resolved != null) {
			this.cachedPlayer = new java.lang.ref.WeakReference<>(ep);
			this.cachedPlayerAether = new java.lang.ref.WeakReference<>(resolved);
		}
		return resolved;
	}

	@SubscribeEvent
	public void onRenderBlockOverlay(RenderBlockOverlayEvent event) {
		if (event.overlayType == OverlayType.FIRE && mc.thePlayer != null) {
			PlayerAether player = getCachedPlayerAether();
			if (player == null) {
				return;
			}

			if (player.getAccessoryInventory().isWearingPhoenixSet()) {
				event.setCanceled(true);
			} else if (player.getAccessoryInventory().isWearingAmplifiedPhoenixSet()) {
				event.setCanceled(true);
			} else if (player.getAccessoryInventory().isWearingPhoenixComboSet()) {
				event.setCanceled(true);
			} else if (player.getAccessoryInventory().wearingAccessory(ItemsAether.repulsion_shield)) {
				event.setCanceled(true);
			}
		}
	}

	@SubscribeEvent
	public void onRenderGui(RenderGameOverlayEvent event) {
		if (event.isCancelable() || event.type != ElementType.TEXT) {
			return;
		}

		PlayerAether player = getCachedPlayerAether();
		if (player == null) {
			return;
		}

		if (player.getEntity() != null) {
			if (player.isCured()) {
				AetherOverlay.renderCure(this.mc);
			}
			if (player.poisonTime > 0) {
				AetherOverlay.renderPoison(this.mc);
			}
			if (this.mc.thePlayer.isInsideOfMaterial(net.minecraft.block.material.Material.water)) {
				AetherOverlay.renderIronBubble(this.mc);
			}
			if (player.getHammerCooldown() > 0) {
				AetherOverlay.renderCooldown(this.mc);
			}
			if (this.mc.thePlayer.ridingEntity != null) {
				AetherOverlay.renderJumps(this.mc);
			}
			if (player.getFocusedBoss() != null) {
				AetherOverlay.renderBossHP(this.mc);
			}
		}

		float portalTime = player.prevTimeInPortal + (player.timeInPortal - player.prevTimeInPortal) * event.partialTicks;

		if (portalTime > 0.0F) {
			AetherOverlay.renderAetherPortal(portalTime, new ScaledResolution(this.mc, this.mc.displayWidth, this.mc.displayHeight));
		}
	}

}
