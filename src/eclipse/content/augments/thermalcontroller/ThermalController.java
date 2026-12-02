package eclipse.content.augments.thermalcontroller;

import eclipse.content.augments.*;
import eclipse.content.machines.advancedmoduleassembler.*;
import eclipse.content.machines.basicmoduleassembler.*;
import eclipse.defs.*;
import mindustry.content.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.molybdenum.Molybdenum.*;
import static mindustry.type.ItemStack.*;

public class ThermalController extends ModuleFamily{
    public static AugmentModule thermalController1, thermalController2, thermalController3;

    public ThermalController(){
        text("thermal-controller-1", "Thermal Controller I",
            "Supplies 15% of a heat-driven machine's heat requirement.");
        text("thermal-controller-2", "Thermal Controller II",
            "Supplies 30% of a heat-driven machine's heat requirement.");
        text("thermal-controller-3", "Thermal Controller III",
            "Supplies 45% of a heat-driven machine's heat requirement.");
        wiki = """
            Supplies part of a heat-driven machine's heat requirement, so you need smaller heaters.
            """;
    }

    @Override
    public void create(){
        thermalController1 = chemical("thermal-controller", 1, 0.5f, 360f, with(Items.copper, 20, Items.graphite, 15, Items.silicon, 10), m -> {
            m.thermalSupply = 0.15f;
            m.fit = heatConsumers;
        });
        thermalController2 = chemical("thermal-controller", 2, 1f, 600f, with(microchip, 5, molybdenum, 10, aluminium, 10), m -> {
            m.thermalSupply = 0.30f;
            m.fit = heatConsumers;
        });
        thermalController3 = chemical("thermal-controller", 3, 1.5f, 900f, with(microchip, 10, molybdenum, 15, tungstenCarbide, 5), m -> {
            m.thermalSupply = 0.45f;
            m.fit = heatConsumers;
        });
    }

    @Override
    public void research(Research r){
        r.after(BasicModuleAssembler.basicModuleAssembler, thermalController1);
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, thermalController2);
        r.after(thermalController2, thermalController3);
    }
}
