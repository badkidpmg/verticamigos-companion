package com.verticamigos.companion.client;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

/** Reads First Person Model's current render offset without a hard dependency. */
public final class FirstPersonOffsetCompat {
    private static boolean initialized;
    private static Field instanceField;
    private static Method getLogicHandlerMethod;
    private static Method updatePositionOffsetMethod;
    private static Method getOffsetMethod;
    private static Method isEnabledMethod;

    private FirstPersonOffsetCompat() {
    }

    public static Vec3d get(ClientPlayerEntity player, float tickDelta) {
        if (!FabricLoader.getInstance().isModLoaded("firstperson")) {
            return Vec3d.ZERO;
        }
        initialize();
        if (instanceField == null
                || getLogicHandlerMethod == null
                || updatePositionOffsetMethod == null
                || getOffsetMethod == null) {
            return Vec3d.ZERO;
        }
        try {
            if (isEnabledMethod != null && !(boolean) isEnabledMethod.invoke(null)) {
                return Vec3d.ZERO;
            }
            Object core = instanceField.get(null);
            if (core == null) {
                return Vec3d.ZERO;
            }
            Object logicHandler = getLogicHandlerMethod.invoke(core);
            updatePositionOffsetMethod.invoke(logicHandler, player, tickDelta);
            Object offset = getOffsetMethod.invoke(logicHandler);
            return offset instanceof Vec3d vec ? vec : Vec3d.ZERO;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return Vec3d.ZERO;
        }
    }

    private static void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;
        try {
            Class<?> coreClass = Class.forName("dev.tr7zw.firstperson.FirstPersonModelCore");
            instanceField = coreClass.getField("instance");
            getLogicHandlerMethod = coreClass.getMethod("getLogicHandler");
            Class<?> logicClass = Class.forName("dev.tr7zw.firstperson.LogicHandler");
            getOffsetMethod = logicClass.getMethod("getOffset");
            for (Method method : logicClass.getMethods()) {
                if (method.getName().equals("updatePositionOffset") && method.getParameterCount() == 2) {
                    updatePositionOffsetMethod = method;
                    break;
                }
            }
            try {
                Class<?> api = Class.forName("dev.tr7zw.firstperson.api.FirstPersonAPI");
                isEnabledMethod = api.getMethod("isEnabled");
            } catch (ReflectiveOperationException ignored) {
                isEnabledMethod = null;
            }
        } catch (ReflectiveOperationException ignored) {
            instanceField = null;
        }
    }
}
