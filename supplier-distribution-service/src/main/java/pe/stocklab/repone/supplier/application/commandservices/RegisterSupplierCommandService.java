package pe.stocklab.repone.supplier.application.commandservices;

import java.time.Instant;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.stocklab.repone.shared.error.ConflictException;
import pe.stocklab.repone.shared.error.ResourceNotFoundException;
import pe.stocklab.repone.shared.events.EventEnvelope;
import pe.stocklab.repone.shared.messaging.OutboxWriter;
import pe.stocklab.repone.supplier.domain.model.aggregates.Supplier;
import pe.stocklab.repone.supplier.domain.model.entities.SupplierStoreLink;
import pe.stocklab.repone.supplier.domain.model.events.SupplierLinked;
import pe.stocklab.repone.supplier.domain.model.views.LinkedSupplierView;
import pe.stocklab.repone.supplier.domain.repositories.SupplierRepository;
import pe.stocklab.repone.supplier.domain.repositories.SupplierStoreLinkRepository;

/**
 * US12: the store registers a supplier of its own or links a distributor of the platform. Either
 * way the link authorizes the supplier, and SupplierLinked is stored in the outbox.
 */
@Service
public class RegisterSupplierCommandService {

  private final SupplierRepository supplierRepository;
  private final SupplierStoreLinkRepository linkRepository;
  private final OutboxWriter outbox;

  public RegisterSupplierCommandService(
      SupplierRepository supplierRepository,
      SupplierStoreLinkRepository linkRepository,
      OutboxWriter outbox) {
    this.supplierRepository = supplierRepository;
    this.linkRepository = linkRepository;
    this.outbox = outbox;
  }

  @Transactional
  public LinkedSupplierView handle(RegisterSupplierCommand command) {
    UUID storeId = command.storeId();
    Supplier supplier =
        command.platformSupplierId() == null
            ? createSupplierOfStore(command)
            : findDistributorToLink(storeId, command.platformSupplierId());
    SupplierStoreLink link;
    try {
      link =
          linkRepository.save(
              SupplierStoreLink.authorizedBy(storeId, supplier.getId(), Instant.now()));
    } catch (DataIntegrityViolationException e) {
      throw alreadyLinked(supplier.getName());
    }
    outbox.append(
        supplier.getId(),
        EventEnvelope.of(SupplierLinked.TYPE, storeId, SupplierLinked.of(supplier, link)));
    return new LinkedSupplierView(
        supplier.getId(),
        supplier.getName(),
        supplier.getContact(),
        supplier.getPhone(),
        supplier.isRegistered(),
        link.isAuthorized());
  }

  private Supplier createSupplierOfStore(RegisterSupplierCommand command) {
    Supplier supplier =
        Supplier.ofStore(command.storeId(), command.name(), command.contact(), command.phone());
    if (supplierRepository.existsLinkedWithName(command.storeId(), supplier.getName())) {
      throw alreadyLinked(supplier.getName());
    }
    return supplierRepository.save(supplier);
  }

  private Supplier findDistributorToLink(UUID storeId, UUID supplierId) {
    Supplier supplier =
        supplierRepository
            .findById(supplierId)
            .filter(Supplier::isRegistered)
            .orElseThrow(
                () ->
                    new ResourceNotFoundException(
                        "SUPPLIER_NOT_FOUND", "No encontramos esa distribuidora en Repone"));
    if (linkRepository.find(supplierId, storeId).isPresent()) {
      throw alreadyLinked(supplier.getName());
    }
    return supplier;
  }

  private static ConflictException alreadyLinked(String name) {
    return new ConflictException(
        "SUPPLIER_ALREADY_LINKED", name + " ya está registrado como proveedor de su local");
  }
}
