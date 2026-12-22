package de.tacticalteam.backend.configuration;

import de.tacticalteam.backend.adapter.out.event.slotbot.api.EventsApi;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.service.registry.ImportHttpServices;

import de.tacticalteam.backend.adapter.out.idp.authentik.api.CoreApi;
import de.tacticalteam.backend.adapter.out.idp.authentik.api.SourcesApi;

@Configuration
@ImportHttpServices(group = "authentik", basePackageClasses = {SourcesApi.class, CoreApi.class})
@ImportHttpServices(group = "slotbot", basePackageClasses = {EventsApi.class})
public class HttpServicesConfiguration {
}
