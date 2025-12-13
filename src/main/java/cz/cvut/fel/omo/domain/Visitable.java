package cz.cvut.fel.omo.domain;

import cz.cvut.fel.omo.reports.HouseVisitor;

public interface Visitable {
    void accept(HouseVisitor visitor);
}
