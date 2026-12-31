package net.nokunami.elementus.common.network.client.ability;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import net.nokunami.elementus.client.NewAbilityDataClient;
import net.nokunami.elementus.common.catalystCore.ability.rewrite.AbilityGroup;
import net.nokunami.elementus.common.catalystCore.ability.rewrite.NewAbilityStorage;

import java.util.List;
import java.util.function.Supplier;

public class AbilityListSyncS2CPacket {
//    List<AbilityStorageInstance> abilities;
//    List<NewAbilityInstance> abilities;
    List<AbilityGroup> abilities;

//    public AbilityListSyncS2CPacket(AbilityStorage abilityStorage) { abilities = abilityStorage.getAbilitiesInStorage(); }
//    public AbilityListSyncS2CPacket(AbilityStorageNew abilityStorage) {
    public AbilityListSyncS2CPacket(NewAbilityStorage abilityStorage) {
//        abilities = abilityStorage.getInstances();
//        abilityGroups = abilityStorage.abilitiesGroups();
        abilities = abilityStorage.getGroups();
    }

    public AbilityListSyncS2CPacket(FriendlyByteBuf buf) {
//        abilities = buf.readList(AbilityStorageInstance::fromNetwork);
//        abilityGroups = buf.readList(AbilityGroup::fromNetwork);
//        abilities = buf.readList(NewAbilityInstance::fromNetwork);
        abilities = buf.readList(AbilityGroup::fromNetwork);
    }
    public void toBytes(FriendlyByteBuf buf) {
//        buf.writeCollection(abilities, AbilityStorageInstance::toNetwork);
//        buf.writeCollection(abilityGroups, AbilityGroup::toNetwork);
//        buf.writeCollection(abilities, NewAbilityInstance::toNetwork);
        buf.writeCollection(abilities, AbilityGroup::toNetwork);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
//            abilities.removeIf(inst -> !inst.isAddToGUI());
//            var list = abilities;
//            list.removeIf(group -> group.);

//            AbilityDataClient.addAbilities(abilities, abilityGroups);
//            AbilityDataClient.addAbilities(abilities);
//            NewAbilityDataClient.addAbilitiesToStorage(abilities);
            NewAbilityDataClient.addGroup(abilities);
        });
        ctx.get().setPacketHandled(true);
    }
}
