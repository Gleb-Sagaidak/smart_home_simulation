package cz.cvut.fel.omo.security;

import cz.cvut.fel.omo.devices.actions.Action;
import cz.cvut.fel.omo.devices.DeviceKind;
import cz.cvut.fel.omo.people.Role;

import java.util.*;

public final class AccessPolicy {
    public static final String ANY = "*";
    private final EnumMap<Role, EnumMap<DeviceKind, Set<String>>> rules =
            new EnumMap<>(Role.class);

    public AccessPolicy allow(Role role, DeviceKind deviceKind, String... actionKeys) {
        Objects.requireNonNull(actionKeys, "actionKeys");
        return allow(role, deviceKind, Set.of(actionKeys));
    }

    public AccessPolicy allow(Role role, DeviceKind deviceKind, Collection<String> actionKeys) {
        Objects.requireNonNull(role, "role");
        Objects.requireNonNull(deviceKind, "deviceKind");
        Objects.requireNonNull(actionKeys, "actionKeys");

        EnumMap<DeviceKind, Set<String>> byDevice =
                rules.computeIfAbsent(role, r -> new EnumMap<>(DeviceKind.class));

        Set<String> allowed =
                byDevice.computeIfAbsent(deviceKind, dk -> new LinkedHashSet<>());

        for (String key : actionKeys) {
            Objects.requireNonNull(key, "actionKey");
            String trimmed = key.trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException("actionKey must not be blank");
            }
            allowed.add(trimmed);
        }
        return this;
    }

    public AccessPolicy allowAll(Role role, DeviceKind deviceKind) {
        return allow(role, deviceKind, ANY);
    }

    public boolean isAllowed(Role role, DeviceKind deviceKind, String actionKey) {
        Objects.requireNonNull(role, "role");
        Objects.requireNonNull(deviceKind, "deviceKind");
        Objects.requireNonNull(actionKey, "actionKey");

        EnumMap<DeviceKind, Set<String>> byDevice = rules.get(role);
        if (byDevice == null) return false;
        Set<String> allowed = byDevice.get(deviceKind);
        if (allowed == null || allowed.isEmpty()) return false;
        if (allowed.contains(ANY)) return true;
        return allowed.contains(actionKey.trim());
    }
    public boolean isAllowed(Role role, DeviceKind deviceKind, Action action) {
        Objects.requireNonNull(action, "action");
        String key = (action instanceof Enum<?> e) ? e.name() : action.getClass().getSimpleName();
        return isAllowed(role, deviceKind, key);
    }

    public Set<String> getAllowedActions(Role role, DeviceKind deviceKind) {
        Objects.requireNonNull(role, "role");
        Objects.requireNonNull(deviceKind, "deviceKind");

        EnumMap<DeviceKind, Set<String>> byDevice = rules.get(role);
        if (byDevice == null) return Set.of();

        Set<String> allowed = byDevice.get(deviceKind);
        if (allowed == null) return Set.of();

        return Collections.unmodifiableSet(new LinkedHashSet<>(allowed));
    }

}
