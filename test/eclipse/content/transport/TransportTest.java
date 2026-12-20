package eclipse.content.transport;

import eclipse.content.transport.conveyors.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.gen.*;
import mindustry.world.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

import java.util.stream.*;

import static eclipse.test.TestGame.*;
import static org.junit.jupiter.api.Assertions.*;

/** Each conveyor tier really moves the items per second it is built for. */
class TransportTest{

    static Stream<Arguments> conveyors(){
        TestGame.boot();
        return Stream.of(
            Arguments.of(Conveyors.aluminiumConveyor, 20f),
            Arguments.of(Conveyors.chromiumConveyor, 30f),
            Arguments.of(Conveyors.superalloyConveyor, 40f),
            Arguments.of(Conveyors.carbideConveyor, 50f),
            Arguments.of(Conveyors.surgeConveyor, 60f)
        );
    }

    @ParameterizedTest(name = "{0}: {1} items/s")
    @MethodSource("conveyors")
    void aConveyorMovesItsRatedItemsPerSecond(Block conveyor, float perSecond){
        //a source, 12 belts, a vault (room for 1000 of one item): counted between 8 and 14 seconds
        world(30, 20);
        itemSource(2, 10, Items.copper);
        for(int i = 1; i <= 12; i++) place(conveyor, 2 + i, 10, 0);
        Building vault = place(Blocks.vault, 16, 10);
        step(60 * 8);
        int before = vault.items.get(Items.copper);
        step(60 * 6);
        assertEquals(perSecond, (vault.items.get(Items.copper) - before) / 6f, perSecond * 0.08f, "items per second");
    }
}
