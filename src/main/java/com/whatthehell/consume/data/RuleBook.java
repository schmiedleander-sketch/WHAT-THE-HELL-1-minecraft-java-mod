package com.whatthehell.consume.data;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.whatthehell.consume.ConsumeMod;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import java.io.InputStreamReader;
import java.util.*;

/** Reloadable datapack rules. A rule filename is not significant; its `id` is. */
public final class RuleBook {
  public record Rule(int nutrition, float saturation, int cooldownTicks, String effect, int effectTicks, int effectAmplifier, boolean dangerous) {
    static final Rule DEFAULT = new Rule(1, .1f, 12, "", 0, 0, false);
  }
  private static volatile Map<Identifier, Rule> blocks = Map.of(), entities = Map.of(), items = Map.of();
  public static Rule block(Identifier id) { return blocks.getOrDefault(id, Rule.DEFAULT); }
  public static Rule entity(Identifier id) { return entities.getOrDefault(id, Rule.DEFAULT); }
  public static Rule item(Identifier id) { return items.getOrDefault(id, Rule.DEFAULT); }
  public static void reload(ResourceManager manager) {
    blocks = read(manager, "consume_rules/blocks"); entities = read(manager, "consume_rules/entities"); items = read(manager, "consume_rules/items");
  }
  private static Map<Identifier, Rule> read(ResourceManager manager, String directory) {
    Map<Identifier, Rule> loaded = new HashMap<>();
    manager.findResources(directory, p -> p.getPath().endsWith(".json")).forEach((path, resource) -> parse(resource).ifPresent(pair -> loaded.put(pair.id, pair.rule)));
    return Map.copyOf(loaded);
  }
  private record Pair(Identifier id, Rule rule) {}
  private static Optional<Pair> parse(Resource resource) {
    try (var reader = new InputStreamReader(resource.getInputStream())) {
      JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
      Identifier id = Identifier.of(json.get("id").getAsString());
      return Optional.of(new Pair(id, new Rule(i(json,"nutrition",1), f(json,"saturation",.1f), i(json,"cooldown_ticks",12), s(json,"effect"), i(json,"effect_ticks",0), i(json,"effect_amplifier",0), b(json,"dangerous"))));
    } catch (Exception ignored) { return Optional.empty(); }
  }
  private static int i(JsonObject o,String n,int d){return o.has(n)?o.get(n).getAsInt():d;} private static float f(JsonObject o,String n,float d){return o.has(n)?o.get(n).getAsFloat():d;} private static String s(JsonObject o,String n){return o.has(n)?o.get(n).getAsString():"";} private static boolean b(JsonObject o,String n){return o.has(n)&&o.get(n).getAsBoolean();}
}
