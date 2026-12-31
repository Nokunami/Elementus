package net.nokunami.elementus.common.catalystCore.ability.rewrite;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.Mth;
import net.nokunami.elementus.common.catalystCore.ability.AbstractAbility;
import net.nokunami.elementus.common.catalystCore.ability.PassiveAbility;
import net.nokunami.elementus.common.registry.ERegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class NewAbilityStorage {
    private final List<AbilityGroup> groups = new ArrayList<>();
    private final List<NewAbilityInstance> instances = new ArrayList<>();
    private final List<AbstractAbility> abilities = new ArrayList<>();
    private int previousSelection = 0;
    private int currentSelection = 0;
    private AbstractAbility selectedAbility = null;

    public List<AbilityGroup> getGroups() { return groups; }
    public List<NewAbilityInstance> getInstances() { return instances; }
    public List<AbstractAbility> getAbilities() { return abilities; }

    public int getPrevSelected() { return previousSelection; }
    public int getSelected() { return currentSelection; }
    public AbstractAbility getSelectedAbility() { return selectedAbility; }

    public void setPrevSelected(int i) { previousSelection = i; }
    public void setSelected(int i) { currentSelection = i; }
    public void setSelectedAbility(AbstractAbility ability) { selectedAbility = ability; }

//    public void add(List<NewAbilityInstance> instanceList) {
    public void add(List<AbilityGroup> abilityGroups) {
//        instances.clear();
//        instances.addAll(instanceList);
//        instances.forEach(abilityInst -> abilities.addAll(abilityInst.getAbilities()));
        groups.clear();
        instances.clear();
        abilities.clear();
        groups.addAll(abilityGroups);
        groups.forEach(abilityGroup -> abilityGroup.getInstances().forEach(instance -> {
            instances.add(instance);
            abilities.add(instance.getAbility());
        }));
    }

    public List<AbstractAbility> getListToShow() {
        List<AbstractAbility> list = new ArrayList<>();
        instances.forEach(abilityInstance -> { if (abilityInstance.isAddToGUI()) list.add(abilityInstance.getAbility()); });
//        abilities.forEach(ability -> { if (ability.isAddToGUI()) list.add(ability.getAbility()); });
        return list;
    }

    public int getSelectableAbilityCount() {
//        List<AbstractAbility> list = new ArrayList<>();
//        instances.forEach(abilityInstance -> { if (!(abilityInstance.getAbility() instanceof PassiveAbility)) list.add(abilityInstance.getAbility()); });
//        abilities.forEach(abilityInstance -> { if (!(abilityInstance instanceof PassiveAbility)) list.add(abilityInstance); });
//        return list.size();
        return abilities.stream().filter(ability -> !(ability instanceof PassiveAbility)).toList().size();
    }

    public List<PassiveAbility> getPassives() {
        List<PassiveAbility> list = new ArrayList<>();
//        instances.forEach(abilityInstance -> { if (abilityInstance.getAbility() instanceof PassiveAbility passive) list.add(passive); });
        abilities.forEach(abilityInstance -> { if (abilityInstance instanceof PassiveAbility passive) list.add(passive); });
        return list;
    }

    public void select(int prev, int next) {
//        var list = getInstances();
//        list.removeIf(storageInstance -> storageInstance.getAbility() instanceof PassiveAbility);
//        int max = Math.max(0, list.size() - 1);
//        if (list.isEmpty()) return;
//        int p = Mth.clamp(prev, 0, max);
//        int n = Mth.clamp(scroll, 0, max);
//        list.get(p).setSelected(false);
//        list.get(n).setSelected(true);
//        selectedAbility = list.get(n).getAbility();
//        setPrevSelected(p);
//        setSelected(n);
        var list = getInstances();
        list.removeIf(storageInstance -> storageInstance.getAbility() instanceof PassiveAbility);
        int max = Math.max(0, list.size() - 1);
        if (list.isEmpty()) return;
        int p = Mth.clamp(prev, 0, max);
        int n = Mth.clamp(next, 0, max);
        list.get(p).setSelected(false);
        list.get(n).setSelected(true);
        setSelectedAbility(list.get(n).getAbility());
        setPrevSelected(p);
        setSelected(n);
    }

    @Nullable
    public NewAbilityInstance getInstanceInStorage(AbstractAbility ability) {
        for (NewAbilityInstance instance : instances) if (instance.match(ability)) return instance;
        return null;
    }

    @Nullable
    public AbilityGroup getGroup(AbstractAbility ability) {
        for (AbilityGroup group : groups) if (group.contains(ability)) return group;
        return null;
    }

    public boolean groupCooldown(AbstractAbility ability) {
        NewAbilityInstance inst = null;
        for (NewAbilityInstance instance : instances) {
            if (instance.getAbility().equals(ability)) {
                inst = instance;
                break;
            }
        }
        return inst != null && inst.getAbility().properties().triggersGroupCooldown();
    }

    public void save(CompoundTag tag) {
        var list = new ListTag();
//        instances.forEach(ability -> list.add(ability.save()));
//        if (!list.isEmpty()) tag.put("Abilities", list);
        groups.forEach(ability -> list.add(ability.save()));
        if (!list.isEmpty()) tag.put("Groups", list);
    }
    public void load(CompoundTag tag) {
//        var abilitiesTag = (ListTag) tag.get("Abilities");
//        if (abilitiesTag != null) {
//            abilitiesTag.forEach(tagInList -> {
//                var cTag = (CompoundTag) tagInList;
//                if (cTag.contains("Id")) {
//                    var id = cTag.getString("Id");
//                    var ability = ERegistries.getAbility(id);
//                    if (ability != null)
//                        instances.add(new NewAbilityInstance(cTag));
//                }
//            });
//        }
        var gTag = (ListTag) tag.get("Groups");
        if (gTag != null) {
            gTag.forEach(tagInList -> {
                var cTag = (CompoundTag) tagInList;
//                if (cTag.contains("Id")) {
//                    var id = cTag.getString("Id");
//                    var ability = ERegistries.getAbility(id);
//                    if (ability != null)
//                        instances.add(new NewAbilityInstance(cTag));
//                }
                var group = new AbilityGroup(cTag);
                groups.add(group);
            });
            if (!groups.isEmpty()) {
                groups.forEach(group -> group.getInstances().forEach(instance -> {
                    instances.add(instance);
                    abilities.add(instance.getAbility());
                }));
            }
        }
    }
}
