package eclipse.systems;

import eclipse.test.*;
import mindustry.content.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

import java.util.stream.*;

import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static eclipse.content.transport.polymerliquidblocks.PolymerLiquidBlocks.*;
import static eclipse.test.TestGame.*;
import static org.junit.jupiter.api.Assertions.*;

/** Corrosive liquids eat ordinary liquid blocks; plated and polymer ones resist them. */
class CorrosionTest{

    static Stream<Arguments> cases(){
        TestGame.boot();
        return Stream.of(
            Arguments.of(Blocks.conduit, hydrochloricAcid, true),
            Arguments.of(Blocks.liquidTank, sulfuricAcid, true),
            Arguments.of(Blocks.conduit, Liquids.water, false),
            Arguments.of(Blocks.platedConduit, hydrochloricAcid, false),
            Arguments.of(polymerConduit, hydrochloricAcid, false),
            Arguments.of(pvcConduit, sulfuricAcid, false),
            Arguments.of(polymerLiquidRouter, chlorine, false),
            Arguments.of(polymerBridgeConduit, nitricAcid, false),
            Arguments.of(polymerLiquidTank, acidicWaste, false)
        );
    }

    @ParameterizedTest(name = "{0} with {1}: corrodes {2}")
    @MethodSource("cases")
    void aLiquidBlockCorrodesOnlyWhenItShould(Block block, Liquid liquid, boolean corrodes){
        world(20, 20);
        Building source = liquidSource(5, 10, liquid);
        Building target = place(block, 6 + (block.size - 1) / 2, 10);
        step(60 * 24);
        assertEquals(source.maxHealth, source.health, "the sandbox liquid source corroded");
        assertEquals(corrodes, target.health < target.maxHealth, () -> "health " + target.health + "/" + target.maxHealth);
    }
}
