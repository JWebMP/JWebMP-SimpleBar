package com.jwebmp.plugins.simplebar;

import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.plugins.PluginInformation;
import com.jwebmp.core.plugins.PluginStatus;
import com.jwebmp.core.services.IPage;
import com.jwebmp.core.services.IPageConfigurator;
import jakarta.validation.constraints.NotNull;

/**
 * Registers the {@code simplebar-angular} npm dependency with the generated Angular application.
 * <p>
 * {@code simplebar-angular} 3.3.2 depends on {@code simplebar-core} ^1.3.2 (SimpleBar 6.3) and peers on
 * {@code @angular/core} and {@code @angular/common} {@code >=12}. It ships its stylesheet inside the component, so no
 * {@code @NgStyleSheet} or {@code @NgScript} is declared. The component import is contributed by {@link SimpleBar}, so
 * only components that render an {@code <ngx-simplebar>} import it.
 */
@PluginInformation(pluginName = "Simple Bar",
		pluginDescription = "SimpleBar replaces the browser's default scrollbar with a custom CSS-styled one without losing performance, keeping native scrolling.",
		pluginUniqueName = "simplebar",
		pluginVersion = "3.3.2",
		pluginCategories = "simplebar,scrollbar,ui,web ui, framework",
		pluginSubtitle = "Scrollbars, simpler.",
		pluginSourceUrl = "https://github.com/Grsmto/simplebar",
		pluginWikiUrl = "https://github.com/JWebMP/JWebMP-SimpleBar/wiki",
		pluginGitUrl = "https://github.com/JWebMP/JWebMP-SimpleBar",
		pluginIconUrl = "",
		pluginIconImageUrl = "",
		pluginOriginalHomepage = "https://grsmto.github.io/simplebar/",
		pluginDownloadUrl = "https://www.npmjs.com/package/simplebar-angular",
		pluginGroupId = "com.jwebmp.plugins",
		pluginArtifactId = "simple-bar",
		pluginModuleName = "com.jwebmp.plugins.simplebar",
		pluginLastUpdatedDate = "2026/12/09",
		pluginStatus = PluginStatus.Released)
@TsDependency(value = "simplebar-angular", version = "^3.3.2")
public class SimpleBarPageConfigurator
		implements IPageConfigurator<SimpleBarPageConfigurator>
{
	/**
	 * If this configurator is enabled
	 */
	private static boolean enabled = true;

	/**
	 * Constructs a new SimpleBarPageConfigurator
	 */
	public SimpleBarPageConfigurator()
	{
		//Nothing needed
	}

	/**
	 * @return true when this configurator is enabled
	 */
	public static boolean isEnabled()
	{
		return SimpleBarPageConfigurator.enabled;
	}

	/**
	 * Enables or disables this configurator.
	 *
	 * @param mustEnable the enabled state
	 */
	public static void setEnabled(boolean mustEnable)
	{
		SimpleBarPageConfigurator.enabled = mustEnable;
	}

	@NotNull
	@Override
	public IPage<?> configure(IPage<?> page)
	{
		return page;
	}

	@Override
	public boolean enabled()
	{
		return SimpleBarPageConfigurator.enabled;
	}
}
