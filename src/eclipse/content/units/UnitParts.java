package eclipse.content.units;

import arc.func.*;
import arc.graphics.*;
import arc.math.geom.*;
import mindustry.content.*;
import mindustry.entities.abilities.*;
import mindustry.entities.bullet.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.type.*;
import mindustry.type.unit.*;
import mindustry.world.*;
import mindustry.world.blocks.units.*;
import mindustry.world.meta.*;

import static mindustry.type.ItemStack.*;

/** What the unit lines share: the tank and flyer bases, the armour-piercing round, reconstructor upgrades, regeneration. */
public class UnitParts{
    public static final Color apFront = Color.valueOf("c8ccd8"), apBack = Color.valueOf("50525e");

    /** A Serpulo tank: Erekir's tread system with Serpulo outlines and research costs. Treads are one strip per side. */
    public static UnitType tank(String name, int sprite, int treadX, int treadH, Cons<UnitType> setup){
        UnitType t = new TankUnitType(name){{
            constructor = TankUnit::create;
            outlineColor = Pal.darkOutline;
            researchCostMultiplier = 1f;
            envDisabled = Env.none;
            //left tread strip in sprite pixels from the centre; the game mirrors it and animates it
            int w = Math.max(4, sprite / 7);
            treadRects = new Rect[]{new Rect(treadX - sprite / 2f, (sprite - treadH) / 2f - sprite / 2f, w, treadH)};
        }};
        setup.get(t);
        return t;
    }

    public static UnitType flyer(String name, Cons<UnitType> setup){
        UnitType t = new UnitType(name){{
            constructor = UnitEntity::create;
            flying = true;
            lowAltitude = true;
            circleTarget = false;
        }};
        setup.get(t);
        return t;
    }

    /** Armour-piercing carbide round. */
    public static BasicBulletType ap(float speed, float damage, float lifetime, float width, float height){
        BasicBulletType b = new BasicBulletType(speed, damage);
        b.pierceArmor = true;
        b.lifetime = lifetime;
        b.width = width;
        b.height = height;
        b.frontColor = apFront;
        b.backColor = apBack;
        b.hitEffect = Fx.hitBulletBig;
        return b;
    }

    /** Adds upgrades to a reconstructor: from, to, from, to... */
    public static void upgrade(Block reconstructor, UnitType... pairs){
        Reconstructor r = (Reconstructor)reconstructor;
        for(int i = 0; i < pairs.length; i += 2) r.upgrades.add(new UnitType[]{pairs[i], pairs[i + 1]});
    }

    /** Regenerates this much health per tick. */
    public static RegenAbility regen(float perTick){
        RegenAbility r = new RegenAbility();
        r.amount = perTick;
        return r;
    }
}
