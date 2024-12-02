package be.kdg.enviroalert.presentation.converter;

import be.kdg.enviroalert.domain.Gender;
import org.springframework.core.convert.converter.Converter;

public class GenderConverter implements Converter<String, Gender> {
    @Override
    public Gender convert(String source) {
        if (source == null || source.isEmpty()) return null;
        if (source.toUpperCase().startsWith("A")) return Gender.MALE;
        if (source.toUpperCase().startsWith("I")) return Gender.FEMALE;
        return Gender.OTHER;
    }
}
