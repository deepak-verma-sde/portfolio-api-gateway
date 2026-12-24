package web.minda.project.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.web.servlet.function.RequestPredicates.path;

import java.util.List;

@Configuration
public class GatewayConfig {

    @Value("${gateway.portfolio.url}")
    private String portfolioServiceUrl;
    
    @Value("${gateway.test.url}")
    private String testServiceUrl;
    
    @Value("${ecommerce.service.url}")
    private String ecommerceServiceUrl;


    // ================= CORS =================

    @Bean
    public CorsFilter corsFilter() {

        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(List.of(
        	    "http://nextgeniot.co.in",
        	    "http://www.nextgeniot.co.in",
        	    "http://localhost:8081",
        	    "http://localhost:8090"
        	));

        config.setAllowedMethods(List.of(
                "GET",
                "POST",
                "PUT",
                "DELETE",
                "OPTIONS"
        ));

        config.setAllowedHeaders(List.of("*"));

        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return new CorsFilter(source);
    }


    // ================= portfolio SERVICE =================

    @Bean
    public RouterFunction<ServerResponse> authServiceRoute() {

        return route("portfolio-service")
                .route(
                        path("/portfolio/**")
                                .or(path("/deepak-portfolio/**")),
                        http()
                )
                .before(uri(portfolioServiceUrl))
                .build();
    }
    
    // ================= ecommerce SERVICE =================

    @Bean
    public RouterFunction<ServerResponse> ecommerceServiceRoute() {

        return route("ecommerce-service")
                .route(
                        path("/**"),
                        http()
                )
                .before(uri(ecommerceServiceUrl))
                .filter((request, next) -> {
                    var forwardedRequest = org.springframework.web.servlet.function.ServerRequest.from(request)
                            .header("X-Forwarded-Host", request.headers().firstHeader("Host"))
                            .header("X-Forwarded-Proto", request.uri().getScheme())
                            .build();

                    return next.handle(forwardedRequest);
                })
                .build();
    }
    
    // ================= portfolio SERVICE =================

    @Bean
    public RouterFunction<ServerResponse> ServiceRoute() {

        return route("test-service")
                .route(
                        path("/test/**"),
                        http()
                )
                .before(uri(testServiceUrl))
                .build();
    }


}