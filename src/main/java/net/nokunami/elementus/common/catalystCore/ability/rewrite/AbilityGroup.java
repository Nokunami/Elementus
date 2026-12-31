package net.nokunami.elementus.common.catalystCore.ability.rewrite;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.nokunami.elementus.common.capability.abilityData.AbilityData;
import net.nokunami.elementus.common.catalystCore.ability.AbilityStorageInstance;
import net.nokunami.elementus.common.catalystCore.ability.AbstractAbility;
import net.nokunami.elementus.common.registry.ERegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class AbilityGroup {
    private List<NewAbilityInstance> instances = new ArrayList<>();

    public AbilityGroup(NewAbilityInstance... instance) { if (instance != null) instances.addAll(List.of(instance)); }
    public AbilityGroup(List<NewAbilityInstance> instance) { instances.addAll(instance); }

    public List<NewAbilityInstance> getInstances() { return instances; }

    public int size() { return instances.size(); }
    public boolean isEmpty() { return instances.isEmpty(); }

    public boolean contains(AbstractAbility ability) {
        for (NewAbilityInstance instance : instances) {
            if (instance.match(ability)) return true;
        }
        return false;
    }

//    public List<AbilityStorageInstance> toInstanceList(int selected, AbilityData data) {
//        var cooldowns = data.getCooldowns();
//        List<AbilityStorageInstance> list = new ArrayList<>();
//        abilities.forEach(ability -> list.add(new AbilityStorageInstance(ability, selected == data.getSelection(), ability.showOnClient(cooldowns))));
//        return list;
//    }

//    public AbilityStorageInstance toStorageInstance(int i, int selected, AbilityData data) {
//        var ability = getAbility(i);
//        return new AbilityStorageInstance(ability, selected, data);
//    }

    @Nullable
    public CompoundTag save() {
        var tag = new CompoundTag();
        var list = new ListTag();
        instances.forEach(instance -> list.add(instance.save()));

        tag.put("Abilities", list);
        return isEmpty() ? null : tag;
    }
    public AbilityGroup(CompoundTag tag) {
        var group = (ListTag) tag.get("Abilities");
        if (group != null) {
            group.forEach(tagInList -> {
                var cTag = (CompoundTag) tagInList;
                var instance = new NewAbilityInstance(cTag);
                instances.add(instance);
            });
        }
    }

    public static AbilityGroup fromNetwork(FriendlyByteBuf buf) { return new AbilityGroup(buf); }
    private AbilityGroup(FriendlyByteBuf buf) { instances = buf.readList(NewAbilityInstance::fromNetwork); }

    public static void toNetwork(FriendlyByteBuf buf, AbilityGroup instance) { instance.toNetwork(buf); }
    private void toNetwork(FriendlyByteBuf buf) { buf.writeCollection(instances, NewAbilityInstance::toNetwork); }
}