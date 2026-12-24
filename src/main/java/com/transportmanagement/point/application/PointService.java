package com.transportmanagement.point.application;

import com.transportmanagement.point.application.port.driven.PointRepository;
import com.transportmanagement.point.application.port.driving.FindPointsUseCase;
import com.transportmanagement.point.application.port.driving.ManagePointsUseCase;
import com.transportmanagement.point.application.port.driving.PointCommand;
import com.transportmanagement.point.domain.OperationalPoint;
import com.transportmanagement.point.domain.PointType;
import com.transportmanagement.shared.application.PageQuery;
import com.transportmanagement.shared.application.PageResult;
import com.transportmanagement.shared.domain.Code;
import com.transportmanagement.shared.domain.ConflictException;
import com.transportmanagement.shared.domain.NotFoundException;
import com.transportmanagement.shared.domain.Versions;
import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
class PointService implements ManagePointsUseCase, FindPointsUseCase {

    private final PointRepository points;

    @Override
    @Transactional(readOnly = true)
    public PageResult<OperationalPoint> list(String text, PointType type, Boolean active, PageQuery page) {
        return points.find(text, type, active, page);
    }

    @Override
    @Transactional(readOnly = true)
    public OperationalPoint get(long id) {
        return points.findById(id).orElseThrow(() -> new NotFoundException("Operational point", id));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, OperationalPoint> findByIds(Collection<Long> ids) {
        return points.findByIds(ids).stream().collect(Collectors.toMap(OperationalPoint::id, Function.identity()));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Code, Long> idsByCode() {
        return points.idsByCode();
    }

    @Override
    public OperationalPoint create(PointCommand command) {
        requireFreeCode(command);
        return points.save(command.toPoint(null, null));
    }

    @Override
    public OperationalPoint update(long id, PointCommand command) {
        OperationalPoint current = get(id);
        Versions.requireCurrent(command.version(), current.version());
        if (!current.code().equals(command.code())) {
            requireFreeCode(command);
        }
        OperationalPoint updated = command.toPoint(id, current.version());
        return updated.equals(current) ? current : points.save(updated);
    }

    @Override
    public void delete(long id) {
        get(id);
        points.delete(id);
    }

    private void requireFreeCode(PointCommand command) {
        if (points.existsByCode(command.code())) {
            throw new ConflictException("DUPLICATE_CODE",
                    "There is already an operational point with code " + command.code());
        }
    }
}
