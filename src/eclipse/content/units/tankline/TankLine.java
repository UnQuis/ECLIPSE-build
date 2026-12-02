package eclipse.content.units.tankline;

import arc.graphics.*;
import eclipse.content.materials.acids.*;
import eclipse.content.turrets.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.entities.abilities.*;
import mindustry.entities.bullet.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.blocks.units.*;
import mindustry.world.blocks.units.UnitFactory.*;

import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.units.UnitParts.*;
import static mindustry.type.ItemStack.*;

/**
 * The tank line (Serpulo has no tanks), built in the vanilla Ground Factory and reconstructors: Reaper, Bulwark, Rampart,
 * Annihilator, Colossus. Armour-piercing carbide guns; the Rampart adds a frontal shield arc, the Annihilator etching
 * siege shells, the Colossus a piercing cannon and acid mortars.
 */
public class TankLine extends UnitLine{
    public static UnitType reaper, bulwark, rampart, annihilator, colossus;

    public TankLine(){
        unit("reaper", "Reaper",
            "Fast light tank. Its armour-piercing autocannon tears into buildings. Built in the Ground Factory.", """
            The first ECLIPSE tank: fast and light, with an armor-piercing autocannon that tears into buildings. Built in the Ground Factory; upgrade it in the reconstructors.
            """);
        unit("bulwark", "Bulwark",
            "Armoured tank with an armour-piercing cannon. Shrugs off light fire.", """
            An armored tank with an armor-piercing cannon that shrugs off light fire.
            """);
        unit("rampart", "Rampart",
            "Heavy tank with a frontal shield arc that soaks up incoming fire while its twin armour-piercing cannons work.", """
            A heavy tank. Its frontal shield arc soaks up incoming fire while its twin armor-piercing cannons work.
            """);
        unit("annihilator", "Annihilator",
            "Siege tank. Its long-range caustic shells etch armour for every gun behind it; armour-piercing guns cover its flanks. Crushes enemy blocks it rolls over.", """
            A siege tank. Its long-range caustic shells etch armor so every gun behind it hits harder, and it crushes enemy blocks it rolls over.
            """);
        unit("colossus", "Colossus",
            "Massive armoured tank. Its main cannon pierces armour and several targets in a row; two acid mortars leave corrosive pools behind the enemy line.", """
            The largest ECLIPSE tank. Its main cannon pierces armor and several targets in a row, and two acid mortars leave corrosive pools behind the enemy line. The Dominion sends it as a late boss.
            """);
    }

