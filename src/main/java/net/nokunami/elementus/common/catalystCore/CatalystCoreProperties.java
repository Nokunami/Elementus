package net.nokunami.elementus.common.catalystCore;

import net.nokunami.elementus.Elementus;
import net.nokunami.elementus.common.catalystCore.ability.AbstractAbility;
import net.nokunami.elementus.common.catalystCore.ability.PassiveAbility;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

public class CatalystCoreProperties {
//    List<Supplier<? extends AbstractAbility>> passive;
//    List<Supplier<? extends AbstractAbility>> active;
    List<Supplier<? extends AbstractAbility>> abilities = new ArrayList<>();

    public CatalystCoreProperties(Builder builder) {
//        passive = builder.passive;
//        active = builder.active;
        builder.passive.forEach(holder -> {
            if (holder.get() instanceof PassiveAbility) {
                abilities.add(holder);
            } else Elementus.LOGGER.warn("Attempted adding Passive Ability ({}) into Active Abilities", holder.get().getDescriptionId());
        });
        builder.active.forEach(holder -> {
            if (!(holder.get() instanceof PassiveAbility)) {
                abilities.add(holder);
            } else Elementus.LOGGER.warn("Attempted adding Active Ability ({}) into Passive Abilities", holder.get().getDescriptionId());
        });
    }

    public List<PassiveAbility> getPassiveAbilities() {
        List<PassiveAbility> list = new ArrayList<>();
        abilities.forEach(ability -> {
            if (ability.get() instanceof PassiveAbility passive)
                list.add(passive);
        });
        return list;
    }
    public List<AbstractAbility> getActiveAbilities() {
        List<AbstractAbility> list = new ArrayList<>();
        abilities.forEach(ability -> {
            if (!(ability.get() instanceof PassiveAbility))
                list.add(ability.get());
        });
        return list;
    }
    public List<AbstractAbility> getAllAbilities() {
        List<AbstractAbility> list = new ArrayList<>();
//        list.addAll(getActiveAbilities());
//        list.addAll(getPassiveAbilities());
        abilities.forEach(ability -> list.add(ability.get()));
        return list;
    }

    public static class Builder {
        List<Supplier<? extends AbstractAbility>> passive = new ArrayList<>();
        List<Supplier<? extends AbstractAbility>> active = new ArrayList<>();

        @SafeVarargs public final Builder passiveAbility(Supplier<? extends AbstractAbility>... holder) { Collections.addAll(passive, holder); return this; }
        @SafeVarargs public final Builder activeAbility(Supplier<? extends AbstractAbility>... holder) { Collections.addAll(active, holder); return this; }

        public CatalystCoreProperties build() { return new CatalystCoreProperties(this); }
    }
}
