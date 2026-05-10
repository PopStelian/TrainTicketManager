package repository;

import model.Route;

import java.util.List;
import java.util.Optional;

public interface IRouteRepository {
    List<Route> findAll();

    Optional<Route> findById(String id);

    void save(Route route);

    boolean deleteById(String id);

    boolean existsById(String id);
}


