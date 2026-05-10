package repository;

import model.Train;

import java.util.List;
import java.util.Optional;

public interface ITrainRepository {
    List<Train> findAll();

    Optional<Train> findById(String id);

    List<Train> findByRouteId(String routeId);

    void save(Train train);

    boolean deleteById(String id);

    boolean existsById(String id);
}


