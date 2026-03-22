package com.brewgo.model;

public class Category {
    private int id;
    private String name;
    private String description;
    private boolean active;   // no is_active column; always true

    public Category() {}

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public boolean isActive() { return active; }

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setActive(boolean active) { this.active = active; }
}
