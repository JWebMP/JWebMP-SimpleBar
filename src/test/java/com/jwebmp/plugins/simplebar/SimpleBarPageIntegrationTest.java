package com.jwebmp.plugins.simplebar;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.testing.BaseIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Serves a page rendered through the real {@link Page} entry point over HTTP using the shared testlib fixture and
 * asserts on the fetched response body.
 */
class SimpleBarPageIntegrationTest
		extends BaseIntegrationTest
{
	private static Page<?> pageWith(SimpleBar<?> bar)
	{
		Page<?> page = new Page<>();
		page.getOptions()
		    .setDynamicRender(false);
		page.getBody()
		    .add(new DivSimple<>().add(bar));
		return page;
	}

	private static SimpleBar<?> constrainedBar()
	{
		SimpleBar<?> bar = new SimpleBar<>();
		bar.setID("served");
		bar.getCss()
		   .getDimensions()
		   .setMaxHeight(200);
		bar.setOptions(new SimpleBarOptions<>().setAutoHide(false)
		                                       .setForceVisible(SimpleBarAxis.Y)
		                                       .setAriaLabel("Served list"));
		for (int i = 1; i <= 30; i++)
		{
			bar.add(new DivSimple<>().setText("row " + i));
		}
		return bar;
	}

	@Override
	protected String htmlSupplier()
	{
		return pageWith(constrainedBar()).toString(true);
	}

	@Test
	@DisplayName("Served page contains the ngx-simplebar element with a bound options object")
	void servedPageCarriesTheScrollArea() throws Exception
	{
		runHttpServerSmoke("<ngx-simplebar");
	}

	@Override
	protected void validateComponentConsistency(String html)
	{
		super.validateComponentConsistency(html);
		assertTrue(html.contains("[options]=\"{autoHide:false,forceVisible:'y',ariaLabel:'Served list'}\""), html);
		assertTrue(html.contains("id=\"served\""), html);
		// the height constraint that makes the area scroll reaches the page as css for the element
		assertTrue(html.replace(" ", "")
		               .contains("max-height:200px"), html);
		assertTrue(html.contains("row 1<") && html.contains("row 30<"), html);
		assertTrue(html.contains("</ngx-simplebar>"), html);
	}

	@Test
	void inconsistentOptionsAreRefusedWhenSetAndTheAreaIsNotServedIfTheyBecomeInconsistentLater()
	{
		SimpleBar<?> refused = constrainedBar();
		assertThrows(IllegalArgumentException.class, () -> refused.setOptions(new SimpleBarOptions<>().setScrollbarMinSize(80)
		                                                                                              .setScrollbarMaxSize(30)));

		// options changed after they were accepted: the page renderer logs the failure and drops the component,
		// so the served page never carries an options object the library would misread
		SimpleBar<?> bar = constrainedBar();
		SimpleBarOptions<?> options = new SimpleBarOptions<>().setScrollbarMinSize(10)
		                                                    .setScrollbarMaxSize(30);
		bar.setOptions(options);
		options.setScrollbarMinSize(80);
		String html = pageWith(bar).toString(true);
		assertFalse(html.contains("ngx-simplebar"), html);
		assertFalse(html.contains("scrollbarMinSize"), html);
		assertThrows(IllegalArgumentException.class, () -> bar.toString(true));
	}

	@Test
	void anUnconstrainedAreaRendersNoHeightConstraintSoItNeverOverflows()
	{
		SimpleBar<?> bar = new SimpleBar<>();
		bar.setID("free");
		bar.add(new DivSimple<>().setText("short"));
		String html = pageWith(bar).toString(true);
		assertTrue(html.contains("<ngx-simplebar"), html);
		assertFalse(html.replace(" ", "")
		                .contains("max-height"), html);
		assertFalse(html.contains("height:"), html);
	}
}
