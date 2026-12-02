package eclipse.content.units.dreadnought;

import arc.graphics.*;
import eclipse.content.support.titanmanufacturingcomplex.*;
import eclipse.content.units.*;
import eclipse.defs.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.entities.abilities.*;
import mindustry.entities.bullet.*;
import mindustry.gen.*;
import mindustry.type.*;

import static eclipse.content.units.UnitParts.*;
import static eclipse.content.units.tankline.TankLine.*;

/** The Dreadnought titan: one per team, built only in the Titan Manufacturing Complex. */
public class Dreadnought extends UnitLine{
    public static UnitType dreadnought;

    public Dreadnought(){
        unit("dreadnought", "Dreadnought",
            "Titan-class tank. Twin armour-piercing heavy cannons, a heat lance, acid mortars, a broad frontal shield and a jamming pulse. Only one per team.", """
            The titan: twin armor-piercing heavy cannons, a heat lance, acid mortars, a broad frontal shield and a jamming pulse. Only one per team, built in the Titan Manufacturing Complex.
            """);
    }

    @Override
    public void create(){
        dreadnought = tank("dreadnought", 256, 18, 216, t -> {
            t.health = 60000f;
            t.armor = 24f;
            t.speed = 0.3f;
            t.hitSize = 42f;
            t.crushDamage = 6f;
            t.abilities.add(new ShieldArcAbility(){{
                radius = 60f;
                angle = 100f;
                regen = 2f;
                cooldown = 60f * 8f;
                max = 3000f;
                width = 8f;
            }}, new JamPulseAbility());
            t.weapons.add(new Weapon("eclipse-dreadnought-cannon"){{
                x = 15f;
                y = 6f;
                rotate = true;
                rotateSpeed = 1f;
                alternate = true;
                reload = 120f;
                shootY = 17f; //the muzzle of the cannon sprite
                recoil = 5f;
                shake = 6f;
                shootSound = Sounds.shootSpectre;
                bullet = new BasicBulletType(9f, 300f){{
                    pierceArmor = true;
                    pierce = true;
                    pierceCap = 4;
                    pierceBuilding = true;
                    width = 18f;
                    height = 28f;
                    lifetime = 34f;
                    frontColor = Color.valueOf("c8ccd8");
                    backColor = Color.valueOf("50525e");
                    trailLength = 10;
                    trailWidth = 3.5f;
                    trailColor = Color.valueOf("50525e");
                    hitEffect = Fx.hitBulletBig;
                }};
            }}, new Weapon("eclipse-dreadnought-lance"){{
                mirror = false;
                x = 0f;
                y = -10f;
                rotate = true;
                rotateSpeed = 1.5f;
                reload = 100f;
                shootY = 9.25f; //the lens of the heat lance sprite
                shootSound = Sounds.shootLancer;
                bullet = new LaserBulletType(220f){{
                    length = 260f;
                    width = 20f;
                    status = StatusEffects.melting;
                    statusDuration = 120f;
                    colors = new Color[]{Color.valueOf("ff8a3d66"), EclipsePal.heatGlow, Color.white};
                }};
            }}, new Weapon("eclipse-colossus-mortar"){{
                x = 15f;
                y = -18f;
                shootY = 6f; //the mouth of the mortar sprite
                rotate = true;
                rotateSpeed = 2f;
                reload = 70f;
                shootSound = Sounds.shootArtillerySap;
                bullet = acidMortarShell(); //the Colossus's acid mortars
            }});
        });
    }

    @Override
    public void research(Research r){
        r.after(TitanManufacturingComplex.titanComplex, dreadnought);
    }
}
