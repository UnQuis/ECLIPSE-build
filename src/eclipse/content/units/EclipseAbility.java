package eclipse.content.units;

import mindustry.entities.abilities.*;

/**
 * An ECLIPSE ability. Its name is looked up under an "eclipse-" prefix: DiveAbility reads ability.eclipse-dive
 * (vanilla's would be ability.dive).
 */
public abstract class EclipseAbility extends Ability{
    @Override
    public String getBundle(){
        return super.getBundle().replace("ability.", "ability.eclipse-");
    }
}
