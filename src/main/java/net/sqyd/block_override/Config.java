package net.sqyd.block_override;

//? if <1.21.11 {
    import net.minecraft.resources.ResourceLocation;
//?} else {
    /*import net.minecraft.resources.Identifier;
*///?}

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.core.file.FileConfig;
import com.electronwill.nightconfig.hocon.HoconFormat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
    import java.util.Vector;

public class Config {
    private static final Logger LOGGER = LoggerFactory.getLogger(Block_Override.MODID);
    private static final String FILE_NAME = "block_override.conf";

    private static final String DEFAULT_CONFIG = """
            # This is very evil and scary config of Block Override MINECRAFT MOD!
            # Have fun!
            # Example:
            # overrides = [
            #    {
            #        id = "minecraft:bedrock"
            #        breaktime = 0
            #        blast = -1.0
            #        drops = [
            #            "minecraft:bedrock"
            #        ]
            #        tools = [
            #            "none"
            #        ]
            #    },
            #    {
            #        id = "minecraft:obsidian"
            #        breaktime = -1.0
            #        blast = 0.0
            #        drops = [
            #            "minecraft:diamond",
            #            "minecraft:obsidian"
            #        ]
            #        tools = [
            #            "minecraft:diamond_pickaxe"
            #        ]
            #   }
            # ]
            """;

    private static volatile Map<Block, Override> overrides = Map.of();

    public record Override(Block block, Float breaktime, Float blast, List<Item> drops, List<Item> tools) {}

    public static Override getOverride(Block block) {
        return overrides.get(block);
    }

    //? if <1.21.11 {
        private static boolean validBlock(String value) {
            ResourceLocation id = ResourceLocation.tryParse(value);
            return id != null && BuiltInRegistries.BLOCK.containsKey(id);
        }

        private static boolean validItem(String value) {
            if(value.equals("none")) { return true; }
            ResourceLocation id = ResourceLocation.tryParse(value);
            return id != null && BuiltInRegistries.ITEM.containsKey(id);
        }
    //?} else {
    
        /*private static boolean validBlock(String value) {
            Identifier id = Identifier.tryParse(value);
            return id != null && BuiltInRegistries.BLOCK.containsKey(id);
        }

        private static boolean validItem(String value) {
            if(value.equals("none")) { return true; }
            Identifier id = Identifier.tryParse(value);
            return id != null && BuiltInRegistries.ITEM.containsKey(id);
        }
    
    *///?}

    private static Item itemOrNull(String value) {
        if(value.equals("none")) { return null; }
        //? if <1.21.2 {
            return BuiltInRegistries.ITEM.get(ResourceLocation.parse(value));
        //?} elif <1.21.11 {
            /*return BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(value)).orElse(null);
        *///?} else {
            /*return BuiltInRegistries.ITEM.getOptional(Identifier.parse(value)).orElse(null);
        *///?}
    }

    private static boolean validateOverride(Object obj) {
        if(!(obj instanceof UnmodifiableConfig cfg)) { return false; }

        Object id = cfg.get("id");
        if(!(id instanceof String s) || !validBlock(s)) { return false; }

        Object breaktime = cfg.get("breaktime");
        if(breaktime != null && !(breaktime instanceof Number)) { return false; }

        Object blast = cfg.get("blast");
        if(blast != null && !(blast instanceof Number)) { return false; }

        Object drops = cfg.get("drops");
        if(drops != null) {
            if(!(drops instanceof List<?> dropList)) {
                return false;
            }

            for(Object dropObj : dropList) {
                if(!(dropObj instanceof String dropId) || !validItem(dropId)) {
                    return false;
                }
            }
        }

        Object tools = cfg.get("tools") != null ? cfg.get("tools") : cfg.get("tool");
        if(tools instanceof List<?> toolList) {
            for(Object toolObj : toolList) {
                if(!(toolObj instanceof String toolId) || !validItem(toolId)) {
                    return false;
                }
            }
        }
        else if(tools != null && !(tools instanceof String toolId && validItem(toolId))) {
            return false;
        }

        return true;
    }

    public static void load() {
        Path configPath = FMLPaths.CONFIGDIR.get().resolve(FILE_NAME);

        if(Files.notExists(configPath)) {
            try {
                Files.createDirectories(configPath.getParent());
                Files.writeString(configPath, DEFAULT_CONFIG, StandardCharsets.UTF_8);
            }
            catch(IOException e) {
                LOGGER.error("Couldn't open config at: {}. Error: {} :(", configPath, e);
                overrides = Map.of();
                return;
            }
        }

        try(FileConfig fileConfig = FileConfig.builder(configPath, HoconFormat.instance()).build()) {
            fileConfig.load();

            Object rawList = fileConfig.get("overrides");
            if(!(rawList instanceof List<?> list)) {
                overrides = Map.of();
                return;
            }

            Map<Block, Override> parsed = new HashMap<>();
            for(Object itemObj : list) {
                if(!validateOverride(itemObj)) {
                    continue;
                }

                UnmodifiableConfig cfg = (UnmodifiableConfig)itemObj;
                String blockId = cfg.get("id");

                //? if <1.21.2 {
                    Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(blockId));
                //?} elif <1.21.11 {
                    /*Block block = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(blockId)).orElse(null);
                *///?} else {
                    /*Block block = BuiltInRegistries.BLOCK.getOptional(Identifier.parse(blockId)).orElse(null);
                *///?}

                Float breaktime;
                if(cfg.get("breaktime") instanceof Number n) {
                    breaktime = n.floatValue() < -1.0f ? -1.0f : n.floatValue();
                }
                else {
                    breaktime = null;
                }

                Float blast;
                if(cfg.get("blast") instanceof Number n) {
                    blast = n.floatValue() < 0.0f ? 3600000.0f : n.floatValue();
                }
                else {
                    blast = null;
                }

                List<Item> drops = new Vector<>();

                Object rawDrops = cfg.get("drops");

                if(rawDrops instanceof List<?> dropList) {
                    for(Object dropsObj : dropList) {
                        if(dropsObj instanceof String dropId) {
                            Item item = itemOrNull(dropId);

                            if(item != null) {
                                drops.add(item);
                            }
                        }
                    }
                }

                List<Item> tools = new Vector<>();

                Object rawTools = cfg.get("tools") != null ? cfg.get("tools") : cfg.get("tool");

                if(rawTools instanceof List<?> toolList) {
                    if(toolList.contains("none")) {
                        tools.clear();
                    }
                    else {
                        for(Object toolObj : toolList) {
                            if(toolObj instanceof String toolId) {
                                Item item = itemOrNull(toolId);

                                if(item != null) {
                                    tools.add(item);
                                }
                            }
                        }
                    }
                }
                else if(rawTools instanceof String toolId && !toolId.equals("none")) {
                    Item item = itemOrNull(toolId);

                    if(item != null) {
                        tools.add(item);
                    }
                }
                parsed.put(block, new Override(block, breaktime, blast, drops, tools));
            }

            overrides = Map.copyOf(parsed);
        }
        catch(Exception error) {
            LOGGER.error("There was some error while reading config at: {}. Error: {} <:(", configPath, error);
        }
    }
}
