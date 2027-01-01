package com.glisco.conjuring;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public class ConjuringConfig {

    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue FORTUNE_ENABLED = BUILDER
            .comment("Whether Fortune should affect the amount of Conjuration Essence you can get when breaking a spawner")
            .define("conjurer_config.fortuneEnabled", false);
    public static final ModConfigSpec.BooleanValue RESPECT_SILK_TOUCH = BUILDER
            .comment("Whether Conjuration Essence should only drop from spawners that were mined without Silk Touch")
            .define("conjurer_config.respectSilkTouch", false);
    public static final ModConfigSpec.IntValue ABUNDANCE_MULTIPLIER = BUILDER
            .comment("How many extra mobs to spawn per abundance charm")
            .defineInRange("conjurer_config.abundance_multiplier", 2, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.DoubleValue HASTE_MULTIPLIER = BUILDER
            .comment("How many ticks of waiting to remove per haste charm")
            .defineInRange("conjurer_config.haste_multiplier", 93.75, 0, Double.MAX_VALUE);
    public static final ModConfigSpec.IntValue SCOPE_MULTIPLIER = BUILDER
            .comment("How many blocks of range to add per scope charm")
            .defineInRange("conjurer_config.scope_multiplier", 6, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue IGNORANCE_MULTIPLIER = BUILDER
            .comment("How many extra mobs are allowed close to the conjurer per ignorance charm")
            .defineInRange("conjurer_config.ignorance_multiplier", 2, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> CONJURER_BLACKLIST = BUILDER
            .comment("Which mob types you shouldn't be able to create a conjuring focus for")
            .defineListAllowEmpty("conjurer_config.conjurer_blacklist",
                    List.of("minecraft:wither", "minecraft:ender_dragon"),
                    () -> "minecraft:wither", value -> value instanceof String);

    public static final ModConfigSpec.DoubleValue SWORD_SCOPE_DAMAGE_MULTIPLIER = BUILDER
            .defineInRange("tools_config.sword_scope_damage_multiplier", 0.3, 0, Double.MAX_VALUE);
    public static final ModConfigSpec.IntValue SWORD_SCOPE_MAX_ENTITIES = BUILDER
            .defineInRange("tools_config.sword_scope_max_entities", 15, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.DoubleValue SWORD_IGNORANCE_MULTIPLIER = BUILDER
            .defineInRange("tools_config.sword_ignorance_multiplier", 0.1, 0, Double.MAX_VALUE);
    public static final ModConfigSpec.DoubleValue SWORD_HASTE_EXPONENT = BUILDER
            .defineInRange("tools_config.sword_haste_exponent", 1.5, 0, Double.MAX_VALUE);
    public static final ModConfigSpec.IntValue SWORD_SECONDARY_DURABILITY_COST = BUILDER
            .defineInRange("tools_config.sword_secondary_durability_cost", 20, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue SWORD_SECONDARY_COOLDOWN = BUILDER
            .defineInRange("tools_config.sword_secondary_cooldown", 30, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.DoubleValue SWORD_PROJECTILE_DAMAGE_MULTIPLIER = BUILDER
            .defineInRange("tools_config.sword_projectile_damage_multiplier", 0.2, 0, Double.MAX_VALUE);
    public static final ModConfigSpec.DoubleValue AXE_SCOPE_EXPONENT = BUILDER
            .defineInRange("tools_config.axe_scope_exponent", 3.0, 0, Double.MAX_VALUE);
    public static final ModConfigSpec.IntValue AXE_SECONDARY_BASE_DURABILITY_COST = BUILDER
            .defineInRange("tools_config.axe_secondary_base_durability_cost", 10, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue AXE_SECONDARY_PER_SCOPE_DURABILITY_COST = BUILDER
            .defineInRange("tools_config.axe_secondary_per_scope_durability_cost", 5, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue AXE_SECONDARY_COOLDOWN = BUILDER
            .defineInRange("tools_config.axe_secondary_cooldown", 15, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.DoubleValue SCYTHE_SCOPE_EXPONENT = BUILDER
            .defineInRange("tools_config.scythe_scope_exponent", 3.0, 0, Double.MAX_VALUE);
    public static final ModConfigSpec.IntValue SCYTHE_SECONDARY_BASE_DURABILITY_COST = BUILDER
            .defineInRange("tools_config.scythe_secondary_base_durability_cost", 10, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue SCYTHE_SECONDARY_PER_SCOPE_DURABILITY_COST = BUILDER
            .defineInRange("tools_config.scythe_secondary_per_scope_durability_cost", 5, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue SCYTHE_SECONDARY_COOLDOWN = BUILDER
            .defineInRange("tools_config.scythe_secondary_cooldown", 15, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue PICKAXE_SECONDARY_DURABILITY_COST = BUILDER
            .defineInRange("tools_config.pickaxe_secondary_durability_cost", 15, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue PICKAXE_SECONDARY_COOLDOWN = BUILDER
            .defineInRange("tools_config.pickaxe_secondary_cooldown", 15, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue PICKAXE_VEINMINE_MAX_BLOCKS = BUILDER
            .defineInRange("tools_config.pickaxe_veinmine_max_blocks", 32, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue SHOVEL_MAGNET_RANGE = BUILDER
            .defineInRange("tools_config.shovel_magnet_range", 4, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec SPEC = BUILDER.build();

    public final ConjurerConfig conjurer_config = new ConjurerConfig();
    public final ToolsConfig tools_config = new ToolsConfig();

    public static ConjuringConfig createAndLoad() {
        return new ConjuringConfig();
    }

    public static class ConjurerConfig {
        public boolean fortuneEnabled() { return FORTUNE_ENABLED.get(); }
        public boolean respectSilkTouch() { return RESPECT_SILK_TOUCH.get(); }
        public int abundance_multiplier() { return ABUNDANCE_MULTIPLIER.get(); }
        public float haste_multiplier() { return HASTE_MULTIPLIER.get().floatValue(); }
        public int scope_multiplier() { return SCOPE_MULTIPLIER.get(); }
        public int ignorance_multiplier() { return IGNORANCE_MULTIPLIER.get(); }
        public List<? extends String> conjurer_blacklist() { return CONJURER_BLACKLIST.get(); }
    }

    public static class ToolsConfig {
        public float sword_scope_damage_multiplier() { return SWORD_SCOPE_DAMAGE_MULTIPLIER.get().floatValue(); }
        public int sword_scope_max_entities() { return SWORD_SCOPE_MAX_ENTITIES.get(); }
        public float sword_ignorance_multiplier() { return SWORD_IGNORANCE_MULTIPLIER.get().floatValue(); }
        public double sword_haste_exponent() { return SWORD_HASTE_EXPONENT.get(); }
        public int sword_secondary_durability_cost() { return SWORD_SECONDARY_DURABILITY_COST.get(); }
        public int sword_secondary_cooldown() { return SWORD_SECONDARY_COOLDOWN.get(); }
        public float sword_projectile_damage_multiplier() { return SWORD_PROJECTILE_DAMAGE_MULTIPLIER.get().floatValue(); }
        public double axe_scope_exponent() { return AXE_SCOPE_EXPONENT.get(); }
        public int axe_secondary_base_durability_cost() { return AXE_SECONDARY_BASE_DURABILITY_COST.get(); }
        public int axe_secondary_per_scope_durability_cost() { return AXE_SECONDARY_PER_SCOPE_DURABILITY_COST.get(); }
        public int axe_secondary_cooldown() { return AXE_SECONDARY_COOLDOWN.get(); }
        public double scythe_scope_exponent() { return SCYTHE_SCOPE_EXPONENT.get(); }
        public int scythe_secondary_base_durability_cost() { return SCYTHE_SECONDARY_BASE_DURABILITY_COST.get(); }
        public int scythe_secondary_per_scope_durability_cost() { return SCYTHE_SECONDARY_PER_SCOPE_DURABILITY_COST.get(); }
        public int scythe_secondary_cooldown() { return SCYTHE_SECONDARY_COOLDOWN.get(); }
        public int pickaxe_secondary_durability_cost() { return PICKAXE_SECONDARY_DURABILITY_COST.get(); }
        public int pickaxe_secondary_cooldown() { return PICKAXE_SECONDARY_COOLDOWN.get(); }
        public int pickaxe_veinmine_max_blocks() { return PICKAXE_VEINMINE_MAX_BLOCKS.get(); }
        public int shovel_magnet_range() { return SHOVEL_MAGNET_RANGE.get(); }
    }
}
