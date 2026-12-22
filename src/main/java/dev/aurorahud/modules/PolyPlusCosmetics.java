package dev.aurorahud.modules;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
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

    record Item(int id, String name, Object slot) {}

    private static Object catalog() throws ReflectiveOperationException {
        return Class.forName(PREFIX + "cosmetics.CosmeticCatalog").getField("INSTANCE").get(null);
    }

    static List<Item> owned() throws ReflectiveOperationException {
        Object catalog = catalog();
        Class<?> type = catalog.getClass();
        if (!(boolean) type.getMethod("isOwnershipListed").invoke(catalog)) return List.of();
        Set<?> ids = (Set<?>) type.getMethod("ownedCosmeticIds").invoke(catalog);
        Method definition = type.getMethod("getCosmeticDefinition", int.class);
        List<Item> items = new ArrayList<>();
        for (Object value : ids) {
            if (!(value instanceof Integer id)) continue;
            Object item = definition.invoke(catalog, id);
            if (item == null) continue;
            Object slot = item.getClass().getMethod("preferredSlot").invoke(item);
            if (slot == null || slot.toString().equals("Unknown")) continue;
            String name = (String) item.getClass().getMethod("getName").invoke(item);
            items.add(new Item(id, name == null ? "Cosmetic " + id : name, slot));
        }
        items.sort(Comparator.comparing(Item::name, String.CASE_INSENSITIVE_ORDER).thenComparingInt(Item::id));
        return items;
    }

    static CompletableFuture<String> swapOutfit(Set<Integer> excluded) throws ReflectiveOperationException {
        Object catalog = catalog();
        Object equipped = catalog.getClass().getMethod("localEquipped").invoke(catalog);
        Map<?, ?> current = (Map<?, ?>) equipped.getClass().getMethod("getEquipped").invoke(equipped);
        Map<Object, List<Item>> groups = new LinkedHashMap<>();
        for (Item item : owned()) {
            if (!excluded.contains(item.id())) groups.computeIfAbsent(item.slot(), key -> new ArrayList<>()).add(item);
        }

        List<Integer> changes = new ArrayList<>();
        for (var group : groups.entrySet()) {
            Integer wearing = (Integer) current.get(group.getKey());
            List<Item> alternatives = group.getValue().stream()
                .filter(item -> !Objects.equals(item.id(), wearing)).toList();
            if (!alternatives.isEmpty()) {
                changes.add(alternatives.get(ThreadLocalRandom.current().nextInt(alternatives.size())).id());
            }
        }
        List<Object> clear = new ArrayList<>();
        for (var entry : current.entrySet()) {
            if (entry.getValue() instanceof Integer id && excluded.contains(id) && !groups.containsKey(entry.getKey())) {
                clear.add(entry.getKey());
            }
        }
        if (changes.isEmpty() && clear.isEmpty()) return CompletableFuture.completedFuture(null);

        Class<?> serviceType = Class.forName(PREFIX + "cosmetics.CosmeticService");
        Object service = serviceType.getField("INSTANCE").get(null);
        Method equip = serviceType.getMethod("equipPieces-BWLJW6A$default", serviceType, List.class,
            Collection.class, long.class, Continuation.class, int.class, Object.class);
        CompletableFuture<String> result = new CompletableFuture<>();
        String summary = changes.size() + " changed, " + clear.size() + " removed";
        Continuation<Object> continuation = new Continuation<>() {
            @Override public CoroutineContext getContext() { return EmptyCoroutineContext.INSTANCE; }
            @Override public void resumeWith(Object value) { finish(value, summary, result); }
        };
        try {
            Object returned = equip.invoke(null, service, changes, clear, 0L, continuation, 4, null);
            if (returned != IntrinsicsKt.getCOROUTINE_SUSPENDED()) finish(returned, summary, result);
        } catch (InvocationTargetException e) {
            result.completeExceptionally(e.getCause());
        }
        return result;
    }

    private static void finish(Object value, String summary, CompletableFuture<String> result) {
        try {
            if (value != null && value.getClass().getName().equals("kotlin.Result")) {
                value = value.getClass().getMethod("unbox-impl").invoke(value);
            }
            ResultKt.throwOnFailure(value);
            if (value != Unit.INSTANCE) throw new IllegalStateException("Unexpected PolyPlus result");
            result.complete(summary);
        } catch (Exception e) {
            result.completeExceptionally(e);
        }
    }

    static String reason(Throwable cause) {
        if (cause == null) return "unknown";
        return switch (cause.getClass().getSimpleName()) {
            case "SkinModelUnknown" -> "skin model unavailable";
            case "EquipmentRefreshTimedOut" -> "equipment sync timed out";
            case "ColorSaveException" -> "cosmetic colors still saving";
            default -> cause.getClass().getSimpleName();
        };
    }
}