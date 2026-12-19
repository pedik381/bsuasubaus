package betelgeise.hack.module.modules;

import betelgeise.hack.module.Category;
import betelgeise.hack.module.Module;
import betelgeise.hack.settings.ParentAttribute;
import betelgeise.hack.settings.impl.BooleanSetting;
import betelgeise.hack.settings.impl.NumberSetting;

public class PostProcessing extends Module {
    BooleanSetting Blur = new BooleanSetting("Blur", true);
    BooleanSetting Glow = new BooleanSetting("Glow", true);
    NumberSetting gr = new NumberSetting("Glow Radius", 15.0, 50.0, 0.1, 0.5);
    NumberSetting br = new NumberSetting("Blur Radius", 20.0, 30.0, 0.1, 0.5);

	public PostProcessing() {
		super("Post processing", Category.VISUAL);
        gr.addParent(Glow, ParentAttribute.BOOLEAN_CONDITION);
        br.addParent(Blur, ParentAttribute.BOOLEAN_CONDITION);
		addSettings(Blur, Glow, gr, br);
	}
}
