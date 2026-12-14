package nikolai.mododel.megasword;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.Level;

import java.util.*;

import static net.minecraft.tags.DamageTypeTags.BYPASSES_SHIELD;

public class Megasword implements ModInitializer {
public static final String MODID="megasword";
private static final Set<UUID > CHEST_FLAYERS=new HashSet<>();
private static Item flyChestplate;


    @Override
    public void onInitialize() {
        ResourceKey<Item> key = ResourceKey.create(
                Registries.ITEM,
                Identifier.fromNamespaceAndPath(MODID, "supnir_mech")
        );
        Item.Properties properties =
                new Item.Properties()
                        .setId(key)
                        .sword(ToolMaterial.NETHERITE, 1563.0F, -2.4F)
                        .durability(69)
                        .fireResistant();
        Registry.register(BuiltInRegistries.ITEM, key, new Item(properties) {
            @Override
            public void inventoryTick(ItemStack stack, ServerLevel level,
                                      Entity owner, EquipmentSlot slot) {
                if (slot == EquipmentSlot.MAINHAND && owner instanceof ServerPlayer player) {
                    if (!player.hasEffect(MobEffects.REGENERATION)) {
                        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 50));
                    }

                    if (!player.hasEffect(MobEffects.FIRE_RESISTANCE)) {
                        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 50));
                    }
                }
            }
        });

        ResourceKey<Item> magicKey = ResourceKey.create(
                Registries.ITEM,
                Identifier.fromNamespaceAndPath(MODID, "magic_mech")
        );
        Item.Properties swordProperties =
                new Item.Properties()
                        .setId(key)
                        .sword(ToolMaterial.DIAMOND, 496.0F, -2.4F)
                        .durability(71)
                        .fireResistant();
        Registry.register(BuiltInRegistries.ITEM, key, new Item(swordProperties) {
            @Override
            public void inventoryTick(ItemStack stack, ServerLevel level,
                                      Entity owner, EquipmentSlot slot) {
                if (slot == EquipmentSlot.MAINHAND && owner instanceof ServerPlayer player) {
                    if (!player.hasEffect(MobEffects.REGENERATION)) {
                        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 50));
                    }

                    if (!player.hasEffect(MobEffects.FIRE_RESISTANCE)) {
                        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 50));
                    }
                }
            }
        });


         ResourceKey<Item> shieldKey=ResourceKey.create(
                 Registries.ITEM,
                 Identifier.fromNamespaceAndPath(MODID,"magic_shield")
         );
         Item.Properties shieldProperties=new Item.Properties()
                 .setId(shieldKey)
                 .durability(428)
                 .enchantable(23)
                 .fireResistant()
                 .component(DataComponents.BLOCKS_ATTACKS,new
                         BlocksAttacks(
                                 0.25f,0f,
                         List.of(
                                 new BlocksAttacks.DamageReduction(90f, Optional.empty(),
                                         0f,1f)
                         ),//3f есле урон менше чем снос 3-сердец то урон не ухутшает щит...
                         new BlocksAttacks.ItemDamageFunction(3f,1f,1f),
                         Optional.empty(),
                         Optional.of(SoundEvents.SHIELD_BLOCK),
                         Optional.of(SoundEvents.SHIELD_BREAK)));

         Registry.register(BuiltInRegistries.ITEM,shieldKey,new ShieldItem(shieldProperties){
            @Override
            public void  inventoryTick(ItemStack stack,ServerLevel level,
                                       Entity owner,EquipmentSlot slot){
                if(
                        (slot== EquipmentSlot.MAINHAND || slot==EquipmentSlot.OFFHAND) &&
                owner instanceof ServerPlayer  player &&
                                player.isBlocking()

                ){
                   player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE,10,4));
//код отталкивания щита
                if(player.tickCount %20==0){
                    List<LivingEntity> other=level.getEntitiesOfClass(
                            LivingEntity.class,
                            player.getBoundingBox().inflate(9.0),
                            e ->e !=player && e.isAlive()
                    );
                    for (LivingEntity e : other) {
                        double dx = e.getX() - player.getX();
                        double dz = e.getZ() - player.getZ();
                        double len = Math.sqrt(dx * dx + dz * dz);
                        if (len > 0.01) {
                            double power = 1.5;
                            e.push(dx / len * power, 0.4, dz / len * power);
                        }
                    }
                }
                }

            }

         });

        ResourceKey<Item> helmetKey=ResourceKey.create(
                Registries.ITEM,
                Identifier.fromNamespaceAndPath(MODID,"magic_helmet")
        );

        Item.Properties helmetProperties=new Item.Properties()
                .setId( helmetKey)
                .humanoidArmor(ArmorMaterials.DIAMOND, ArmorType.HELMET)
                .durability(66);
        Registry.register(BuiltInRegistries.ITEM,helmetKey,new Item(helmetProperties)
        {
            @Override
            public void inventoryTick(ItemStack stack, ServerLevel level,
                                      Entity owner, EquipmentSlot slot) {
                if(slot==EquipmentSlot.HEAD && owner instanceof ServerPlayer player){
                    player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,200));
                    player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,300));
                }
            }
        });
        //лук...
        ResourceKey<Item> bowKey=ResourceKey.create(
                Registries.ITEM,
                Identifier.fromNamespaceAndPath(MODID,"magic_bow")
        );
        Item.Properties bowProperties=new Item.Properties()
                .setId(bowKey)
                .durability(64)
                .enchantable(22);
        Registry.register(BuiltInRegistries.ITEM,bowKey,new BowItem(bowProperties) {

            @Override
            protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon,
                                                  ItemStack projectile,boolean isCrit){
                Projectile entity=super.createProjectile(level,shooter,weapon,projectile,isCrit);
                if(entity instanceof AbstractArrow arrow){
                    arrow.setBaseDamage(10.0f);
                }
                return entity;
            }

            @Override
            protected void shoot(ServerLevel level, LivingEntity shooter, InteractionHand hand,
                                 ItemStack weapon, List<ItemStack> projectiles,
                                 float speed, float inaccuracy, boolean isCrit, LivingEntity target) {
                List <ItemStack>  allProjectiles=new ArrayList<>(projectiles);
                if (!projectiles.isEmpty()) {
                    ItemStack baseArrow = projectiles.get(0);
                    for (int i = 0; i < 5; i++) {
                        ItemStack extraArrow = baseArrow.copy();
                        extraArrow.set(DataComponents.INTANGIBLE_PROJECTILE, Unit.INSTANCE);
                        allProjectiles.add(extraArrow);
                    }
                }

                super.shoot(level, shooter, hand, weapon, allProjectiles, speed, 8.0F, isCrit, target);
            }
        });
