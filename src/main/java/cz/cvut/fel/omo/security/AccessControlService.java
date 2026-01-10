package cz.cvut.fel.omo.security;

import cz.cvut.fel.omo.devices.actions.Action;
import cz.cvut.fel.omo.devices.DeviceKind;
import cz.cvut.fel.omo.people.Role;

import java.util.Objects;

public class AccessControlService {
    private final AccessPolicy accessPolicy;
    public AccessControlService(AccessPolicy accessPolicy) {
        this.accessPolicy = accessPolicy;
    }
    public void check(Role role, DeviceKind deviceKind, String actionKey){
        Objects.requireNonNull(role);
        Objects.requireNonNull(deviceKind);
        Objects.requireNonNull(actionKey);
        if(!accessPolicy.isAllowed(role, deviceKind, actionKey)){
            throw new AccessDeniedException(buildMessage(role, deviceKind, actionKey));
        }
    }
    
    public void check(Role role, DeviceKind deviceKind, Action action) {
        Objects.requireNonNull(action, "action");
        check(role, deviceKind, toActionKey(action));
    }

    public boolean isAllowed(Role role, DeviceKind deviceKind, String actionKey) {
        Objects.requireNonNull(role, "role");
        Objects.requireNonNull(deviceKind, "deviceKind");
        Objects.requireNonNull(actionKey, "actionKey");
        return accessPolicy.isAllowed(role, deviceKind, actionKey);
    }

    public boolean isAllowed(Role role, DeviceKind deviceKind, Action action) {
        Objects.requireNonNull(action, "action");
        return isAllowed(role, deviceKind, toActionKey(action));
    }

    private static String toActionKey(Action action) {
        if (action instanceof Enum<?> e) return e.name();
        return action.getClass().getSimpleName();
    }

    private static String buildMessage(Role role, DeviceKind deviceKind, String actionKey) {
        return "Access denied: role=" + role + ", deviceKind=" + deviceKind + ", action=" + actionKey;
    }
}
