package net.daplumer.brewing.alcohol;

import net.minecraft.util.StringIdentifiable;

public enum DistillationMethod implements StringIdentifiable {
    NONE("none"),
    FREEZING("freezing"),
    EVAPORATION("evaporation");
    private final String name;

    DistillationMethod(String name) {
        this.name = name;
    }

    @Override
    public String asString() {
        return name;
    }
}
