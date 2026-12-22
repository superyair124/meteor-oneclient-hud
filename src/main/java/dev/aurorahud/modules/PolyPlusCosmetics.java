package dev.aurorahud.modules;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;

final class PolyPlusCosmetics {
    private static final String PREFIX = "org.polyfrost.polyplus.client.";
    private PolyPlusCosmetics() {}

    static CompletableFuture<String> swapRandomOwned() throws ReflectiveOperationException {
        Class<?> catalogType = Class.forName(PREFIX + "cosmetics.CosmeticCatalog");
        Object catalog = catalogType.getField("INSTANCE").get(null);
        if (!(boolean) catalogType.getMethod("isOwnershipListed").invoke(catalog)) {
            return CompletableFuture.completedFuture(null);
        }
        Set<?> owned = (Set<?>) catalogType.getMethod("ownedCosmeticIds").invoke(catalog);
        Object equipped = catalogType.getMethod("localEquipped").invoke(catalog);
        Map<?, ?> slots = (Map<?, ?>) equipped.getClass().getMethod("getEquipped").invoke(equipped);
        Method definition = catalogType.getMethod("getCosmeticDefinition", int.class);
        List<Integer> choices = new ArrayList<>();
        for (Object value : owned) {
            if (!(value instanceof Integer id) || slots.containsValue(id)) continue;
            if (definition.invoke(catalog, id) != null) choices.add(id);
        }
        if (choices.isEmpty()) return CompletableFuture.completedFuture(null);
        int id = choices.get(ThreadLocalRandom.current().nextInt(choices.size()));
        Object item = definition.invoke(catalog, id);
        String name = (String) item.getClass().getMethod("getName").invoke(item);

        Class<?> serviceType = Class.forName(PREFIX + "cosmetics.CosmeticService");
        Class<?> slotType = Class.forName(PREFIX + "network.http.responses.BodySlot");
        Object service = serviceType.getField("INSTANCE").get(null);
        Method equip = serviceType.getMethod("equip-BWLJW6A$default", serviceType, int.class,
            slotType, long.class, Continuation.class, int.class, Object.class);
        CompletableFuture<String> result = new CompletableFuture<>();
        Continuation<Object> continuation = new Continuation<>() {
            @Override public CoroutineContext getContext() { return EmptyCoroutineContext.INSTANCE; }
            @Override public void resumeWith(Object value) { finish(value, name, result); }
        };
        Object returned = equip.invoke(null, service, id, null, 0L, continuation, 6, null);
        if (returned != IntrinsicsKt.getCOROUTINE_SUSPENDED()) finish(returned, name, result);
        return result;
    }

    private static void finish(Object value, String name, CompletableFuture<String> result) {
        try {
            ResultKt.throwOnFailure(value);
            if (value != Unit.INSTANCE) {
                result.completeExceptionally(new IllegalStateException("PolyPlus rejected the change"));
            } else {
                result.complete(name);
            }
        } catch (Exception e) {
            result.completeExceptionally(e);
        }
    }
}