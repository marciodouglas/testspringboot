package desafio.outsera.springboot.bootstrap;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import desafio.outsera.springboot.movie.Movie;
import desafio.outsera.springboot.movie.MovieRepository;

@Component
public class MovieCsvBootstrap {

    private final MovieRepository movieRepository;

    public MovieCsvBootstrap(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void loadCsvAfterStartup() throws Exception {
        if (movieRepository.count() > 0) {
            return;
        }

        var resource = new ClassPathResource("Movielist.csv");
        if (!resource.exists()) {
            return;
        }

        try (var in = resource.getInputStream();
             var reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {

            String line = reader.readLine();
            if (line == null) {
                return;
            }

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }

                var parts = line.split(";", -1);
                if (parts.length < 5) {
                    continue;
                }

                Integer year;
                try {
                    year = Integer.parseInt(parts[0].trim());
                } catch (NumberFormatException ex) {
                    continue;
                }

                String title = parts[1].trim();
                String studios = parts[2].trim();
                String producers = parts[3].trim();
                boolean winner = "yes".equalsIgnoreCase(parts[4].trim());

                movieRepository.save(new Movie(year, title, studios, producers, winner));
            }
        }
    }
}