// тут летают в броне
        ResourceKey<Item> chestKey=ResourceKey.create(
          Registries.ITEM,
          Identifier.fromNamespaceAndPath(MODID,"fly_chestplate")
        );

        Item.Properties chestProperties=new Item.Properties()
                .setId(chestKey)
                .humanoidArmor(ArmorMaterials.NETHERITE,ArmorType.CHESTPLATE)
                .durability(682)
                .fireResistant();
        flyChestplate = Registry.register(BuiltInRegistries.ITEM, chestKey, new Item(chestProperties));

        ServerTickEvents.END_SERVER_TICK.register(
                server -> {
                    for (ServerPlayer player : server.getPlayerList().getPlayers()){
                        if(player.isCreative() || player.isSpectator()){
                            CHEST_FLAYERS.remove(player.getUUID());
                            continue;
                        }
                        Abilities abilities=player.getAbilities();
                        boolean chestOn=player.getItemBySlot(EquipmentSlot.CHEST).is(flyChestplate);
                        if(chestOn && !abilities.mayfly){
                            abilities.mayfly=true;
                            player.onUpdateAbilities();
                        } else if (!chestOn  && CHEST_FLAYERS.remove(player.getUUID())) {
                            abilities.mayfly=false;
                            abilities.flying=false;
                            player.onUpdateAbilities();
                        }

                    }
                }
        );
    }
}
//new BlocksAttacks.DamageReduction(90f, Optional.empty(),    75
//import net.minecraft.world.entity.Entity;      15
//.sword(ToolMaterial.NETHERITE, 1563.0F, -2.4F)        32
//Item.Properties shieldProperties=new Item.Properties()
//if (slot == EquipmentSlot.MAINHAND && owner instanceof ServerPlayer player) {      223
//код отталкивания щита      100
// тут летают в броне    208
//
//
//