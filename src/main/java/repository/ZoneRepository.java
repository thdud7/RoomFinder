package repository;

import model.Zone;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ZoneRepository extends JsonFileRepository<Zone> {

    public ZoneRepository() {
        super("zones.json");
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

    @Override
    protected Zone fromJson(Map<String, Object> json) {
        Zone zone = new Zone();
        zone.setId(asInt(json.get("id")));
        zone.setName((String) json.getOrDefault("name", ""));
        zone.setDescription((String) json.getOrDefault("description", ""));
        zone.setAverageRating(asDouble(json.get("averageRating")));
        zone.setReviewCount(asInt(json.get("reviewCount")));
        return zone;
    }

    @Override
    protected Map<String, Object> toJson(Zone zone) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", zone.getId());
        map.put("name", zone.getName());
        map.put("description", zone.getDescription());
        map.put("averageRating", zone.getAverageRating());
        map.put("reviewCount", zone.getReviewCount());
        return map;
    }

    private int asInt(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value instanceof String str && !str.isBlank()) {
            return Integer.parseInt(str.trim());
        }
        return 0;
    }

    private double asDouble(Object value) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        if (value instanceof String str && !str.isBlank()) {
            return Double.parseDouble(str.trim());
        }
        return 0.0;
    }
}
