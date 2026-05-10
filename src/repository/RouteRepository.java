package repository;

import model.Route;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class RouteRepository implements IRouteRepository {
    private final Map<String, Route> data = new LinkedHashMap<>();

    @Override
    public List<Route> findAll() {
        return new ArrayList<>(data.values());
    }

    @Override
    public Optional<Route> findById(String id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public void save(Route route) {
        data.put(route.getId(), route);
    }

    @Override
    public boolean deleteById(String id) {
        return data.remove(id) != null;
    }

    @Override
    public boolean existsById(String id) {
        return data.containsKey(id);
    }
}

