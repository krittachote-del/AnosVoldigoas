package com.example.anos;

import com.example.anos.entity.AnosVoldigoadEntity;
import com.example.anos.item.RuinSwordItem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(AnosVoldigoadMod.MODID)
public class AnosVoldigoadMod {
    public static final String MODID = "anos_voldigoad";

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    public static final RegistryObject<EntityType<AnosVoldigoadEntity>> ANOS = ENTITIES.register("anos_voldigoad",
            () -> EntityType.Builder.of(AnosVoldigoadEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .fireImmune()
                    .build(MODID + ":anos_voldigoad"));

    public static final RegistryObject<Item> RUIN_SWORD = ITEMS.register("ruin_sword",
            () -> new RuinSwordItem(new Item.Properties().fireResistant()));

    public AnosVoldigoadMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(bus);
        ITEMS.register(bus);
        bus.addListener(this::onAttributes);
    }

    private void onAttributes(EntityAttributeCreationEvent event) {
        event.put(ANOS.get(), AnosVoldigoadEntity.createAttributes().build());
    }
}