    @Override
    public void create(){
        reaper = tank("reaper", 48, 5, 38, t -> {
            t.health = 170f;
            t.armor = 3f;
            t.speed = 1.05f;
            t.hitSize = 9f;
            t.rotateSpeed = 3.5f;
            t.weapons.add(new Weapon("eclipse-reaper-gun"){{
                mirror = false;
                x = 0f;
                rotate = true;
                rotateSpeed = 5f;
                reload = 22f;
                shootY = 4f; //the barrel tip of the gun sprite
                recoil = 1f;
                shootSound = Sounds.shootDuo;
                bullet = ap(3.6f, 12f, 38f, 7f, 10f);
                bullet.buildingDamageMultiplier = 1.6f; //sabotage: rips into buildings
            }});
        });

        bulwark = tank("bulwark", 72, 7, 58, t -> {
            t.health = 620f;
            t.armor = 6f; //below a T3's 9: it arrives around wave 8, against early turrets
            t.speed = 0.72f;
            t.hitSize = 13f;
            t.weapons.add(new Weapon("eclipse-bulwark-cannon"){{
                mirror = false;
                x = 0f;
                rotate = true;
                rotateSpeed = 3f;
                reload = 45f;
                shootY = 5.5f; //the barrel tip of the cannon sprite
                recoil = 2f;
                shake = 1f;
                shootSound = Sounds.shootSalvo;
                bullet = ap(4.5f, 34f, 42f, 10f, 14f);
            }});
        });

        rampart = tank("rampart", 96, 10, 80, t -> {
            t.health = 1150f;
            t.armor = 11f;
            t.speed = 0.6f;
            t.hitSize = 17f;
            t.abilities.add(new ShieldArcAbility(){{
                radius = 34f;
                angle = 90f;
                regen = 0.6f;
                cooldown = 60f * 6f;
                max = 700f;
                width = 6f;
            }});
            t.weapons.add(new Weapon("eclipse-rampart-cannon"){{
                x = 6.5f;
                y = -3f;
                rotate = true;
                rotateSpeed = 2.5f;
                alternate = true;
                reload = 40f;
                shootY = 6.5f; //the barrel tips of the cannon sprite
                recoil = 2f;
                shootSound = Sounds.shootSalvo;
                bullet = ap(4.5f, 32f, 44f, 10f, 14f);
            }});
        });

        annihilator = tank("annihilator", 128, 10, 108, t -> {
            t.health = 9000f;
            t.armor = 14f;
            t.speed = 0.5f;
            t.hitSize = 26f;
            t.crushDamage = 2f;
            t.weapons.add(new Weapon("eclipse-annihilator-mortar"){{
                mirror = false;
                x = 0f;
                rotate = true;
                rotateSpeed = 1.5f;
                reload = 90f;
                shootY = 8.5f; //the muzzle brake of the mortar sprite
                recoil = 3f;
                shake = 3f;
                shootSound = Sounds.shootRipple;
                bullet = new ArtilleryBulletType(2.6f, 75f){{
                    splashDamage = 212f;
                    splashDamageRadius = 36f;
                    lifetime = 115f;
                    width = height = 16f;
                    status = Munitions.etched;
                    statusDuration = 60f * 6f;
                    frontColor = Color.valueOf("f2e27a");
                    backColor = Color.valueOf("b8a032");
                    hitEffect = Fx.sapExplosion;
                    collidesAir = false;
                }};
            }}, new Weapon("eclipse-annihilator-gun"){{
                x = 10f;
                y = -6f;
                rotate = true;
                reload = 15f;
                shootSound = Sounds.shootDuo;
                bullet = ap(4f, 60f, 45f, 8f, 11f);
            }});
        });

        colossus = tank("colossus", 200, 16, 168, t -> {
            t.health = 24000f;
            t.armor = 18f;
            t.speed = 0.4f;
            t.hitSize = 34f;
            t.crushDamage = 4f;
            t.weapons.add(new Weapon("eclipse-colossus-cannon"){{
                mirror = false;
                x = 0f;
                rotate = true;
                rotateSpeed = 1f;
                reload = 110f;
                shootY = 21f; //the muzzle brake of the cannon sprite
                recoil = 5f;
                shake = 5f;
                shootSound = Sounds.shootSpectre;
                bullet = new BasicBulletType(9f, 780f){{
                    pierceArmor = true;
                    pierce = true;
                    pierceCap = 4;
                    pierceBuilding = true;
                    width = 16f;
                    height = 26f;
                    lifetime = 32f;
                    frontColor = apFront;
                    backColor = apBack;
                    trailLength = 8;
                    trailWidth = 3f;
                    trailColor = apBack;
                    hitEffect = Fx.hitBulletBig;
                }};
            }}, new Weapon("eclipse-colossus-mortar"){{
                x = 14f;
                y = -10f;
                shootY = 6f; //the mouth of the mortar sprite
                rotate = true;
                rotateSpeed = 2f;
                reload = 70f;
                shootSound = Sounds.shootArtillerySap;
                bullet = acidMortarShell();
            }});
        });

        ((UnitFactory)Blocks.groundFactory).plans.add(new UnitPlan(reaper, 60f * 15f, with(Items.silicon, 10, Items.lead, 10, copperGear, 5)));
        upgrade(Blocks.additiveReconstructor, reaper, bulwark);
        upgrade(Blocks.multiplicativeReconstructor, bulwark, rampart);
        upgrade(Blocks.exponentialReconstructor, rampart, annihilator);
        upgrade(Blocks.tetrativeReconstructor, annihilator, colossus);
    }

    @Override
    public void research(Research r){
        r.reconstructorLine(Blocks.groundFactory, reaper, bulwark, rampart, annihilator, colossus);
    }

    /** The acid mortar shell the Colossus fires (the Dreadnought carries the same mortars). */
    public static BulletType acidMortarShell(){
        return new ArtilleryBulletType(2.6f, 0f){{
            splashDamage = 135f;
            splashDamageRadius = 26f;
            lifetime = 100f;
            width = height = 12f;
            status = Munitions.etched;
            statusDuration = 60f * 6f;
            frontColor = Acids.sulfuricAcid.color;
            backColor = Acids.sulfuricAcid.color.cpy().mul(0.7f);
            puddleLiquid = Acids.sulfuricAcid;
            puddles = 8;
            puddleRange = 16f;
            puddleAmount = 30f;
            collidesAir = false;
        }};
    }

}
