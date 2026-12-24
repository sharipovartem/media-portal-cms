package ru.mediaportal.cms.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ru.mediaportal.cms.dto.EpisodeRequest;

import java.util.List;
import java.util.Objects;

public class UniqueEpisodeNumbersValidator implements ConstraintValidator<UniqueEpisodeNumbers, List<EpisodeRequest>> {

    @Override
    public boolean isValid(List<EpisodeRequest> episodes, ConstraintValidatorContext context) {
        if (episodes == null) {
            return true;
        }
        List<Integer> numbers = episodes.stream()
                .filter(Objects::nonNull)
                .map(EpisodeRequest::number)
                .filter(Objects::nonNull)
                .toList();
        return numbers.size() == numbers.stream().distinct().count();
    }
}
