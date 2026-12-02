package eclipse.content.units.strikeline;

import arc.graphics.*;
import arc.math.geom.*;
import eclipse.content.turrets.*;
import eclipse.content.units.*;
import eclipse.defs.*;
import mindustry.*;
import mindustry.ai.types.*;
import mindustry.content.*;
import mindustry.entities.*;
import mindustry.entities.bullet.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.type.weapons.*;
import mindustry.world.blocks.defense.turrets.*;
import mindustry.world.blocks.units.*;
import mindustry.world.blocks.units.UnitFactory.*;
import mindustry.world.meta.*;

import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.units.UnitParts.*;
import static mindustry.type.ItemStack.*;

/**
 * The strike line, built in the vanilla Air Factory and reconstructors: Wraith (marks targets with Etched), Interceptor
 * (hunts aircraft and anti-air turrets, then players; never the core), Valkyrie (armour-piercing gunship), Tempest
 * (bomber that scatters mines), Leviathan (command ship: jamming pulse and point defence).
 */
public class StrikeLine extends UnitLine{
    public static UnitType wraith, interceptor, valkyrie, tempest, leviathan;

    public StrikeLine(){
        unit("wraith", "Wraith",
            "Fast reconnaissance craft. Its light guns mark targets with Etched, halving their armour for heavier guns.", """
            A fast reconnaissance craft. Its light guns mark targets as Etched, halving their armor for heavier guns. The start of the strike aircraft line.
            """);
        unit("interceptor", "Interceptor",
            "Anti-air fighter. Hunts aircraft and anti-air turrets with homing missiles; with none around it chases enemy players. It ignores the core.", """
            An anti-air fighter: it goes for aircraft first, then turrets that can shoot aircraft; with none around it chases enemy players and never attacks the core. Escort your ground army with a few.
            """);
        unit("valkyrie", "Valkyrie",
            "Gunship with rapid armour-piercing guns against air and ground.", """
            A gunship with rapid armor-piercing guns against both air and ground.
            """);
        unit("tempest", "Tempest",
            "Strategic bomber. Each bomb scatters mines that wait on the ground for the enemy. Ground targets only.", """
            A strategic bomber. Each bomb scatters mines that wait on the ground for the enemy. Ground targets only.
            """);
        unit("leviathan", "Leviathan",
            "Aerial command platform. Its jamming pulse slows enemy fire around it, point defences shoot down incoming bullets, and a heavy lance burns through targets.", """
            An aerial command platform. Its jamming pulse slows enemy fire around it, point defenses shoot down incoming bullets, and a heavy lance burns through targets. The Dominion sends it as a late boss.
            """);
    }

