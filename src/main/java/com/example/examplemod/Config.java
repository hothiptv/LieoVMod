package com.example.examplemod;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.ConfigValue<String> HEX_COLOR = BUILDER
            .comment("Ma mau Hex cho vien khoi (Mac dinh la trang: #FFFFFF)")
            .define("hexColor", "#FFFFFF");

    public static final ModConfigSpec.DoubleValue ALPHA = BUILDER
            .comment("Do ro net cua vien (0.0 den 1.0)")
            .defineInRange("alpha", 1.0, 0.0, 1.0);

    public static final ModConfigSpec.BooleanValue RAINBOW_MODE = BUILDER
            .comment("Bat che do mau cau vong chuyen dong (true/false)")
            .define("rainbowMode", false);

    public static final ModConfigSpec.DoubleValue RAINBOW_SPEED = BUILDER
            .comment("Toc do doi mau cau vong")
            .defineInRange("rainbowSpeed", 1.0, 0.1, 10.0);

    public static final ModConfigSpec SPEC = BUILDER.build();
}
