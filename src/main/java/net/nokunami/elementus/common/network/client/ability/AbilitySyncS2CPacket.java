package net.nokunami.elementus.common.network.client.ability;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import net.nokunami.elementus.client.AbilityDataClient;
import net.nokunami.elementus.common.catalystCore.ability.rewrite.NewAbilityInstance;
import net.nokunami.elementus.common.catalystCore.ability.rewrite.NewAbilityStorage;

import java.util.List;
import java.util.function.Supplier;

public class AbilitySyncS2CPacket {
    List<NewAbilityInstance> abilities;

    public AbilitySyncS2CPacket(NewAbilityStorage abilityStorage) {
        abilities = abilityStorage.getInstances();
    }

    public AbilitySyncS2CPacket(FriendlyByteBuf buf) {
        abilities = buf.readList(NewAbilityInstance::fromNetwork);
    }
    public void toBytes(FriendlyByteBuf buf) {
        buf.writeCollection(abilities, NewAbilityInstance::toNetwork);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
//            abilities.removeIf(inst -> !inst.addToGUI());
//            AbilityDataClient.addAbilities(abilities);
        });
        ctx.get().setPacketHandled(true);
    }
}
