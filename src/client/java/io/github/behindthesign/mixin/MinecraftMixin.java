package io.github.behindthesign.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.client.Minecraft;

import io.github.behindthesign.UseHandler;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
	@WrapMethod(method = "startUseItem")
	private void behindthesign$useContainerBehindAttachment(Operation<Void> original) {
		UseHandler.use((Minecraft) (Object) this, () -> original.call());
	}
}
