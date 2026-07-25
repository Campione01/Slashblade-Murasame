package cn.adwadg.murasame.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class ModConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.ConfigValue<Integer> GAINKILLNEEDED;
    public static final ModConfigSpec.ConfigValue<Integer> GAINLEVELNEEDED;
    public static final ModConfigSpec.ConfigValue<Integer> GAINEFFECTSNEEDED;
    public static final ModConfigSpec.ConfigValue<Integer> EVKILLNEEDED;
    public static final ModConfigSpec.ConfigValue<Integer> EVPSNEEDED;
    public static final ModConfigSpec.ConfigValue<Boolean> GAINCLEANLEVEL;

    static {
        BUILDER.push("general");
        GAINKILLNEEDED = BUILDER
                .comment("Required kills to obtain Murasame")
                .defineInRange("killNeeded", 500, 0, 99999);

        GAINLEVELNEEDED = BUILDER
                .comment("Required experience levels to obtain Murasame")
                .defineInRange("levelNeeded", 50, 0, 500);

        GAINEFFECTSNEEDED = BUILDER
                .comment("Required active effects to obtain Murasame")
                .defineInRange("effectsNeeded", 5, 0, 24);

        GAINCLEANLEVEL = BUILDER
                .comment("Clear required levels when obtaining Murasame")
                .define("gainCleanLevel", true);

        EVKILLNEEDED = BUILDER
                .comment("Required kills to evolve Murasame")
                .defineInRange("evKillNeeded", 1000, 0, 99999);

        EVPSNEEDED = BUILDER
                .comment("Required proud souls to evolve Murasame")
                .defineInRange("evPSNeeded", 50000, 0, 99999);

        BUILDER.pop();
        SPEC = BUILDER.build();
    }
}
