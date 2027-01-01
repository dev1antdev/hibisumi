package app;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

/** Serves the built frontend. Page addresses get index.html, so a reload opens the same page. */
@Configuration(proxyBeanMethods = false)
class FrontendConfig implements WebMvcConfigurer {

    private static final List<String> NOT_PAGES = List.of("api/", "actuator/");

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // The build puts a hash in these names, so a browser can keep them.
        registry.addResourceHandler("/assets/**")
                .addResourceLocations("classpath:/static/assets/")
                .setCacheControl(CacheControl.maxAge(Duration.ofDays(365)).immutable());
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String path, Resource location) throws IOException {
                        var file = super.getResource(path, location);
                        return file != null || NOT_PAGES.stream().anyMatch(path::startsWith)
                                ? file
                                : super.getResource("index.html", location);
                    }
                });
    }
}
