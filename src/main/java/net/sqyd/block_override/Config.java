package net.sqyd.block_override;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@EventBusSubscriber(modid = Block_Override.MODID)
public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.ConfigValue<List<? extends com.electronwill.nightconfig.core.Config>> OVERRIDES = BUILDER.comment("Block overrides, breaktime(-1 is bedrock), blast prot, drops and required items").defineListAllowEmpty("overrides", List::of, null, Config::validateOverride);

    static final ModConfigSpec SPEC = BUILDER.build();

    private static volatile Map<Block, Override> overrides = Map.of();

    public record Override(Block block, Float breaktime, Float blast, Item drop, Item tool) {}

    public static Override getOverride(Block block) {
        return overrides.get(block);
    }

    private static boolean validBlock(String value) {
        ResourceLocation id = ResourceLocation.tryParse(value);
        return id != null && BuiltInRegistries.BLOCK.containsKey(id);
    }

    private static boolean validItem(String value) {
        if(value.equals("none")) { return true; }
        ResourceLocation id = ResourceLocation.tryParse(value);
        return id != null && BuiltInRegistries.ITEM.containsKey(id);
    }

    private static boolean validateOverride(Object obj) {
        if(!(obj instanceof UnmodifiableConfig cfg)) { return false; }

        Object idValue = cfg.get("id");
        if(!(idValue instanceof String id) || !validBlock(id)) { return false; }

        Object breakValue = cfg.get("breaktime");
        if(breakValue != null && !(breakValue instanceof Number)) { return false; }

        Object blastValue = cfg.get("blast");
        if(blastValue != null && !(blastValue instanceof Number)) { return false; }

        Object dropValue = cfg.get("drop");
        if(dropValue != null && (!(dropValue instanceof String drop) || !validItem(drop))) { return false; }

        Object toolValue = cfg.get("tool");
        return toolValue == null || (toolValue instanceof String tool && validItem(tool));
    }

    private static Item itemOrNull(String value) {
        return value.equals("none") ? null : BuiltInRegistries.ITEM.get(ResourceLocation.parse(value));
    }

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        Map<Block, Override> parsed = new HashMap<>();

        for(com.electronwill.nightconfig.core.Config cfg : OVERRIDES.get()) {
            if(!validateOverride(cfg)) { continue; }

            Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.parse((String) cfg.get("id")));
            Float breaktime = cfg.get("breaktime") instanceof Number n ? n.floatValue() : null;
            Float blast = cfg.get("blast") instanceof Number number ? number.floatValue() : null;
            Item drop = cfg.get("drop") instanceof String value ? itemOrNull(value) : null;
            Item tool = cfg.get("tool") instanceof String value ? itemOrNull(value) : null;
            parsed.put(block, new Override(
                    block,
                    breaktime,
                    blast,
                    drop,
                    tool));
        }
        overrides = Map.copyOf(parsed);
    }
}
