import com.guicedee.client.services.config.IGuiceScanModuleInclusions;
import com.jwebmp.core.services.IPageConfigurator;
import com.jwebmp.plugins.simplebar.SimpleBarInclusionModule;
import com.jwebmp.plugins.simplebar.SimpleBarPageConfigurator;

module com.jwebmp.plugins.simplebar {
    exports com.jwebmp.plugins.simplebar;

    requires transitive com.jwebmp.core;
    requires transitive com.jwebmp.core.base.angular.client;
    requires transitive com.jwebmp.client;
    requires com.guicedee.client;
    requires static com.jwebmp.core.angular;
    requires jakarta.validation;

    provides IPageConfigurator with SimpleBarPageConfigurator;
    provides IGuiceScanModuleInclusions with SimpleBarInclusionModule;

    opens com.jwebmp.plugins.simplebar to
            com.google.guice,
            com.jwebmp.core,
            com.jwebmp.core.angular,
            tools.jackson.databind;
}
