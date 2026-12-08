package com.jwebmp.plugins.simplebar;

import com.jwebmp.core.base.angular.client.annotations.references.NgImportModule;
import com.jwebmp.core.base.angular.client.annotations.references.NgImportReference;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.core.plugins.ComponentInformation;

/**
 * Renders an {@code <ngx-simplebar>} element from {@code simplebar-angular} 3.3 (SimpleBar 6): a native scroll area whose
 * scrollbar is replaced by a CSS styled one. Native scrolling is kept; only the scrollbar is drawn by the library.
 * <p>
 * The element needs a bounded size to have anything to scroll: give it a {@code height} or {@code max-height} (for
 * example {@code getCss().getDimensions().setMaxHeight(...)}); an element that sizes itself to its content never
 * overflows and shows no scrollbar. The component sets {@code data-simplebar="init"} on its host, carries the library
 * stylesheet inside the component, and unmounts the library when it is destroyed, so no stylesheet or script
 * registration is needed.
 * <p>
 * {@code simplebar-angular} declares the component in the {@code SimplebarAngularModule} NgModule (it is not a
 * standalone component), so the module is added to the {@code imports} of the generated standalone component. Options
 * are bound with {@code [options]="{...}"}; a plain {@code options="..."} attribute would hand the library a string.
 *
 * @param <J> the fluent return type
 */
@ComponentInformation(name = "Simple Bar",
		description = "SimpleBar replaces the browser scrollbar with a custom CSS styled one and keeps native scrolling.",
		url = "https://github.com/JWebMP/JWebMP-SimpleBar")
@NgImportReference(value = "SimplebarAngularModule", reference = "simplebar-angular")
@NgImportModule("SimplebarAngularModule")
@SuppressWarnings("unchecked")
public class SimpleBar<J extends SimpleBar<J>>
		extends DivSimple<J>
		implements INgComponent<J>
{
	private SimpleBarOptions<?> options;

	/**
	 * Constructs a new scroll area
	 */
	public SimpleBar()
	{
		setTag("ngx-simplebar");
	}

	@Override
	protected void init()
	{
		if (options != null)
		{
			options.validate();
			if (!options.isEmpty())
			{
				addAttribute("[options]", options.toTemplateLiteral());
			}
		}
		super.init();
	}

	/**
	 * @return the options, or null when none were set
	 */
	@Override
	public SimpleBarOptions<?> getOptions()
	{
		return options;
	}

	/**
	 * Sets the options bound to the {@code [options]} input.
	 *
	 * @param options the options, or null for the library defaults
	 * @return this
	 * @throws IllegalArgumentException if the options are inconsistent, see {@link SimpleBarOptions#validate()}. They are
	 *                                  checked again when the component renders, because the options can still change
	 *                                  after they were set; the page renderer drops a component whose initialisation
	 *                                  fails and logs the error, so such a component is absent from the served page.
	 */
	public J setOptions(SimpleBarOptions<?> options)
	{
		if (options != null)
		{
			options.validate();
		}
		this.options = options;
		return (J) this;
	}
}
