package com.moigferdsrte.kaleidoscopehodgepodge.core;

import com.moigferdsrte.kaleidoscopehodgepodge.compat.Compat;
import com.moigferdsrte.kaleidoscopehodgepodge.init.PackingIngredients;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * 食材模型实际注册类
 * @see PackingIngredients
 */
public final class PackingIngredientRegistry {
    private static final Set<String> OPTIONAL_SOURCES = Set.of(Compat.KN, Compat.KE, Compat.KCH, Compat.KS);
    private static final Map<Identifier, PackingIngredients> BY_ID;
    private static final Map<Identifier, List<PackingIngredients>> BY_SOURCE;

    static {
        FabricLoader loader = FabricLoader.getInstance();
        PackingIngredients[] ingredients = PackingIngredients.values();
        Map<Identifier, PackingIngredients> ids = LinkedHashMap.newLinkedHashMap(ingredients.length);
        Map<Identifier, List<PackingIngredients>> sources = HashMap.newHashMap(ingredients.length);
        for (PackingIngredients ingredient : ingredients) {
            if (ingredient.getSrcFoodIds().stream().map(Identifier::getNamespace)
                    .anyMatch(mod -> OPTIONAL_SOURCES.contains(mod) && !loader.isModLoaded(mod))) {
                continue;
            }
            ids.put(ingredient.getId(), ingredient);
            for (Identifier sourceId : ingredient.getSrcFoodIds()) {
                sources.computeIfAbsent(sourceId, ignored -> new ArrayList<>(PackingBagContents.MAX_INGREDIENTS))
                        .add(ingredient);
            }
        }
        BY_ID = Collections.unmodifiableMap(ids);
        sources.replaceAll((id, values) -> List.copyOf(values));
        BY_SOURCE = Collections.unmodifiableMap(sources);
    }

    public static Optional<PackingIngredients> byId(Identifier id) {
        return Optional.ofNullable(BY_ID.get(id));
    }

    public static Optional<PackingIngredients> byId(String id) {
        try {
            return byId(Identifier.parse(id));
        } catch (RuntimeException ignored) {
            return Optional.empty();
        }
    }

    public static List<PackingIngredients> bySource(Identifier sourceId) {
        return BY_SOURCE.getOrDefault(sourceId, List.of());
    }

    public static List<Identifier> sourceIdsFor(List<Identifier> ingredientIds) {
        return ingredientIds.stream()
                .map(BY_ID::get)
                .filter(Objects::nonNull)
                .flatMap(ingredient -> ingredient.getSrcFoodIds().stream())
                .distinct()
                .toList();
    }

    public static Map<Identifier, PackingIngredients> all() {
        return BY_ID;
    }

    private PackingIngredientRegistry() {}
}
