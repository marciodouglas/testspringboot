package desafio.outsera.springboot.awards.dto;

public record ProducerIntervalDto(
        String producer,
        int interval,
        int previousWin,
        int followingWin
) {
}
