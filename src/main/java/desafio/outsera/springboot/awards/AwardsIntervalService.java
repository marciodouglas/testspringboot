package desafio.outsera.springboot.awards;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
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

        Map<String, Integer> lastWinYearByProducer = new HashMap<>();

        int minInterval = Integer.MAX_VALUE;
        int maxInterval = Integer.MIN_VALUE;
        List<ProducerIntervalDto> minList = new ArrayList<>();
        List<ProducerIntervalDto> maxList = new ArrayList<>();

        for (var movie : winners) {
            int year = movie.getYear();

            Set<String> producers = Set.copyOf(splitProducers(movie.getProducers()));
            for (String producer : producers) {
                Integer previousWin = lastWinYearByProducer.get(producer);
                if (previousWin != null) {
                    int interval = year - previousWin;
                    var dto = new ProducerIntervalDto(producer, interval, previousWin, year);

                    if (interval < minInterval) {
                        minInterval = interval;
                        minList = new ArrayList<>();
                        minList.add(dto);
                    } else if (interval == minInterval) {
                        minList.add(dto);
                    }

                    if (interval > maxInterval) {
                        maxInterval = interval;
                        maxList = new ArrayList<>();
                        maxList.add(dto);
                    } else if (interval == maxInterval) {
                        maxList.add(dto);
                    }
                }

                lastWinYearByProducer.put(producer, year);
            }
        }

        if (minList.isEmpty() && maxList.isEmpty()) {
            return new ProducerIntervalsResponse(List.of(), List.of());
        }

        var minSorted = minList.stream().sorted(intervalComparator()).toList();
        var maxSorted = maxList.stream().sorted(intervalComparator()).toList();
        return new ProducerIntervalsResponse(minSorted, maxSorted);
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
