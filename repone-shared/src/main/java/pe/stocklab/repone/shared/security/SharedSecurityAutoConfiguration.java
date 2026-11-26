package pe.stocklab.repone.shared.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import pe.stocklab.repone.shared.error.CorrelationIdFilter;
import pe.stocklab.repone.shared.error.ErrorResponseWriter;
import pe.stocklab.repone.shared.error.GlobalExceptionHandler;

/**
 * Registers the filter chain (correlation id, JWT, store and supplier membership) and the global
 * error handler in every servlet microservice that adds repone-shared as a dependency.
 */
@AutoConfiguration(after = JacksonAutoConfiguration.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableConfigurationProperties(SecurityProperties.class)
public class SharedSecurityAutoConfiguration {

  @Bean
  @ConditionalOnMissingBean
  public JwtTokenService jwtTokenService(SecurityProperties properties) {
    return new JwtTokenService(properties.jwt());
  }

  @Bean
  @ConditionalOnMissingBean
  public ErrorResponseWriter errorResponseWriter(ObjectMapper objectMapper) {
    return new ErrorResponseWriter(objectMapper);
  }

  @Bean
  public GlobalExceptionHandler globalExceptionHandler() {
    return new GlobalExceptionHandler();
  }

  @Bean
  public FilterRegistrationBean<CorrelationIdFilter> correlationIdFilter() {
    FilterRegistrationBean<CorrelationIdFilter> registration =
        new FilterRegistrationBean<>(new CorrelationIdFilter());
    registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
    return registration;
  }

  @Bean
  public FilterRegistrationBean<JwtAuthenticationFilter> jwtAuthenticationFilter(
      JwtTokenService tokenService, ErrorResponseWriter errorWriter, SecurityProperties properties) {
    FilterRegistrationBean<JwtAuthenticationFilter> registration =
        new FilterRegistrationBean<>(
            new JwtAuthenticationFilter(tokenService, errorWriter, properties.publicPaths()));
    registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
    return registration;
  }

  @Bean
  public FilterRegistrationBean<StoreMembershipFilter> storeMembershipFilter(
      ErrorResponseWriter errorWriter) {
    FilterRegistrationBean<StoreMembershipFilter> registration =
        new FilterRegistrationBean<>(new StoreMembershipFilter(errorWriter));
    registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 20);
    return registration;
  }

  @Bean
  public FilterRegistrationBean<SupplierMembershipFilter> supplierMembershipFilter(
      ErrorResponseWriter errorWriter) {
    FilterRegistrationBean<SupplierMembershipFilter> registration =
        new FilterRegistrationBean<>(new SupplierMembershipFilter(errorWriter));
    registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 30);
    return registration;
  }
}
