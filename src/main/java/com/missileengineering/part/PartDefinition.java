package com.missileengineering.part;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;

/**
 * Data describing ONE part (an engine, a sensor, a warhead, ...).
 * Parts are loaded from JSON files, so new parts can be added without changing any code:
 * data/missileengineering/missileengineering/part/<name>.json
 *
 * @param category     what kind of part this is
 * @param massKg       weight in kilograms
 * @param lengthM      length along the missile body, in metres
 * @param diameterM    diameter in metres
 * @param stats        free-form numbers (thrust, range, accuracy, ...); the simulation reads the ones it needs
 * @param provides     capabilities this part gives the missile (e.g. "fuel_solid", "guidance_coordinate")
 * @param requires     capabilities that must be provided by ANOTHER part in the same design
 * @param conflictsWith capabilities that must NOT be present in the same design
 */
public record PartDefinition(
        PartCategory category,
        double massKg,
        double lengthM,
        double diameterM,
        Map<String, Double> stats,
        List<String> provides,
        List<String> requires,
        List<String> conflictsWith) {

    public static final Codec<PartDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            PartCategory.CODEC.fieldOf("category").forGetter(PartDefinition::category),
            Codec.DOUBLE.fieldOf("mass_kg").forGetter(PartDefinition::massKg),
            Codec.DOUBLE.optionalFieldOf("length_m", 0.0).forGetter(PartDefinition::lengthM),
            Codec.DOUBLE.optionalFieldOf("diameter_m", 0.0).forGetter(PartDefinition::diameterM),
            Codec.unboundedMap(Codec.STRING, Codec.DOUBLE)
                    .optionalFieldOf("stats", Map.of()).forGetter(PartDefinition::stats),
            Codec.STRING.listOf().optionalFieldOf("provides", List.of()).forGetter(PartDefinition::provides),
            Codec.STRING.listOf().optionalFieldOf("requires", List.of()).forGetter(PartDefinition::requires),
            Codec.STRING.listOf().optionalFieldOf("conflicts_with", List.of()).forGetter(PartDefinition::conflictsWith)
    ).apply(instance, PartDefinition::new));

    public double stat(String key, double fallback) {
        return stats.getOrDefault(key, fallback);
    }
}
