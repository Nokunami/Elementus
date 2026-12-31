package net.nokunami.elementus.client;

import net.nokunami.elementus.common.capability.abilityData.CooldownData;
import net.nokunami.elementus.common.catalystCore.ability.rewrite.AbilityGroup;
import net.nokunami.elementus.common.catalystCore.ability.rewrite.NewAbilityData;
import net.nokunami.elementus.common.catalystCore.ability.rewrite.NewAbilityInstance;
import net.nokunami.elementus.common.catalystCore.ability.rewrite.NewAbilityStorage;

import java.util.List;

public class NewAbilityDataClient {
    private static final NewAbilityData DATA = new NewAbilityData();

    public static CooldownData getCooldowns() { return DATA.getCooldowns(); }
    public static NewAbilityStorage getStorage() { return DATA.getStorage(); }

//    public static void addAbilities(List<AbstractAbility> abilities) { DATA.addAbilities(abilities); }

//    public static void addAbilitiesToStorage(List<NewAbilityInstance> abilities) { DATA.addAbilitiesToStorage(abilities); }

    public static void addGroup(List<AbilityGroup> abilities) { DATA.addGroup(abilities); }

    public static void scroll(int prev, int next) { DATA.scroll(prev, next); }

    public static void tick() {
        getCooldowns().tick(null);
    }
}