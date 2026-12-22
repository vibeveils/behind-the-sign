package io.github.behindthesign;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Finds the container that a targeted sign or item frame is attached to. */
final class AttachedContainer {
	private AttachedContainer() {
	}

	/** Returns a hit on the container behind the target, or null if the target isn't attached to one. */
	static @Nullable BlockHitResult find(Level level, @Nullable HitResult target) {
		if (target instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof ItemFrame frame) {
			// Direction points out of the block the frame hangs on
			return hitContainer(level, frame.blockPosition(), frame.getDirection().getOpposite(), target.getLocation());
		}

		if (target instanceof BlockHitResult blockHit && blockHit.getType() == HitResult.Type.BLOCK) {
			return findBehindSign(level, blockHit.getBlockPos(), target.getLocation());
		}

		return null;
	}

	private static @Nullable BlockHitResult findBehindSign(Level level, BlockPos pos, Vec3 location) {
		BlockState state = level.getBlockState(pos);
		Block block = state.getBlock();

		if (block instanceof WallSignBlock) {
			return hitContainer(level, pos, state.getValue(WallSignBlock.FACING).getOpposite(), location);
		} else if (block instanceof StandingSignBlock) {
			return hitContainer(level, pos, Direction.DOWN, location);
		} else if (block instanceof CeilingHangingSignBlock) {
			return hitContainer(level, pos, Direction.UP, location);
		} else if (block instanceof WallHangingSignBlock) {
			// The bracket runs sideways and may touch a container at both ends: use the one nearer the crosshair
			Direction side = state.getValue(WallHangingSignBlock.FACING).getClockWise();
			BlockHitResult first = hitContainer(level, pos, side, location);
			BlockHitResult second = hitContainer(level, pos, side.getOpposite(), location);

			if (first == null || second == null) {
				return first != null ? first : second;
			}

			return first.getLocation().distanceToSqr(location) <= second.getLocation().distanceToSqr(location) ? first : second;
		}

		return null;
	}

	private static @Nullable BlockHitResult hitContainer(Level level, BlockPos attachmentPos, Direction toContainer, Vec3 location) {
		BlockPos pos = attachmentPos.relative(toContainer);

		if (!isContainer(level, pos)) {
			return null;
		}

		// Servers reject hits that lie outside the clicked block, so move the hit onto the container's surface
		Vec3 onContainer = new Vec3(
				Math.clamp(location.x, pos.getX(), pos.getX() + 1.0),
				Math.clamp(location.y, pos.getY(), pos.getY() + 1.0),
				Math.clamp(location.z, pos.getZ(), pos.getZ() + 1.0)
		);
		return new BlockHitResult(onContainer, toContainer.getOpposite(), pos, false);
	}

	private static boolean isContainer(Level level, BlockPos pos) {
		Block block = level.getBlockState(pos).getBlock();

		// Ender chests have a screen but don't expose it on their block entity. Lecterns do, but only hold a book.
		return block instanceof EnderChestBlock
				|| level.getBlockEntity(pos) instanceof MenuProvider && !(block instanceof LecternBlock);
	}
}
