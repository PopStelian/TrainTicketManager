package repository;

import model.Train;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class TrainRepository implements ITrainRepository {
    private final Map<String, Train> data = new LinkedHashMap<>();

    @Override
    public List<Train> findAll() {
        return new ArrayList<>(data.values());
    }

    @Override
    public Optional<Train> findById(String id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public List<Train> findByRouteId(String routeId) {
        List<Train> result = new ArrayList<>();
        for (Train train : data.values()) {
            if (train.getRouteId().equals(routeId)) {
                result.add(train);
            }
        }
        return result;
    }

    @Override
    public void save(Train train) {
        data.put(train.getId(), train);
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

