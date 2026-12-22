package io.github.behindthesign;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Decides what a press of the use key acts on. */
public final class UseHandler {
	private UseHandler() {
	}

	public static void use(Minecraft minecraft, Runnable vanillaUse) {
		LocalPlayer player = minecraft.player;
		HitResult target = minecraft.hitResult;
		BlockHitResult container = player == null || minecraft.level == null
				? null
				: AttachedContainer.find(minecraft.level, target);

		if (container == null) {
			vanillaUse.run();
			return;
		}

		// While sneaking with something in hand, the game uses the item and ignores the block
		boolean blockUseSuppressed = player.isSecondaryUseActive()
				&& !(player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty());

		if (BehindTheSignClient.wantsAttachment(player)) {
			if (blockUseSuppressed && target instanceof BlockHitResult) {
				useWithoutSneaking(player, vanillaUse);
			} else {
				vanillaUse.run();
			}
		} else if (blockUseSuppressed) {
			// Only reachable with a custom key bound: leave sneak-placing alone
			vanillaUse.run();
		} else {
			minecraft.hitResult = container;

			try {
				vanillaUse.run();
			} finally {
				if (minecraft.hitResult == container) {
					minecraft.hitResult = target;
				}
			}
		}
	}

	/** Lets dyes, ink sacs and honeycomb reach a sign by standing up, for both client and server, for one click. */
	private static void useWithoutSneaking(LocalPlayer player, Runnable vanillaUse) {
		Input held = player.input.keyPresses;
		Input standing = new Input(
				held.forward(), held.backward(), held.left(), held.right(), held.jump(), false, held.sprint()
		);

		player.input.keyPresses = standing;
		player.connection.send(new ServerboundPlayerInputPacket(standing));

		try {
			vanillaUse.run();
		} finally {
			player.input.keyPresses = held;
			player.connection.send(new ServerboundPlayerInputPacket(held));
		}
	}
}
