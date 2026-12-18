package com.schoolmanagement.gui.components;

import java.util.Objects;

public class ComboItem {
    private final int id;
    private final String label;

    public ComboItem(int id, String label) {
        this.id = id;
        this.label = label;
    }
    public int getId() { return id; }
    @Override public String toString() { return label; }
    @Override public boolean equals(Object other) {
        return other instanceof ComboItem item && id == item.id;
    }
    @Override public int hashCode() { return Objects.hash(id); }
}
