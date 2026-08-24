package com.whatthehell.consume.service;

import com.whatthehell.consume.data.ConsumeTags;
import com.whatthehell.consume.data.RuleBook;
import net.minecraft.block.BlockState;
import net.minecraft.entity.*;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.*;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.registry.Registries;

/** All mutations happen on the logical server; client packets only request an attempt. */
public final class ConsumeManager {
 public static final ConsumeManager INSTANCE = new ConsumeManager();
 private static final double RANGE = 5.0; private static final float MAX_HARDNESS = 8f; private static final float LARGE_HEALTH = 30f;
 private ConsumeManager() {}
 public void consume(ServerPlayerEntity player) {
  if (player.isSpectator()) return;
  if (!player.getAbilities().allowModifyWorld && !player.hasPermissionLevel(2)) { fail(player,"consume.failure.permission"); return; }
  if (player.getItemCooldownManager().isCoolingDown(player.getMainHandStack().getItem())) { fail(player,"consume.failure.cooldown"); return; }
  Entity entity = targetEntity(player);
  if (entity != null) { consumeEntity(player, entity); return; }
  HitResult hit = player.raycast(RANGE, 0, false);
  if (hit instanceof BlockHitResult blockHit) consumeBlock(player, blockHit); else fail(player,"consume.failure.no_target");
 }
 private Entity targetEntity(ServerPlayerEntity player) {
  Vec3d start=player.getEyePos(), end=start.add(player.getRotationVec(1).multiply(RANGE));
  return player.getWorld().getOtherEntities(player, new Box(start,end).expand(1), e -> !e.isSpectator() && e.canHit()).stream().min(java.util.Comparator.comparingDouble(e -> e.getPos().squaredDistanceTo(end))).orElse(null);
 }
 private void consumeBlock(ServerPlayerEntity p, BlockHitResult hit) {
  BlockState state=p.getWorld().getBlockState(hit.getBlockPos());
  if (state.isAir()) { fail(p,"consume.failure.no_target"); return; }
  if (state.getHardness(p.getWorld(),hit.getBlockPos()) < 0 || state.getHardness(p.getWorld(),hit.getBlockPos()) > MAX_HARDNESS) { fail(p,"consume.failure.hardness"); return; }
  RuleBook.Rule r=RuleBook.block(Registries.BLOCK.getId(state.getBlock()));
  p.getWorld().breakBlock(hit.getBlockPos(), true, p); apply(p,r); success(p);
 }
 private void consumeEntity(ServerPlayerEntity p, Entity e) {
  if (e instanceof PlayerEntity || e.getType().isIn(ConsumeTags.PROTECTED_ENTITIES) || e.getType().getTranslationKey().contains("wither") || e.getType().getTranslationKey().contains("ender_dragon")) { fail(p,"consume.failure.protected"); return; }
  if (e instanceof ItemEntity item) { consumeStack(p,item); return; }
  if (e instanceof LivingEntity living && living.getHealth() > LARGE_HEALTH && !p.isSneaking()) { fail(p,"consume.failure.confirm"); return; }
  RuleBook.Rule r=RuleBook.entity(Registries.ENTITY_TYPE.getId(e.getType()));
  if (e instanceof LivingEntity living && !living.damage(p.getDamageSources().playerAttack(p), Math.max(living.getHealth(), 1))) { fail(p,"consume.failure.resisted"); return; }
  if (!e.isRemoved()) e.discard(); apply(p, r); if (e instanceof PassiveEntity) p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION,100,0)); success(p);
 }
 private void consumeStack(ServerPlayerEntity p, ItemEntity e) { ItemStack s=e.getStack(); if (s.isEmpty()) { fail(p,"consume.failure.no_target"); return; } RuleBook.Rule r=RuleBook.item(Registries.ITEM.getId(s.getItem())); s.decrement(1); if(s.isEmpty())e.discard(); apply(p,r); success(p); }
 private void apply(ServerPlayerEntity p, RuleBook.Rule r) { p.getHungerManager().add(r.nutrition(),r.saturation()); p.getItemCooldownManager().set(p.getMainHandStack().getItem(), r.cooldownTicks()); if(!r.effect().isBlank()) { var effect=net.minecraft.registry.Registries.STATUS_EFFECT.getEntry(net.minecraft.util.Identifier.of(r.effect())); effect.ifPresent(x->p.addStatusEffect(new StatusEffectInstance(x,r.effectTicks(),r.effectAmplifier()))); } if(r.dangerous()) p.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA,100,0)); }
 private void success(ServerPlayerEntity p){p.sendMessage(Text.translatable("consume.success").formatted(Formatting.GREEN),true);p.getWorld().syncWorldEvent(2005,p.getBlockPos(),0);}
 private void fail(ServerPlayerEntity p,String key){p.sendMessage(Text.translatable(key).formatted(Formatting.RED),true);}
}
