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

    private static Map<?, ?> equipped(Object catalog) throws ReflectiveOperationException {
        Object equipped = catalog.getClass().getMethod("localEquipped").invoke(catalog);
        return (Map<?, ?>) equipped.getClass().getMethod("getEquipped").invoke(equipped);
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

    private static Map<Object, List<Item>> groups(List<Item> items, Set<Integer> excluded) {
        Map<Object, List<Item>> groups = new LinkedHashMap<>();
        for (Item item : items) {
            if (!excluded.contains(item.id())) groups.computeIfAbsent(item.slot(), key -> new ArrayList<>()).add(item);
        }
        return groups;
    }

    private static List<Integer> choose(Map<Object, List<Item>> groups, Map<?, ?> current) {
        List<Integer> changes = new ArrayList<>();
        for (var group : groups.entrySet()) {
            Object wearing = current.get(group.getKey());
            List<Item> alternatives = group.getValue().stream()
                .filter(item -> !Objects.equals(item.id(), wearing)).toList();
            if (!alternatives.isEmpty()) {
                changes.add(alternatives.get(ThreadLocalRandom.current().nextInt(alternatives.size())).id());
            }
        }
        return changes;
    }

    static CompletableFuture<String> swapOutfit(Set<Integer> excluded) throws ReflectiveOperationException {
        Map<?, ?> current = equipped(catalog());
        Map<Object, List<Item>> groups = groups(owned(), excluded);
        List<Integer> changes = choose(groups, current);
        List<Object> clear = new ArrayList<>();
        for (var entry : current.entrySet()) {
            if (entry.getValue() instanceof Integer id && excluded.contains(id) && !groups.containsKey(entry.getKey())) {
                clear.add(entry.getKey());
            }
        }
        return submit(changes, clear);
    }

    static Set<Integer> snapshot() throws ReflectiveOperationException {
        Set<Integer> ids = new TreeSet<>();
        Set<Integer> owned = new HashSet<>();
        for (Item item : owned()) owned.add(item.id());
        for (Object value : equipped(catalog()).values()) {
            if (value instanceof Integer id && owned.contains(id)) ids.add(id);
        }
        return ids;
    }

    static CompletableFuture<String> applyPreset(Set<Integer> preset) throws ReflectiveOperationException {
        List<Item> items = owned().stream().filter(item -> preset.contains(item.id())).toList();
        if (items.isEmpty() || items.size() != preset.size()) throw new IllegalArgumentException("Preset items are unavailable");
        Map<?, ?> current = equipped(catalog());
        Set<Object> slots = new HashSet<>();
        for (Item item : items) slots.add(item.slot());
        List<Object> clear = new ArrayList<>();
        for (Object slot : current.keySet()) if (!slots.contains(slot)) clear.add(slot);
        List<Integer> changes = items.stream().map(Item::id)
            .filter(id -> !current.containsValue(id)).toList();
        return submit(changes, clear);
    }

    private static CompletableFuture<String> submit(List<Integer> changes, List<Object> clear) throws ReflectiveOperationException {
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

    static final class PreviewSession implements AutoCloseable {
        private final Object catalog;
        private final Class<?> slotType;
        private final Object[] slots;
        private final Method hasLocal, addLocal, setLocal;
        private final Map<Object, Integer> ours = new HashMap<>();
        private final List<Item> items;

        PreviewSession() throws ReflectiveOperationException {
            catalog = catalog();
            Class<?> type = catalog.getClass();
            slotType = Class.forName(PREFIX + "network.http.responses.BodySlot");
            slots = (Object[]) slotType.getMethod("values").invoke(null);
            hasLocal = type.getMethod("hasLocalSlot", slotType);
            setLocal = type.getMethod("setLocalSlot", slotType, Integer.class);
            Class<?> definitionType = Class.forName(PREFIX + "network.http.responses.CosmeticDefinition");
            addLocal = type.getMethod("addLocal", definitionType, slotType);
            if (!exclusive()) throw new IllegalStateException("Close other cosmetic previews first");
            items = owned();
            if (items.isEmpty()) throw new IllegalStateException("Wardrobe is not loaded");
        }

        private boolean exclusive() throws ReflectiveOperationException {
            Map<?, ?> current = equipped(catalog);
            for (Object slot : slots) {
                boolean local = (boolean) hasLocal.invoke(catalog, slot);
                if (local != ours.containsKey(slot) || (local && !Objects.equals(ours.get(slot), current.get(slot)))) return false;
            }
            return true;
        }

        void shuffle(Set<Integer> excluded) throws ReflectiveOperationException {
            if (!exclusive()) throw new IllegalStateException("Another preview is active");
            List<Integer> changes = choose(groups(items, excluded), equipped(catalog));
            Method definition = catalog.getClass().getMethod("getCosmeticDefinition", int.class);
            Map<Integer, Item> byId = new HashMap<>();
            for (Item item : items) byId.put(item.id(), item);
            for (int id : changes) {
                Item item = byId.get(id);
                Object def = definition.invoke(catalog, id);
                if (def == null) continue;
                addLocal.invoke(catalog, def, item.slot());
                ours.put(item.slot(), id);
            }
        }

        @Override public void close() throws ReflectiveOperationException {
            if (exclusive()) {
                catalog.getClass().getMethod("clearLocal").invoke(catalog);
            } else {
                Map<?, ?> current = equipped(catalog);
                for (var entry : ours.entrySet()) {
                    if (Objects.equals(current.get(entry.getKey()), entry.getValue())) setLocal.invoke(catalog, entry.getKey(), null);
                }
            }
            ours.clear();
        }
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