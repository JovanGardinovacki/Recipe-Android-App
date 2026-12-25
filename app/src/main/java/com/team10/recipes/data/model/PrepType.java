package com.team10.recipes.data.model;

public enum PrepType {
    BOILING,
    BAKING,
    FRYING,
    STEWING,
    GRILLING,
    BREADING,
    STEAMING,
    NO_HEAT,
    OTHER;

    // Duration is mandatory for every type except NO_HEAT and OTHER
    public boolean requiresDuration() {
        return this != NO_HEAT && this != OTHER;
    }
}