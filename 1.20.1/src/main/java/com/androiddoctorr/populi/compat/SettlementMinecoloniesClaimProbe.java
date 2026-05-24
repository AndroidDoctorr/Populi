package com.androiddoctorr.populi.compat;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * MineColonies border integration without a classpath dependency — reflects ColonyManager /
 * {@code IColony#isCoordInColony(Level, BlockPos)}. If unavailable, predicates from {@link #deferral} are always {@code false}.
 */
public final class SettlementMinecoloniesClaimProbe {

    private static final Logger LOGGER = LogUtils.getLogger();

    @FunctionalInterface
    private interface ColonyManagerBinder {
        Object colonyManagerInstance() throws ReflectiveOperationException;
    }

    private enum Wiring {
        UNKNOWN,
        OK,
        BROKEN
    }

    private static Wiring wiring = Wiring.UNKNOWN;
    private static ColonyManagerBinder binder;
    private static Method mgrGetColoniesLevel;
    private static Method colonyIsCoordInColony;

    private SettlementMinecoloniesClaimProbe() {
    }

    /**
     * @param deferralEnabled typically config knob AND masked MineColonies line from {@link ModEnvironmentSnapshot}.
     */
    public static Predicate<BlockPos> deferral(ServerLevel overworld, boolean deferralEnabled) {
        if (!deferralEnabled) {
            return pos -> false;
        }
        if (!resolveOnce()) {
            return pos -> false;
        }

        final List<Object> colonies;
        try {
            Object manager = binder.colonyManagerInstance();
            if (manager == null) {
                return pos -> false;
            }
            @SuppressWarnings("unchecked")
            List<Object> raw = (List<Object>) mgrGetColoniesLevel.invoke(manager, overworld);
            if (raw == null || raw.isEmpty()) {
                return pos -> false;
            }
            colonies = new ArrayList<>(raw);
        } catch (ReflectiveOperationException ex) {
            LOGGER.debug("[Populi] MineColonies getColonies failed — skipping claim exclusions this pass.", ex);
            return pos -> false;
        }

        Level levelRef = overworld;
        Method coord = colonyIsCoordInColony;
        return pos -> {
            try {
                for (Object colony : colonies) {
                    Boolean in = (Boolean) coord.invoke(colony, levelRef, pos);
                    if (Boolean.TRUE.equals(in)) {
                        return true;
                    }
                }
            } catch (ReflectiveOperationException ex) {
                LOGGER.debug("[Populi] MineColonies isCoordInColony failed.", ex);
            }
            return false;
        };
    }

    private static synchronized boolean resolveOnce() {
        if (wiring == Wiring.OK) {
            return true;
        }
        if (wiring == Wiring.BROKEN) {
            return false;
        }

        boolean ok =
                bindStaticColonyManager()
                        || bindMinecoloniesApiFacade("com.minecolonies.api.IMineColoniesAPI")
                        || bindMinecoloniesApiFacade("com.minecolonies.api.IMinecoloniesAPI");

        if (ok && binder != null && mgrGetColoniesLevel != null && colonyIsCoordInColony != null) {
            wiring = Wiring.OK;
            LOGGER.debug("[Populi] MineColonies claim probe wired.");
            return true;
        }

        resetBinding();
        wiring = Wiring.BROKEN;
        LOGGER.debug("[Populi] MineColonies claim probe inactive (API absent or incompatible shape).");
        return false;
    }

    private static boolean bindStaticColonyManager() {
        try {
            Class<?> mgrIface = Class.forName("com.minecolonies.api.colony.IColonyManager");
            Class<?> colonyIface = Class.forName("com.minecolonies.api.colony.IColony");
            Method getStatic = mgrIface.getMethod("getInstance");
            Method list = mgrIface.getMethod("getColonies", Level.class);
            Method posTest = colonyIface.getMethod("isCoordInColony", Level.class, BlockPos.class);

            ColonyManagerBinder b = () -> getStatic.invoke(null);
            mgrGetColoniesLevel = list;
            colonyIsCoordInColony = posTest;
            binder = b;
            if (binder.colonyManagerInstance() == null) {
                resetBinding();
                return false;
            }
            return true;
        } catch (ReflectiveOperationException | ClassCastException | NullPointerException ex) {
            resetBinding();
            return false;
        }
    }

    private static boolean bindMinecoloniesApiFacade(String facadeFqcn) {
        try {
            Class<?> facade = Class.forName(facadeFqcn);
            Method getFacade = facade.getMethod("getInstance");
            Method getMgrFromFacade = facade.getMethod("getColonyManager");
            Class<?> mgrIface = Class.forName("com.minecolonies.api.colony.IColonyManager");
            Class<?> colonyIface = Class.forName("com.minecolonies.api.colony.IColony");
            Method list = mgrIface.getMethod("getColonies", Level.class);
            Method posTest = colonyIface.getMethod("isCoordInColony", Level.class, BlockPos.class);

            ColonyManagerBinder b =
                    () -> {
                        Object facadeInst = getFacade.invoke(null);
                        Object mgrInst = getMgrFromFacade.invoke(facadeInst);
                        if (mgrInst == null) {
                            throw new IllegalStateException("getColonyManager returned null");
                        }
                        return mgrInst;
                    };

            mgrGetColoniesLevel = list;
            colonyIsCoordInColony = posTest;
            binder = b;
            if (binder.colonyManagerInstance() == null) {
                resetBinding();
                return false;
            }
            return true;
        } catch (ReflectiveOperationException | ClassCastException | NullPointerException ex) {
            resetBinding();
            return false;
        }
    }

    private static void resetBinding() {
        binder = null;
        mgrGetColoniesLevel = null;
        colonyIsCoordInColony = null;
    }
}
