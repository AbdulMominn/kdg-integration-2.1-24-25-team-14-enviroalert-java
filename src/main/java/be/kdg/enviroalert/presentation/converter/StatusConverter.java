package be.kdg.enviroalert.presentation.converter;

import be.kdg.enviroalert.domain.Status;
import org.springframework.core.convert.converter.Converter;

public class StatusConverter implements Converter<String, Status> {
    @Override
    public Status convert(String source) {
        if (source == null || source.isEmpty()) return null;
        if (source.toUpperCase().startsWith("A")) return Status.ACTIVE;
        if (source.toUpperCase().startsWith("I")) return Status.INACTIVE;
        if (source.toUpperCase().startsWith("F")) return Status.FAULTY;
        if (source.toUpperCase().startsWith("M")) return Status.MAINTENANCE;
        throw new IllegalArgumentException("Invalid status value: " + source);
    }
}