    @Override
    public void create(){
        wraith = flyer("wraith", t -> {
            t.health = 80f;
            t.speed = 3.4f;
            t.hitSize = 8f;
            t.accel = 0.15f;
            t.drag = 0.05f;
            t.weapons.add(new Weapon(){{
                x = 3f;
                reload = 18f;
                shootSound = Sounds.shoot;
                bullet = new BasicBulletType(3f, 7f){{
                    lifetime = 40f;
                    width = 6f;
                    height = 8f;
                    status = Munitions.etched; //marks targets for heavier guns
                    statusDuration = 60f * 2f;
                    frontColor = Color.valueOf("f2e27a");
                    backColor = Color.valueOf("b8a032");
                }};
            }});
        });

        interceptor = flyer("interceptor", t -> {
            t.health = 330f;
            t.speed = 3f;
            t.armor = 2f;
            t.hitSize = 11f;
            t.accel = 0.1f;
            t.drag = 0.04f;
            t.engineOffset = 7f; //the tail of the 64 px sprite
            //hunts anti-air: aircraft in range, then the nearest turret that can shoot aircraft; with neither it chases the
            //nearest enemy player. It never goes for the core or other buildings, and with no target at all it waits
            t.aiController = () -> new FlyingAI(){
                @Override
                public Teamc findTarget(float x, float y, float range, boolean air, boolean ground){
                    return findMainTarget(x, y, range, air, ground); //no fallback to the closest building
                }

                @Override
                public Teamc findMainTarget(float x, float y, float range, boolean air, boolean ground){
                    Unit flyer = Units.closestEnemy(unit.team, x, y, range, u -> u.isFlying() && u.checkTarget(air, ground));
                    if(flyer != null) return flyer;
                    Building antiAir = Geometry.findClosest(x, y, Vars.indexer.getEnemy(unit.team, BlockFlag.turret),
                        b -> b.block instanceof Turret tur && tur.targetAir);
                    if(antiAir != null) return antiAir;
                    Player player = Geometry.findClosest(x, y, Groups.player, p -> p.team() != unit.team && !p.dead() && p.unit().checkTarget(air, ground));
                    return player != null ? player.unit() : null;
                }
            };
            t.weapons.add(new Weapon("eclipse-interceptor-launcher"){{
                x = 4f;
                reload = 30f;
                shootSound = Sounds.shootMissileSmall;
                bullet = new MissileBulletType(5f, 22f){{
                    lifetime = 48f;
                    homingPower = 0.15f;
                    splashDamage = 16f;
                    splashDamageRadius = 18f;
                    width = 7f;
                    height = 10f;
                }};
            }});
        });

        valkyrie = flyer("valkyrie", t -> {
            t.health = 780f;
            t.speed = 1.9f;
            t.armor = 5f;
            t.hitSize = 15f;
            t.accel = 0.06f;
            t.drag = 0.03f;
            t.engineOffset = 11f; //the tail of the 96 px sprite
            t.engineSize = 3.5f;
            t.weapons.add(new Weapon("eclipse-valkyrie-gun"){{
                x = 8f;
                y = 1f;
                shootY = 4.5f;
                reload = 8f;
                shootSound = Sounds.shootDuo;
                bullet = ap(4f, 14f, 40f, 6f, 9f);
            }});
        });

        tempest = flyer("tempest", t -> {
            t.health = 7200f;
            t.speed = 1.1f;
            t.armor = 9f;
            t.hitSize = 26f;
            t.accel = 0.04f;
            t.drag = 0.02f;
            t.engineOffset = 13f; //the tail of the 128 px flying wing
            t.engineSize = 4.5f;
            t.targetAir = false;
            t.weapons.add(new Weapon(){{
                mirror = false;
                x = 0f;
                shootCone = 180f;
                ignoreRotation = true;
                reload = 40f;
                shootSound = Sounds.none;
                bullet = new BombBulletType(120f, 30f){{
                    width = height = 14f;
                    fragBullets = 4;
                    fragBullet = TurretBullets.mine(150f, 26f, 1.6f);
                    fragVelocityMin = 0.4f;
                    fragVelocityMax = 1f;
                }};
            }});
        });

        leviathan = flyer("leviathan", t -> {
            t.health = 22000f;
            t.speed = 0.7f;
            t.armor = 13f;
            t.hitSize = 34f;
            t.accel = 0.03f;
            t.drag = 0.02f;
            t.engineOffset = 26f; //the tail of the 224 px sprite
            t.engineSize = 7f;
            t.abilities.add(new JamPulseAbility());
            t.weapons.add(new PointDefenseWeapon("eclipse-leviathan-point-defense"){{
                x = 16f;
                y = -6f;
                reload = 8f;
                targetInterval = 6f;
                targetSwitchInterval = 6f;
                bullet = new BulletType(){{
                    shootEffect = Fx.sparkShoot;
                    hitEffect = Fx.pointHit;
                    maxRange = 120f;
                    damage = 25f;
                }};
            }}, new Weapon("eclipse-leviathan-lance"){{
                mirror = false;
                x = 0f;
                y = 12f;
                rotate = true;
                rotateSpeed = 2f;
                reload = 70f;
                shootY = 8.5f; //the lens of the lance sprite
                shootSound = Sounds.shootLancer;
                bullet = new LaserBulletType(360f){{
                    length = 220f;
                    colors = new Color[]{Color.valueOf("b37aff66"), Color.valueOf("b37aff"), Color.white};
                }};
            }});
        });

        ((UnitFactory)Blocks.airFactory).plans.add(new UnitPlan(wraith, 60f * 15f, with(Items.silicon, 15, copperWire, 5)));
        upgrade(Blocks.additiveReconstructor, wraith, interceptor);
        upgrade(Blocks.multiplicativeReconstructor, interceptor, valkyrie);
        upgrade(Blocks.exponentialReconstructor, valkyrie, tempest);
        upgrade(Blocks.tetrativeReconstructor, tempest, leviathan);
    }

    @Override
    public void research(Research r){
        r.reconstructorLine(Blocks.airFactory, wraith, interceptor, valkyrie, tempest, leviathan);
    }
}
