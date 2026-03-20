package desafio.outsera.springboot.awards;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import desafio.outsera.springboot.awards.dto.ProducerIntervalDto;
import desafio.outsera.springboot.awards.dto.ProducerIntervalsResponse;
import desafio.outsera.springboot.movie.MovieRepository;

@Service
public class AwardsIntervalService {

    private static final Pattern PRODUCER_SPLIT = Pattern.compile(",");

    private final MovieRepository movieRepository;

    public AwardsIntervalService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    public ProducerIntervalsResponse calculateIntervals() {
        var winners = movieRepository.findByWinnerTrueOrderByYearAsc();

        Map<String, List<Integer>> producerWins = new HashMap<>();
        for (var movie : winners) {
            var year = movie.getYear();
            for (String producer : splitProducers(movie.getProducers())) {
                producerWins.computeIfAbsent(producer, k -> new ArrayList<>()).add(year);
            }
        }

        List<ProducerIntervalDto> allIntervals = new ArrayList<>();
        for (var entry : producerWins.entrySet()) {
            var producer = entry.getKey();
            var years = entry.getValue().stream().distinct().sorted().toList();
            if (years.size() < 2) {
                continue;
            }

            for (int i = 1; i < years.size(); i++) {
                int previous = years.get(i - 1);
                int following = years.get(i);
                allIntervals.add(new ProducerIntervalDto(producer, following - previous, previous, following));
            }
        }

        if (allIntervals.isEmpty()) {
            return new ProducerIntervalsResponse(List.of(), List.of());
        }

        int min = allIntervals.stream().min(Comparator.comparingInt(ProducerIntervalDto::interval)).orElseThrow().interval();
        int max = allIntervals.stream().max(Comparator.comparingInt(ProducerIntervalDto::interval)).orElseThrow().interval();

        var minList = allIntervals.stream().filter(i -> i.interval() == min).sorted(intervalComparator()).toList();
        var maxList = allIntervals.stream().filter(i -> i.interval() == max).sorted(intervalComparator()).toList();

        return new ProducerIntervalsResponse(minList, maxList);
    }

    private static Comparator<ProducerIntervalDto> intervalComparator() {
        return Comparator.comparingInt(ProducerIntervalDto::interval)
                .thenComparing(ProducerIntervalDto::producer)
                .thenComparingInt(ProducerIntervalDto::previousWin)
                .thenComparingInt(ProducerIntervalDto::followingWin);
    }

    private static List<String> splitProducers(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }

        String normalized = raw.replace(" and ", ",");
        String[] parts = PRODUCER_SPLIT.split(normalized);

        List<String> out = new ArrayList<>(parts.length);
        for (String part : parts) {
            String p = part.trim();
            if (!p.isEmpty()) {
                out.add(p);
            }
        }
        return out;
    }
}
