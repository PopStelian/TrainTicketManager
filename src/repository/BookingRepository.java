package repository;

import model.Booking;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BookingRepository implements IBookingRepository {
    private final Map<String, Booking> data = new LinkedHashMap<>();

    @Override
    public List<Booking> findAll() {
        return new ArrayList<>(data.values());
    }

    @Override
    public Optional<Booking> findById(String id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public List<Booking> findByTrainId(String trainId) {
        List<Booking> result = new ArrayList<>();
        for (Booking booking : data.values()) {
            if (booking.getTrainId().equals(trainId)) {
                result.add(booking);
            }
        }
        return result;
    }

    @Override
    public void save(Booking booking) {
        data.put(booking.getId(), booking);
    }

    @Override
    public boolean deleteById(String id) {
        return data.remove(id) != null;
    }

    @Override
    public void deleteByTrainId(String trainId) {
        List<String> ids = new ArrayList<>();
        for (Booking booking : data.values()) {
            if (booking.getTrainId().equals(trainId)) {
                ids.add(booking.getId());
            }
        }
        for (String id : ids) {
            data.remove(id);
        }
    }
}

