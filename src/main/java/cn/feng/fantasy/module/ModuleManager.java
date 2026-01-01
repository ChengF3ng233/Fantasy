package cn.feng.fantasy.module;

import cn.feng.fantasy.Fantasy;
import cn.feng.fantasy.event.annotations.EventTarget;
import cn.feng.fantasy.event.events.EventKey;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * @author ChengFeng
 * @since 2025/12/13
 **/
public class ModuleManager {
    private final Map<String, Module> modules = new HashMap<>();

    public void initialize() {
        Fantasy.instance.eventManager.register(this);
    }

    private void register(Module module) {
        modules.put(module.getName().toLowerCase(Locale.ROOT), module);
    }

    @EventTarget
    private void onKey(EventKey event) {
        modules.values().stream().filter(module -> module.getKey() == event.getKey()).forEach(Module::toggle);
    }
}
