package net.nokunami.elementus.common.catalystCore.ability;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.nokunami.elementus.common.capability.abilityData.AbilityData;
import net.nokunami.elementus.common.catalystCore.ability.rewrite.AbilityGroup;
import net.nokunami.elementus.common.registry.ERegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class AbilityStorageNew {
    private final List<AbilityStorageInstance> abilityStorage = new ArrayList<>();
//    private final List<AbilityGroup> abilityGroups = new ArrayList<>();
    private final List<AbstractAbility> abilities = new ArrayList<>();

    public List<AbilityStorageInstance> abilitiesInStorage() { return abilityStorage; }
//    public List<AbilityGroup> abilitiesGroups() { return abilityGroups; }
    public List<AbstractAbility> abilities() { return abilities; }

    public void clear() {
        abilityStorage.clear();
//        abilityGroups.clear();
        abilities.clear();
    }
    public boolean isEmpty() { return abilityStorage.isEmpty(); }

    public void addToStorage(List<AbilityStorageInstance> storageInstances, List<AbilityGroup> groups, AbilityData data) {
//        addGroups(groups);
//        groups.forEach(abilityGroup -> {
//            for (int i = 0; i < abilityGroup.size(); i++)
//                abilities.add(abilityGroup.getAbility(i));
//        });
        abilityStorage.addAll(storageInstances);
        data.getCooldowns().putPassivesOnList(this);
    }

//    public void addToStorage(List<AbilityGroup> groups, AbilityData data) {
////        addGroups(groups);
//        groups.forEach(abilityGroup -> {
//            for (int i = 0; i < abilityGroup.size(); i++)
//                abilities.add(abilityGroup.getAbility(i));
//        });
//        for (int i = 0; i < abilities.size(); i++)
//            abilityStorage.add(new AbilityStorageInstance(abilities.get(i), i, data));
//        data.getCooldowns().putPassivesOnList(this);
//    }

//    public void addToStorage1(List<AbstractAbility> groups, AbilityData data) {
//        var cooldowns = data.getCooldowns();
//        for (int i = 0; i < groups.size(); i++) {
//            var ability = groups.get(i);
//            var gui = ability.showOnClient(cooldowns);
//            var inst = new AbilityStorageInstance(ability)
//                    .setSelected(i == data.getSelection())
//                    .shouldAddToGui(gui);
//            abilitiesInStorage().add(inst);
//        }
//        cooldowns.putPassivesOnList(this);
//    }

    public void addToStorage2(List<AbilityStorageInstance> groups, AbilityData data) {
        var cooldowns = data.getCooldowns();
        for (int i = 0; i < groups.size(); i++) {
            var inst = groups.get(i);
            var ability = inst.getAbility();
            inst.setSelected(i == data.getSelection());
            inst.shouldAddToGui(ability.showOnClient(data.getCooldowns()));
            abilityStorage.add(inst);
            abilities.add(ability);
        }
        cooldowns.putPassivesOnList(this);
    }

//    public void addGroups(List<AbilityGroup> groups) { abilityGroups.addAll(groups); }
    public void addAbilities(List<AbstractAbility> abilityList) { abilities.addAll(abilityList); }
    public void addAbilityInstances(List<AbilityStorageInstance> instances) { abilityStorage.addAll(instances); }

    public void select(int prev, int select) {
        var list = abilitiesInStorage();
        list.removeIf(storageInstance -> storageInstance.getAbility() instanceof PassiveAbility);
        list.removeIf(storageInstance -> storageInstance.getAbility() instanceof PassiveAbility);
        if (list.isEmpty()) return;
        int max = Math.max(0, list.size() - 1);
        list.get(Mth.clamp(prev, 0, max)).setSelected(false);
        list.get(Mth.clamp(select, 0, max)).setSelected(true);
    }

    @Nullable
    public AbstractAbility selected() {
        var list = abilityStorage.stream().filter(AbilityStorageInstance::isSelected).findFirst();
        return list.map(AbilityStorageInstance::getAbility).orElse(null);
    }

    @Nullable
    public AbilityStorageInstance getAsInstance(AbstractAbility ability) {
//        var list = abilityStorage.stream().filter(AbilityStorageInstance::isSelected).findFirst();
//        return list.map(AbilityStorageInstance::getAbility).orElse(null);
        return abilityStorage.stream().filter(inst -> inst.getAbility() == ability).findFirst().orElse(null);
    }

    public List<AbstractAbility> actives() { return abilities.stream().filter(ability -> !(ability instanceof PassiveAbility)).toList(); }
    public int activeCount() { return actives().size() - 1; }

    public List<PassiveAbility> passives() {
        List<PassiveAbility> list = new ArrayList<>();
        abilities.forEach(ability -> {
            if (ability instanceof PassiveAbility passiveAbility) list.add(passiveAbility);
        });
        return list;
    }

    public void onHurt(LivingHurtEvent event) {
        var entity = event.getEntity();
//        var data = AbilityData.instance(entity);
        for (PassiveAbility ability : passives()) {
//            if (!data.isOnCooldown(ability)) {
//                ability.onHurtEvent(event);
//                if (ability.applyCooldownOnHurt(entity))
//                    data.addCooldown(ability);
//            }
        }
    }

    public void onDamage(LivingDamageEvent event) {
        var entity = event.getEntity();
//        var data = AbilityData.instance(entity);
        for (PassiveAbility ability : passives()) {
//            if (!data.isOnCooldown(ability)) {
//                ability.onDamageEvent(event);
//                if (ability.applyCooldownOnDamage(entity))
//                    data.addCooldown(ability);
//            }
        }
    }

    public void onDeath(LivingDeathEvent event) {
        var entity = event.getEntity();
//        var data = AbilityData.instance(entity);
        for (PassiveAbility ability : passives()) {
//            if (!data.isOnCooldown(ability)) {
//                ability.onDeathEvent(event);
//                if (ability.applyCooldownOnDeath(entity)) data.addCooldown(ability);
//            }
        }
    }

    public void onEffect(MobEffectEvent event) {
        var entity = event.getEntity();
//        var data = AbilityData.instance(entity);
//        for (PassiveAbility ability : passives())
//            if (!data.isOnCooldown(ability)) ability.onEffect(event);
    }

    public void tickPassives(LivingEntity entity, Level level) {
//        var data = AbilityData.instance(entity);
//        for (AbstractAbility ability : passives())
//            if (!data.isOnCooldown(ability)) ability.onCastTick(entity, level);
    }

    // ----- [ SAVE & LOAD ]

    public void save(CompoundTag tag) {
        var storage = new ListTag();
//        var groups = new ListTag();
        abilityStorage.forEach(ability -> storage.add(ability.save()));
//        abilityGroups.forEach(group -> {
//            if (group.save() != null) groups.add(group.save());
//        });
        if (!storage.isEmpty()) tag.put("AbilitiesInStorage", storage);
//        if (!groups.isEmpty()) tag.put("AbilityGroups", groups);
    }
    public void load(CompoundTag tag) {
        var storage = (ListTag) tag.get("AbilitiesInStorage");
//        var groups = (ListTag) tag.get("AbilityGroups");
        if (storage != null) {
            storage.forEach(tagInList -> {
                var cTag = (CompoundTag) tagInList;
                if (cTag.contains("Id")) {
                    var ability = ERegistries.getAbility(cTag.getString("Id"));
                    if (ability != null) {
                        abilityStorage.add(new AbilityStorageInstance(cTag));
                        abilities.add(ability);
                    }
                }
            });
        }
//        if (groups != null) {
//            groups.forEach(tagInList -> {
//                var cTag = (CompoundTag) tagInList;
//                if (cTag.contains("Id")) {
//                    var ability = ERegistries.getAbility(cTag.getString("Id"));
//                    if (ability != null)
//                        abilityGroups.add(new AbilityGroup(cTag));
//                }
//            });
//        }
    }
}