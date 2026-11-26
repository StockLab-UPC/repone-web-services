package pe.stocklab.repone.shared.domain;

import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Transient;
import java.util.ArrayList;
import java.util.List;

/**
 * Layer supertype of the aggregates. It collects the domain events raised by a command so the
 * application layer can store them in the outbox inside the same transaction.
 */
@MappedSuperclass
public abstract class AggregateRoot extends AuditableEntity {

  @Transient private final List<Object> domainEvents = new ArrayList<>();

  protected void registerEvent(Object event) {
    domainEvents.add(event);
  }

  public List<Object> pullDomainEvents() {
    List<Object> events = List.copyOf(domainEvents);
    domainEvents.clear();
    return events;
  }
}
