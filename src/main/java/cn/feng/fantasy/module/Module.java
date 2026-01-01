package cn.feng.fantasy.module;

import cn.feng.fantasy.Fantasy;

/**
 * @author ChengFeng
 * @since 2025/12/13
 **/
public class Module {
    private final String name;
    private final ModuleCategory category;

    private int key;
    private boolean enabled;
    private boolean locked;
    private String suffix;

    public Module(String name, ModuleCategory category) {
        this.name = name;
        this.category = category;
    }

    public Module(String name, ModuleCategory category, int key) {
        this.name = name;
        this.category = category;
        this.key = key;
    }

    public void toggle() {
        if (locked) {
            if (enabled) onDisable(); else onEnable();
            return;
        }

        enabled = !enabled;
        if (enabled) {
            onEnable();
            Fantasy.instance.eventManager.register(this);
        } else {
            onDisable();
            Fantasy.instance.eventManager.unregister(this);
        }
    }

    public void onEnable() {

    }

    public void onDisable() {

    }

    public String getName() {
        return name;
    }

    public ModuleCategory getCategory() {
        return category;
    }

    public int getKey() {
        return key;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean isLocked() {
        return locked;
    }

    public String getSuffix() {
        return suffix;
    }

    public void setKey(int key) {
        this.key = key;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void setSuffix(String suffix) {
        this.suffix = suffix;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }
}
