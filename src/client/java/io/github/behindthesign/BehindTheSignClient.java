package io.github.behindthesign;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.LocalPlayer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

public final class BehindTheSignClient implements ClientModInitializer {
	/** Unbound by default, in which case sneaking takes its place. */
	private static final KeyMapping USE_ATTACHMENT = new KeyMapping(
			"key.behindthesign.use_attachment",
			InputConstants.Type.KEYBOARD,
			InputConstants.UNKNOWN.getValue(),
			KeyMapping.Category.MISC
	);

	@Override
	public void onInitializeClient() {
		KeyMappingHelper.registerKeyMapping(USE_ATTACHMENT);
	}

	/** Whether the player is asking for the sign or item frame rather than the container behind it. */
	static boolean wantsAttachment(LocalPlayer player) {
		return USE_ATTACHMENT.isUnbound() ? player.isSecondaryUseActive() : USE_ATTACHMENT.isDown();
	}
}
