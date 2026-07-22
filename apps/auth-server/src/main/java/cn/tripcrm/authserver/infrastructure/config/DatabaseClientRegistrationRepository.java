package cn.tripcrm.authserver.infrastructure.config;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import jakarta.annotation.PostConstruct;

import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.stereotype.Component;

import cn.tripcrm.authserver.infrastructure.assembler.ThirdPartyClientRegistrationAssembler;
import cn.tripcrm.authserver.infrastructure.persistence.entity.ThirdPartyLoginPO;
import cn.tripcrm.authserver.infrastructure.persistence.jpa.ThirdPartyLoginJpaRepository;

/** Startup-loaded repository of enabled database-backed external login providers. */
@Component
public class DatabaseClientRegistrationRepository
    implements ClientRegistrationRepository, Iterable<ClientRegistration> {

  private final ThirdPartyLoginJpaRepository repository;
  private final ThirdPartyClientRegistrationAssembler assembler;
  private Map<String, ClientRegistration> registrations = Map.of();

  /**
   * Creates a database-backed provider repository.
   *
   * @param repository provider persistence repository
   * @param assembler provider-to-client-registration assembler
   */
  public DatabaseClientRegistrationRepository(
      ThirdPartyLoginJpaRepository repository, ThirdPartyClientRegistrationAssembler assembler) {
    this.repository = repository;
    this.assembler = assembler;
  }

  @PostConstruct
  void loadRegistrations() {
    List<ThirdPartyLoginPO> providers = repository.findAllByOrderByRegistrationIdAsc();
    Map<String, ClientRegistration> loadedRegistrations = new HashMap<>();
    Set<String> clientIds = new HashSet<>();
    for (ThirdPartyLoginPO provider : providers) {
      ClientRegistration registration = assembler.toClientRegistration(provider);
      if (!clientIds.add(registration.getClientId())) {
        throw new IllegalStateException(
            "Duplicate third-party login client ID: " + registration.getClientId());
      }
      if (loadedRegistrations.put(registration.getRegistrationId(), registration) != null) {
        throw new IllegalStateException(
            "Duplicate third-party login registration ID: " + registration.getRegistrationId());
      }
    }
    registrations = Map.copyOf(loadedRegistrations);
  }

  /**
   * Finds a provider registration by its login registration identifier.
   *
   * @param registrationId login registration identifier
   * @return matching registration, or {@code null} when absent
   */
  @Override
  public ClientRegistration findByRegistrationId(String registrationId) {
    return registrations.get(registrationId);
  }

  /**
   * Iterates over all enabled provider registrations loaded at startup.
   *
   * @return registration iterator
   */
  @Override
  public Iterator<ClientRegistration> iterator() {
    return registrations.values().iterator();
  }
}
