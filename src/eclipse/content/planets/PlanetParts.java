package eclipse.content.planets;

import arc.graphics.*;
import arc.graphics.g3d.*;
import arc.math.*;
import arc.math.geom.*;
import arc.util.*;
import mindustry.content.*;
import mindustry.game.*;
import mindustry.graphics.*;
import mindustry.graphics.g3d.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

/**
 * What the planets share: the planet itself, and terrain blocks that play exactly like the vanilla ones they stand in for
 * ({@link #like}): sands still give sand, water still pumps water, moss keeps its spore bonus and shale its oil, so every
 * free-play chain works the same; only the look is new. Edges between floors and the shallow-water blends are generated
 * by the game.
 */
public class PlanetParts{
    /** Scratch matrices for drawing the start sector's outline. */
    static final Mat3D projection = new Mat3D(), transform = new Mat3D();

    /**
     * A faction planet. Research is shared with Serpulo (its tech tree; EclipseTechTree shows Serpulo content on it),
     * sectors are generated, and it is reached from Serpulo the way Erekir is (launch candidates).
     */
    public static Planet planet(String name, FactionPlanetGenerator gen, Color atmosphereTint, Color iconTint, Color cloudTint, float orbit){
        Planet p = new Planet(name, Planets.sun, 1f, 3){{
            generator = gen; //(parameters are named *Tint: Planet has its own icon and color fields that would shadow them)
            meshLoader = () -> new HexMesh(this, 6);
            cloudMeshLoader = () -> new MultiMesh(
                new HexSkyMesh(this, 11, 0.15f, 0.13f, 5, cloudTint.cpy().a(0.75f), 2, 0.45f, 0.9f, 0.38f),
                new HexSkyMesh(this, 1, 0.6f, 0.16f, 5, Color.white.cpy().lerp(cloudTint, 0.4f).a(0.75f), 2, 0.45f, 1f, 0.41f)
            );
            atmosphereColor = atmosphereTint;
            atmosphereRadIn = 0.02f;
            atmosphereRadOut = 0.3f;
            iconColor = iconTint;
            landCloudColor = cloudTint;
            orbitRadius = orbit;
            //selectable on the planet map from the start, like Serpulo and Erekir (the map only offers unlocked planets,
            //planets you already hold a sector on, or launch targets)
            alwaysUnlocked = true;
            startSector = 15;
            allowLaunchToNumbered = true;
            allowLaunchSchematics = true;
            allowLaunchLoadout = true;
            allowSectorInvasion = true;
            allowWaves = true;
            defaultCore = Blocks.coreShard;
            //shared research: the Serpulo tree (vanilla + ECLIPSE) counts here too
            techTree = Planets.serpulo.techTree;
            ruleSetter = r -> {
                r.waveTeam = Team.crux;
                r.placeRangeCheck = false;
            };
            launchCandidates.add(Planets.serpulo);
        }

            /**
             * The start sector is generated, not a preset, so the planet map draws it like any other sector
             * and it is easy to miss: it pulses gold, as vanilla pulses Ground Zero and Onset, until first landed on.
             */
            @Override
            public void renderSectors(VertexBatch3D batch, Camera3D cam, PlanetParams params){
                Sector start = sectors.get(startSector);
                if(!start.hasSave()){
                    //before the planet map's own lines: what super draws after them (its hover grid) would hide these
                    projection.set(batch.proj());
                    batch.proj().mul(getTransform(transform));
                    drawSelection(batch, start, Tmp.c1.set(Pal.accent).lerp(Color.white, Mathf.absin(Time.time, 10f, 1f)).a(params.uiAlpha), 0.026f, -0.001f);
                    batch.flush(Gl.triangles);
                    batch.proj().set(projection);
                }
                super.renderSectors(batch, cam, params);
            }
        };
        Planets.serpulo.launchCandidates.add(p);
        return p;
    }

    /**
     * Gives a new floor the gameplay of a vanilla one: speed, status, liquid and item it gives, attributes, sounds. Its
     * attributes include ECLIPSE's (Biomes, loaded before every definition).
     */
    public static <T extends Floor> T like(T to, Block vanilla){
        Floor from = vanilla.asFloor();
        to.speedMultiplier = from.speedMultiplier;
        to.dragMultiplier = from.dragMultiplier;
        to.damageTaken = from.damageTaken;
        to.drownTime = from.drownTime;
        to.walkEffect = from.walkEffect;
        to.walkSound = from.walkSound;
        to.walkSoundVolume = from.walkSoundVolume;
        to.walkSoundPitchMin = from.walkSoundPitchMin;
        to.walkSoundPitchMax = from.walkSoundPitchMax;
        to.drownUpdateEffect = from.drownUpdateEffect;
        to.status = from.status;
        to.statusDuration = from.statusDuration;
        to.liquidDrop = from.liquidDrop;
        to.liquidMultiplier = from.liquidMultiplier;
        to.isLiquid = from.isLiquid;
        to.overlayAlpha = from.overlayAlpha;
        to.supportsOverlay = from.supportsOverlay;
        to.shallow = from.shallow;
        to.canShadow = from.canShadow;
        to.needsSurface = from.needsSurface;
        to.allowCorePlacement = from.allowCorePlacement;
        to.cacheLayer = from.cacheLayer;
        to.itemDrop = from.itemDrop;
        to.playerUnmineable = from.playerUnmineable;
        to.albedo = from.albedo;
        to.attributes.add(from.attributes);
        to.emitLight = from.emitLight;
        to.lightRadius = from.lightRadius;
        to.lightColor = from.lightColor.cpy();
        return to;
    }

    /**
     * A heat floor (like hot rock / magma rock) set in the planet's rock the way vanilla's sit in basalt: it blends as that
     * floor at its edges, and glows in the planet's colour at vanilla's light strength.
     */
    public static <T extends Floor> T heat(T f, Floor rock, String glow){
        f.blendGroup = rock;
        f.lightColor = Color.valueOf(glow).a(f.lightColor.a);
        return f;
    }

    /** A shallow blend of a liquid over a floor (the game draws its sprites), playing like a vanilla shallow water. */
    public static Floor shallow(String name, Floor liquid, Floor floor, Block vanilla){
        ShallowLiquid s = like(new ShallowLiquid(name){
            @Override
            public void createIcons(MultiPacker packer){
                super.createIcons(packer);
                //the map colour would come from an icon the game only now generates; blend the two parts the same way
                mapColor.set(floorBase.mapColor).lerp(liquidBase.mapColor, liquidOpacity);
            }
        }, vanilla);
        s.set(liquid, floor);
        return s;
    }

    /** A cliff wall (2 variants and a large 2x2 sprite) with the attributes and drops of a vanilla one. */
    public static Block wall(String name, Block vanilla){
        StaticWall w = new StaticWall(name);
        w.variants = 2;
        w.attributes.add(vanilla.attributes);
        w.itemDrop = vanilla.itemDrop;
        w.playerUnmineable = vanilla.playerUnmineable;
        return w;
    }
}
