package desafio.outsera.springboot.awards.dto;

import java.util.List;

public record ProducerIntervalsResponse(
        List<ProducerIntervalDto> min,
        List<ProducerIntervalDto> max
) {
}
