package com.store.utils;

public enum MenuCategory {
    ALL("All Products"),
    JUICE("Juice"),
    MERCH("Merch");

    private final String label;

    MenuCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
