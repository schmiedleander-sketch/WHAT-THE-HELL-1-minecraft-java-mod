package com.whatthehell.consume.client;
import com.whatthehell.consume.ConsumeMod;
import com.whatthehell.consume.network.ConsumePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.option.KeyBinding;
import org.lwjgl.glfw.GLFW;
/** Client provides intent and a small target HUD; validation remains exclusively server-side. */
public final class ConsumeClient implements ClientModInitializer {
 private static KeyBinding consume;
 @Override public void onInitializeClient() {
  consume=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.whatthehell.consume", GLFW.GLFW_KEY_G, "category.whatthehell.consume"));
  ClientTickEvents.END_CLIENT_TICK.register(client -> { while(consume.wasPressed() && client.player != null) ClientPlayNetworking.send(new ConsumePayload()); });
 }
}
