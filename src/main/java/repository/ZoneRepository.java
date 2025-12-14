package repository;

import com.fasterxml.jackson.core.type.TypeReference;
import model.Zone;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class ZoneRepository extends JsonFileRepository<Zone> {

    public ZoneRepository() {
        super("zones.json", new TypeReference<>() {});
    }

    public List<Zone> findAll() {
        List<Zone> zones = readAll();
        zones.sort(Comparator.comparingInt(Zone::getId));
        return zones;
    }

    public Optional<Zone> findById(int zoneId) {
        return readAll().stream()
                .filter(zone -> zone.getId() == zoneId)
                .findFirst();
    }

    public synchronized Zone save(Zone zone) {
        List<Zone> zones = readAll();
        zones.removeIf(existing -> existing.getId() == zone.getId());
        zones.add(zone);
        writeAll(zones);
        return zone;
    }
}
