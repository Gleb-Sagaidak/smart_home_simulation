package cz.cvut.fel.omo.domain;

import cz.cvut.fel.omo.reports.HouseVisitor;

/**
 * Interface for elements that can accept a {@link HouseVisitor}.
 * Part of the Visitor Design Pattern used for generating reports.
 */
public interface Visitable {
    /**
     * Accepts a visitor to process this element.
     *
     * @param visitor the visitor instance performing the operation.
     */
    void accept(HouseVisitor visitor);
}
