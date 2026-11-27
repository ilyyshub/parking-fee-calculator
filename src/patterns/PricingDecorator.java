package patterns;

import domain.PricingPolicy;

import java.util.Objects;

public abstract class PricingDecorator implements PricingPolicy {
    protected final PricingPolicy wrapped;

    protected PricingDecorator(PricingPolicy wrapped) {
        this.wrapped = Objects.requireNonNull(wrapped);
    }
}
