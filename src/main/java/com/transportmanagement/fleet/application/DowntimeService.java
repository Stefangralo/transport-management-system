package com.transportmanagement.fleet.application;

import com.transportmanagement.fleet.application.port.driven.DowntimeRepository;
import com.transportmanagement.fleet.application.port.driven.VehicleRepository;
import com.transportmanagement.fleet.application.port.driving.DowntimeCommand;
import com.transportmanagement.fleet.application.port.driving.ManageDowntimesUseCase;
import com.transportmanagement.fleet.domain.VehicleDowntime;
import com.transportmanagement.shared.domain.ConflictException;
import com.transportmanagement.shared.domain.NotFoundException;
import com.transportmanagement.shared.domain.Versions;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Every change takes the vehicle first, so two requests cannot add overlapping downtimes at the same time. */
@Service
@Transactional
@RequiredArgsConstructor
class DowntimeService implements ManageDowntimesUseCase {

    private final DowntimeRepository downtimes;
    private final VehicleRepository vehicles;

    @Override
    @Transactional(readOnly = true)
    public List<VehicleDowntime> list(long vehicleId) {
        vehicles.findById(vehicleId).orElseThrow(() -> new NotFoundException("Vehicle", vehicleId));
        return downtimes.findByVehicle(vehicleId);
    }

    @Override
    public VehicleDowntime create(long vehicleId, DowntimeCommand command) {
        List<VehicleDowntime> existing = takeVehicle(vehicleId);
        VehicleDowntime downtime = command.toDowntime(null, null, vehicleId);
        requireFreeTime(downtime, existing);
        return downtimes.save(downtime);
    }

    @Override
    public VehicleDowntime update(long vehicleId, long id, DowntimeCommand command) {
        List<VehicleDowntime> existing = takeVehicle(vehicleId);
        VehicleDowntime current = find(id, existing);
        Versions.requireCurrent(command.version(), current.version());
        VehicleDowntime updated = command.toDowntime(id, current.version(), vehicleId);
        requireFreeTime(updated, existing.stream().filter(other -> other.id() != id).toList());
        return updated.equals(current) ? current : downtimes.save(updated);
    }

    @Override
    public void delete(long vehicleId, long id) {
        find(id, takeVehicle(vehicleId));
        downtimes.delete(id);
    }

    private List<VehicleDowntime> takeVehicle(long vehicleId) {
        vehicles.findByIdToChange(vehicleId).orElseThrow(() -> new NotFoundException("Vehicle", vehicleId));
        return downtimes.findByVehicle(vehicleId);
    }

    private static VehicleDowntime find(long id, List<VehicleDowntime> downtimes) {
        return downtimes.stream()
                .filter(downtime -> downtime.id() == id)
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Downtime", id));
    }

    private static void requireFreeTime(VehicleDowntime downtime, List<VehicleDowntime> others) {
        others.stream().filter(other -> other.window().overlaps(downtime.window())).findFirst().ifPresent(other -> {
            throw new ConflictException("OVERLAPPING_DOWNTIME", "The vehicle is already out of service from "
                    + other.window().from() + " to " + other.window().to());
        });
    }
}
