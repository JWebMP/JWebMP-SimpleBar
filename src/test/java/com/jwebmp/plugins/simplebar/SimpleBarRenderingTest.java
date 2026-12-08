package com.jwebmp.plugins.simplebar;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgScript;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgStyleSheet;
import com.jwebmp.core.base.angular.client.annotations.references.NgImportModule;
import com.jwebmp.core.base.angular.client.annotations.references.NgImportReference;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.base.angular.client.services.ComponentConfiguration;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.core.base.angular.implementations.configurations.ConfigureImportReferences;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.core.services.IPageConfigurator;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class SimpleBarRenderingTest
{
	@NgComponent("simple-bar-host")
	static class Host
			extends DivSimple<Host>
			implements INgComponent<Host>
	{
	}

	static class CustomBar
			extends SimpleBar<CustomBar>
	{
	}

	static class CustomOptions
			extends SimpleBarOptions<CustomOptions>
	{
	}

	private static SimpleBar<?> constrainedBar()
	{
		SimpleBar<?> bar = new SimpleBar<>();
		bar.setID("scroller");
		bar.getCss()
		   .getDimensions()
		   .setMaxHeight(200);
		bar.setOptions(new SimpleBarOptions<>().setAutoHide(false)
		                                       .setForceVisible(SimpleBarAxis.Y)
		                                       .setScrollbarMinSize(40)
		                                       .setAriaLabel("Order list"));
		bar.add(new DivSimple<>().setText("row 1"));
		return bar;
	}

	@Test
	void fluentSettersReturnTheGenericSelfTypeWithoutCasts()
	{
		CustomOptions options = new CustomOptions().setAutoHide(true)
		                                           .setForceVisible(true)
		                                           .setForceVisible(SimpleBarAxis.X)
		                                           .setClickOnTrack(false)
		                                           .setScrollbarMinSize(10)
		                                           .setScrollbarMaxSize(80)
		                                           .setAriaLabel("area")
		                                           .setTabIndex(-1)
		                                           .validate();
		assertSame(options, options.setAutoHide(null));

		CustomBar bar = new CustomBar();
		CustomBar chained = bar.setOptions(options)
		                       .setID("custom");
		assertSame(bar, chained);
	}

	@Test
	void rendersTheNgxSimplebarElementWithAPropertyBoundOptionsLiteral()
	{
		String markup = constrainedBar().toString(true);

		assertTrue(markup.startsWith("<ngx-simplebar"), markup);
		assertTrue(markup.contains("</ngx-simplebar>"), markup);
		assertTrue(markup.contains("id=\"scroller\""), markup);
		assertTrue(markup.contains(
				"[options]=\"{autoHide:false,forceVisible:'y',scrollbarMinSize:40,ariaLabel:'Order list'}\""), markup);
		assertTrue(markup.contains("row 1"), markup);
		// a plain options="..." attribute would hand the library a string instead of an object
		assertFalse(markup.matches("(?s).*\\soptions=\".*"), markup);
		assertEquals(markup, constrainedBar().toString(true), "rendering must be repeatable");
	}

	@Test
	void unconfiguredBarRendersNoOptionsBinding()
	{
		assertFalse(new SimpleBar<>().toString(true)
		                             .contains("options"));
		assertFalse(new SimpleBar<>().setOptions(new SimpleBarOptions<>())
		                             .toString(true)
		                             .contains("options"), "empty options leave the library defaults alone");
		assertNull(new SimpleBar<>().getOptions());
	}

	@Test
	void everySettableOptionIsRenderedUnderTheLibraryName()
	{
		String literal = new SimpleBarOptions<>().setAutoHide(true)
		                                         .setForceVisible(false)
		                                         .setClickOnTrack(false)
		                                         .setScrollbarMinSize(0)
		                                         .setScrollbarMaxSize(0)
		                                         .setAriaLabel("it's a \\ label")
		                                         .setTabIndex(-1)
		                                         .toTemplateLiteral();
		assertEquals("{autoHide:true,forceVisible:false,clickOnTrack:false,scrollbarMinSize:0,scrollbarMaxSize:0,"
		             + "ariaLabel:'it\\'s a \\\\ label',tabIndex:-1}", literal);
		assertEquals("{}", new SimpleBarOptions<>().toTemplateLiteral());
		assertEquals("{forceVisible:'x'}", new SimpleBarOptions<>().setForceVisible(SimpleBarAxis.X)
		                                                          .toTemplateLiteral());
	}

	@Test
	void generatedComponentImportsTheSimplebarModuleIntoItsImportsArray() throws Exception
	{
		Host host = new Host();
		host.add(constrainedBar());

		new ConfigureImportReferences().onComponentConfigured(null, host);
		ComponentConfiguration<?> config = (ComponentConfiguration<?>) host.getProperties()
		                                                                    .get("AngularConfiguration");

		assertTrue(config.getImportReferences()
		                 .stream()
		                 .anyMatch(r -> "SimplebarAngularModule".equals(r.value()) && "simplebar-angular".equals(r.reference())),
		           config.renderImportStatements()
		                 .toString());
		assertTrue(config.getImportModules()
		                 .stream()
		                 .anyMatch(m -> "SimplebarAngularModule".equals(m.value())), config.renderImportModules()
		                                                                                   .toString());

		String ts = host.renderClassTs()
		                .toString();
		assertTrue(ts.contains("import {SimplebarAngularModule} from 'simplebar-angular';"), ts);
		assertTrue(ts.contains("SimplebarAngularModule,"), ts);
		assertTrue(ts.contains("selector:'simple-bar-host'"), ts);
		assertTrue(ts.contains("standalone:true"), ts);
		String html = host.toString(0);
		assertTrue(html.contains("<ngx-simplebar"), html);
		assertTrue(html.contains("[options]=\"{autoHide:false"), html);
	}

	@Test
	void declaresTheNpmDependencyAtTheCurrentStableLineAndShipsNoStylesheetOrScript()
	{
		TsDependency dependency = SimpleBarPageConfigurator.class.getAnnotation(TsDependency.class);
		assertNotNull(dependency);
		assertEquals("simplebar-angular", dependency.value());
		assertEquals("^3.3.2", dependency.version());
		// the component carries its own stylesheet and runs the library, so nothing else may be registered
		assertEquals(0, SimpleBarPageConfigurator.class.getAnnotationsByType(NgScript.class).length);
		assertEquals(0, SimpleBarPageConfigurator.class.getAnnotationsByType(NgStyleSheet.class).length);
	}

	@Test
	void isDiscoverableAsAPageConfiguratorAndAnInclusionModuleInTheNamedModule() throws Exception
	{
		var descriptor = SimpleBarPageConfigurator.class.getModule()
		                                               .getDescriptor();
		assertNotNull(descriptor, "the plugin must be tested as a named JPMS module");
		assertEquals("com.jwebmp.plugins.simplebar", descriptor.name());
		assertTrue(descriptor.provides()
		                     .stream()
		                     .anyMatch(p -> p.service()
		                                     .equals(IPageConfigurator.class.getName()) && p.providers()
		                                                                                  .contains(SimpleBarPageConfigurator.class.getName())));
		assertTrue(descriptor.provides()
		                     .stream()
		                     .anyMatch(p -> p.providers()
		                                     .contains(SimpleBarInclusionModule.class.getName())));
		assertEquals(java.util.Set.of("com.jwebmp.plugins.simplebar"), new SimpleBarInclusionModule().includeModules());

		assertTrue(Arrays.stream(SimpleBar.class.getAnnotationsByType(NgImportReference.class))
		                 .anyMatch(r -> "SimplebarAngularModule".equals(r.value())));
		assertTrue(Arrays.stream(SimpleBar.class.getAnnotationsByType(NgImportModule.class))
		                 .anyMatch(m -> "SimplebarAngularModule".equals(m.value())));

		try (var in = SimpleBarPageConfigurator.class.getResourceAsStream(
				"/META-INF/services/" + IPageConfigurator.class.getName()))
		{
			assertNotNull(in);
			assertEquals(SimpleBarPageConfigurator.class.getName(), new String(in.readAllBytes()).trim());
		}
	}

	@Test
	void canBeSwitchedOff()
	{
		try
		{
			SimpleBarPageConfigurator.setEnabled(false);
			assertFalse(new SimpleBarPageConfigurator().enabled());
		}
		finally
		{
			SimpleBarPageConfigurator.setEnabled(true);
		}
		assertTrue(SimpleBarPageConfigurator.isEnabled());
		Page<?> page = new Page<>();
		assertSame(page, new SimpleBarPageConfigurator().configure(page));
	}

	@Test
	void rejectsInvalidOptionsWithAnIllegalArgumentException()
	{
		assertThrows(IllegalArgumentException.class, () -> new SimpleBarOptions<>().setScrollbarMinSize(-1));
		assertThrows(IllegalArgumentException.class, () -> new SimpleBarOptions<>().setScrollbarMaxSize(-5));
		assertThrows(IllegalArgumentException.class, () -> new SimpleBarOptions<>().setTabIndex(-2));
		assertThrows(IllegalArgumentException.class, () -> new SimpleBarOptions<>().setAriaLabel(""));
		assertThrows(IllegalArgumentException.class, () -> new SimpleBarOptions<>().setAriaLabel("   "));
		assertThrows(IllegalArgumentException.class, () -> new SimpleBarOptions<>().setAriaLabel("a\"b"));
		assertThrows(IllegalArgumentException.class, () -> new SimpleBarOptions<>().setAriaLabel("<b>"));
		assertThrows(IllegalArgumentException.class, () -> new SimpleBarOptions<>().setAriaLabel("line\nbreak"));
	}

	@Test
	void maximumScrollbarSizeBelowTheMinimumIsRefusedButZeroMeansUnlimited()
	{
		SimpleBarOptions<?> inverted = new SimpleBarOptions<>().setScrollbarMinSize(50)
		                                                      .setScrollbarMaxSize(20);
		assertThrows(IllegalArgumentException.class, inverted::validate);
		assertThrows(IllegalArgumentException.class, () -> new SimpleBar<>().setOptions(inverted));

		// options that become inconsistent after they were accepted are refused at render
		SimpleBarOptions<?> later = new SimpleBarOptions<>().setScrollbarMinSize(10)
		                                                  .setScrollbarMaxSize(20);
		SimpleBar<?> bar = new SimpleBar<>().setOptions(later);
		later.setScrollbarMinSize(50);
		IllegalArgumentException failure = assertThrows(IllegalArgumentException.class, () -> bar.toString(true));
		assertTrue(failure.getMessage()
		                  .contains("scrollbarMaxSize (20)") && failure.getMessage()
		                                                               .contains("scrollbarMinSize (50)"),
		           failure.getMessage());

		// the boundaries are accepted: equal sizes, and 0 which the library treats as no maximum
		assertDoesNotThrow(() -> new SimpleBarOptions<>().setScrollbarMinSize(50)
		                                                 .setScrollbarMaxSize(50)
		                                                 .validate());
		String unlimited = new SimpleBar<>().setOptions(new SimpleBarOptions<>().setScrollbarMinSize(50)
		                                                                       .setScrollbarMaxSize(0))
		                                    .toString(true);
		assertTrue(unlimited.contains("scrollbarMaxSize:0"), unlimited);
	}

	@Test
	void nullSettersClearAnOptionAndAxisNullClearsForceVisible()
	{
		SimpleBarOptions<?> options = new SimpleBarOptions<>().setForceVisible(SimpleBarAxis.Y)
		                                                    .setAutoHide(true);
		options.setForceVisible((SimpleBarAxis) null)
		       .setAutoHide(null);
		assertTrue(options.isEmpty());
		assertNull(options.getForceVisible());
		assertEquals("{}", options.toTemplateLiteral());
	}
}
