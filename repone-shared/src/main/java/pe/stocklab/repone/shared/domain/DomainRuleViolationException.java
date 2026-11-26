package pe.stocklab.repone.shared.domain;

/** Raised by an aggregate when a command would break one of its invariants. */
public class DomainRuleViolationException extends RuntimeException {

  public DomainRuleViolationException(String message) {
    super(message);
  }
}
