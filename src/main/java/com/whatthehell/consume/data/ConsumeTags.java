package com.whatthehell.consume.data;
import com.whatthehell.consume.ConsumeMod;
import net.minecraft.entity.EntityType;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
public final class ConsumeTags { private ConsumeTags(){} public static final TagKey<EntityType<?>> PROTECTED_ENTITIES = TagKey.of(RegistryKeys.ENTITY_TYPE, ConsumeMod.id("consume_protected")); }
