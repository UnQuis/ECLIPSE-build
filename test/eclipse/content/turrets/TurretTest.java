package eclipse.content.turrets;

import arc.struct.*;
import eclipse.content.turrets.cloudbreaker.*;
import eclipse.content.turrets.heatlance.*;
import eclipse.content.turrets.orbitalweaponsplatform.*;
import eclipse.content.turrets.orbitalweaponsplatform.OrbitalPlatform.*;
import eclipse.content.turrets.primer.*;
import eclipse.content.turrets.stardustlauncher.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.entities.bullet.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.defense.turrets.*;
import org.junit.jupiter.api.*;

import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.propellants.Propellants.*;
import static eclipse.content.materials.EclipseItems.*;
import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/** ECLIPSE ammunition in vanilla and ECLIPSE turrets, coolant, and the Orbital Weapons Platform's propellants. */
class TurretTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    @Test
    void vanillaTurretsTakeTheirEclipseAmmoBesideTheirOwn(){
        Seq<String> bad = new Seq<>();
        for(Block b : Munitions.turrets()){
            ItemTurret t = (ItemTurret)b;
            BulletType piercing = t.ammoTypes.get(tungstenCarbide), caustic = t.ammoTypes.get(sulfur);
            if(piercing == null && caustic == null) bad.add(b.name + ": no ECLIPSE ammo");
            if(piercing != null && !piercing.pierceArmor) bad.add(b.name + ": carbide doesn't pierce armour");
            if(caustic != null && caustic.status != Munitions.etched) bad.add(b.name + ": sulfur doesn't etch");
            if(t.ammoTypes.size < 2) bad.add(b.name + ": lost its vanilla ammo");
        }
        assertTrue(bad.isEmpty(), () -> bad.toString("\n"));
        world(20, 20);
        Building duo = place(Blocks.duo, 5, 5), hail = place(Blocks.hail, 5, 8);
        assertTrue(duo.acceptItem(duo, tungstenCarbide), "the Duo refuses carbide");
        assertTrue(hail.acceptItem(hail, sulfur), "the Hail refuses sulfur");
        assertFalse(duo.acceptItem(duo, sulfur), "the Duo takes sulfur");
    }

    @Test
    void blastCompoundInEclipseTurretsMarksTargetsBlasted(){
        Seq<String> unblasted = new Seq<>();
        for(Block b : content.blocks()){
            //the Stardust Launcher's clouds do no damage themselves: the Primer's detonation blasts
            if(!b.name.startsWith("eclipse-") || b == StardustLauncher.stardustLauncher || !(b instanceof ItemTurret t) || !t.ammoTypes.containsKey(Items.blastCompound)) continue;
            BulletType blast = t.ammoTypes.get(Items.blastCompound);
            if(blast.status != StatusEffects.blasted && (blast.fragBullet == null || blast.fragBullet.status != StatusEffects.blasted)) unblasted.add(b.name);
        }
        assertTrue(unblasted.isEmpty(), () -> "blast compound without Blasted: " + unblasted);
    }

    /** An enemy Fortress (armour 9) that never moves or fights back. */
    static Unit fortress(int x, int y){
        Unit u = UnitTypes.fortress.create(Team.crux);
        u.set(x * 8f, y * 8f);
        u.apply(StatusEffects.unmoving, 60f * 600f);
        u.apply(StatusEffects.disarmed, 60f * 600f);
        u.add();
        return u;
    }

    /** Health one bullet takes off the unit on a direct hit. */
    static float hit(BulletType type, Building shooter, Unit target){
        float before = target.health;
        Bullet b = type.create(shooter, Team.sharded, target.x, target.y, 0f);
        b.collision(target, target.x, target.y);
        b.remove();
        return before - target.health;
    }

    @Test
    void carbideIgnoresArmourEtchedHalvesItAndSulfurSplashEtches(){
        world(40, 40);
        Building duo = place(Blocks.duo, 5, 5), ripple = place(Blocks.ripple, 5, 10);
        Unit a = fortress(20, 5), b = fortress(20, 10), etched = fortress(20, 15), splashed = fortress(20, 20);
        etched.apply(Munitions.etched, 60f * 30f);
        step(2);
        BulletType carbide = ((ItemTurret)Blocks.duo).ammoTypes.get(tungstenCarbide), graphite = ((ItemTurret)Blocks.duo).ammoTypes.get(Items.graphite);
        float armour = UnitTypes.fortress.armor;
        assertEquals(carbide.damage, hit(carbide, duo, a), 0.01f, "carbide's damage through armour");
        assertEquals(graphite.damage - armour, hit(graphite, duo, b), 0.01f, "graphite's damage against full armour (reference)");
        assertEquals(armour / 2f, etched.armorOverride, 0.01f, "an etched unit's armour");
        assertEquals(graphite.damage - armour / 2f, hit(graphite, duo, etched), 0.01f, "graphite's damage against etched armour");
        BulletType shell = ((ItemTurret)Blocks.ripple).ammoTypes.get(sulfur);
        Bullet s = shell.create(ripple, Team.sharded, splashed.x, splashed.y, 0f);
        shell.hit(s, splashed.x, splashed.y);
        s.remove();
        assertTrue(splashed.hasEffect(Munitions.etched), "sulfur splash didn't etch");
    }

    @Test
    void turretDescriptionsStateTheirRealLimits(){
        LimitedTurret mines = (LimitedTurret)Cloudbreaker.cloudbreaker;
        assertTrue(mines.description.contains("up to " + mines.maxActive + " at a time"), "the Cloudbreaker's mine limit: " + mines.description);
        Turret beam = (Turret)HeatLance.heatLance;
        String heat = "up to " + Math.round(beam.heatRequirement * beam.maxHeatEfficiency) + ", makes the beam " + beam.maxHeatEfficiency + " times";
        assertTrue(beam.description.contains(heat), "the Heat Lance's strongest heat: " + beam.description);
    }

    @Test
    void noStardustItemMakesTheSupernovaMoreThanSixTimesASandOne(){
        //explosive ammo used to add nine times what sand does: one Primer then beat defences worth many times its price
        float sand = FuseBulletType.cloudDamage(Items.sand);
        Seq<String> strong = new Seq<>();
        for(Item item : StardustLauncher.stardustItems()) if(FuseBulletType.cloudDamage(item) > sand * 6f) strong.add(item.name);
        assertTrue(strong.isEmpty(), () -> "too strong in the Supernova: " + strong);
    }

    @Test
    void vanillaTurretsTakeLiquidNitrogenAsCoolant(){
        world(20, 20);
        Building salvo = place(Blocks.salvo, 10, 10);
        liquidSource(9, 10, liquidNitrogen);
        step(120);
        assertTrue(salvo.liquids.get(liquidNitrogen) > 0f, "the Salvo refused liquid nitrogen");
    }

    @Test
    void noBulletEffectIsSizedByTheBulletsAngle(){
        //regression: Fx.dynamicExplosion reads its rotation as its size, and a bullet's effects get the bullet's angle
        //(0-360): a screen-filling explosion that lasts minutes (found on Scrabba's claw)
        ObjectMap<BulletType, String> bullets = new ObjectMap<>();
        for(UnitType u : content.units()) if(u.name.startsWith("eclipse-")) for(Weapon w : u.weapons) collect(w.bullet, u.name, bullets);
        for(Block b : content.blocks()){
            if(!b.name.startsWith("eclipse-")) continue;
            if(b instanceof ItemTurret t) for(BulletType bt : t.ammoTypes.values()) collect(bt, b.name, bullets);
            if(b instanceof LiquidTurret t) for(BulletType bt : t.ammoTypes.values()) collect(bt, b.name, bullets);
            if(b instanceof PowerTurret t) collect(t.shootType, b.name, bullets);
            if(b instanceof ContinuousTurret t) collect(t.shootType, b.name, bullets);
        }
        assertFalse(bullets.isEmpty(), "no bullets found to check");
        Seq<String> angled = new Seq<>();
        for(ObjectMap.Entry<BulletType, String> e : bullets){
            BulletType bt = e.key;
            if(bt.hitEffect == Fx.dynamicExplosion || bt.despawnEffect == Fx.dynamicExplosion || bt.shootEffect == Fx.dynamicExplosion || bt.smokeEffect == Fx.dynamicExplosion) angled.addUnique(e.value);
        }
        assertTrue(angled.isEmpty(), () -> "Fx.dynamicExplosion on a bullet of " + angled);
    }

    /** A bullet and everything it spawns (frags, interval bullets, lightning, spawned bullets), with who fires it. */
    static void collect(BulletType b, String owner, ObjectMap<BulletType, String> out){
        if(b == null || out.containsKey(b)) return;
        out.put(b, owner);
        collect(b.fragBullet, owner, out);
        collect(b.intervalBullet, owner, out);
        collect(b.lightningType, owner, out);
        for(BulletType s : b.spawnBullets) collect(s, owner, out);
    }

    @Test
    void theOrbitalPlatformBurnsItsBestPropellantAndChargesAtHalfSpeedWithout(){
        world(30, 30);
        OrbitalBuild platform = (OrbitalBuild)place(OrbitalWeaponsPlatform.orbitalPlatform, 15, 15, 0);
        assertEquals(0.5f, ((OrbitalPlatform)platform.block).noPropellantSpeed, "charge speed without propellant");
        assertNull(platform.propellant(), "found propellant in an empty platform");
        assertFalse(platform.acceptLiquid(null, Liquids.water), "takes water");
        assertTrue(platform.acceptLiquid(null, hydrazine), "refuses hydrazine");
        platform.liquids.add(reformate, 30f);
        platform.liquids.add(oxygen, 30f);
        assertEquals(1f, platform.propellant().speed(), "reformate and oxygen");
        platform.liquids.add(hydrogenPeroxide, 30f);
        assertEquals(1.25f, platform.propellant().speed(), "hydrogen peroxide");
        platform.liquids.add(hydrazine, 30f);
        assertEquals(1.25f, platform.propellant().speed(), "hydrazine without dinitrogen tetroxide burned");
        platform.liquids.add(dinitrogenTetroxide, 30f);
        assertEquals(1.5f, platform.propellant().speed(), "hydrazine and dinitrogen tetroxide");
    }
}
