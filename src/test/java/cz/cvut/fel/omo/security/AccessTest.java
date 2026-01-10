package cz.cvut.fel.omo.security;

import cz.cvut.fel.omo.devices.DeviceKind;
import cz.cvut.fel.omo.devices.actions.TvAction;
import cz.cvut.fel.omo.people.Role;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AccessTest {

    private static AccessControlService newService() {
        AccessPolicy policy = new AccessPolicy()
                .allow(Role.SON, DeviceKind.TV, "TURN_ON", "TURN_OFF")
                .allow(Role.DAUGHTER, DeviceKind.TV, "TURN_ON")

                .allowAll(Role.MOTHER, DeviceKind.DISH_WASHER)
                .allowAll(Role.FATHER, DeviceKind.DISH_WASHER);

        return new AccessControlService(policy);
    }

    @Test
    void child_vs_dishwasher_isDenied() {
        AccessControlService access = newService();
        assertFalse(access.isAllowed(Role.SON, DeviceKind.DISH_WASHER, "TURN_ON"));
        assertThrows(
                AccessDeniedException.class,
                () -> access.check(Role.SON, DeviceKind.DISH_WASHER, "TURN_ON")
        );
    }

    @Test
    void allowed_tv_actions_pass_denied_fail() {
        AccessControlService access = newService();

        assertDoesNotThrow(() -> access.check(Role.SON, DeviceKind.TV, "TURN_ON"));

        assertFalse(access.isAllowed(Role.SON, DeviceKind.TV, "SET_CHANNEL"));
        assertThrows(
                AccessDeniedException.class,
                () -> access.check(Role.SON, DeviceKind.TV, "SET_CHANNEL")
        );

        assertDoesNotThrow(() -> access.check(Role.DAUGHTER, DeviceKind.TV, "TURN_ON"));
        assertThrows(
                AccessDeniedException.class,
                () -> access.check(Role.DAUGHTER, DeviceKind.TV, "TURN_OFF")
        );
    }

    @Test
    void wildcard_allows_any_action_key() {
        AccessControlService access = newService();
        assertTrue(access.isAllowed(Role.MOTHER, DeviceKind.DISH_WASHER, "START_CYCLE"));
        assertDoesNotThrow(() -> access.check(Role.MOTHER, DeviceKind.DISH_WASHER, "START_CYCLE"));
        assertTrue(access.isAllowed(Role.FATHER, DeviceKind.DISH_WASHER, "SOMETHING_CUSTOM"));
        assertDoesNotThrow(() -> access.check(Role.FATHER, DeviceKind.DISH_WASHER, "SOMETHING_CUSTOM"));
    }

    @Test
    void action_enum_check_uses_enum_name() {
        AccessControlService access = newService();
        assertDoesNotThrow(() -> access.check(Role.SON, DeviceKind.TV, TvAction.TURN_ON));
        assertThrows(
                AccessDeniedException.class,
                () -> access.check(Role.SON, DeviceKind.TV, TvAction.SET_VOLUME)
        );
    }
}