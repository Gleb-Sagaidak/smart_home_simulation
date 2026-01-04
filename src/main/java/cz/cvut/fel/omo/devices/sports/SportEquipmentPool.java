package cz.cvut.fel.omo.devices.sports;

import cz.cvut.fel.omo.people.Person;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import java.util.random.RandomGenerator;

public final class SportEquipmentPool {
    private final List<SportEquipment> all = new ArrayList<>();

    public void add(SportEquipment equipment) {
        all.add(equipment);
    }

    public void addAll(List<? extends SportEquipment> equipment) {
        for (SportEquipment e : equipment) add(e);
    }

    public List<SportEquipment> getAll() {
        return List.copyOf(all);
    }

    public List<SportEquipment> getAvailable() {
        return all.stream().filter(e -> !e.inUse()).toList();
    }

    public Optional<SportEquipment> pickRandomAvailable() {
        List<SportEquipment> available = getAvailable();
        if (available.isEmpty()) return Optional.empty();
        return Optional.of(available.get(RandomGenerator.getDefault().nextInt(available.size())));
    }


    public Optional<SportEquipment> tryAcquireRandom(Person person) {
        Optional<SportEquipment> picked = pickRandomAvailable();
        if (picked.isEmpty()) return Optional.empty();

        SportEquipment eq = picked.get();
        return eq.tryUse(person) ? Optional.of(eq) : Optional.empty();
    }
}
