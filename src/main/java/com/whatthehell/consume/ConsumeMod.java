package com.whatthehell.consume;

import com.whatthehell.consume.data.RuleBook;
import com.whatthehell.consume.network.ConsumePayload;
import com.whatthehell.consume.service.ConsumeManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.util.Identifier;

public final class ConsumeMod implements ModInitializer {
    public static final String MOD_ID = "whatthehell";
    public static Identifier id(String path) { return Identifier.of(MOD_ID, path); }
    @Override public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(ConsumePayload.ID, ConsumePayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ConsumePayload.ID, (payload, context) ->
            context.server().execute(() -> ConsumeManager.INSTANCE.consume(context.player())));
        ServerLifecycleEvents.SERVER_STARTED.register(server -> RuleBook.reload(server.getResourceManager()));
    }
}
