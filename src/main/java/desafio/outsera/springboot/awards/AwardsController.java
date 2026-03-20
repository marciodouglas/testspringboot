package desafio.outsera.springboot.awards;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import desafio.outsera.springboot.awards.dto.ProducerIntervalsResponse;

@RestController
@RequestMapping("/api/awards")
public class AwardsController {

    private final AwardsIntervalService awardsIntervalService;

    public AwardsController(AwardsIntervalService awardsIntervalService) {
        this.awardsIntervalService = awardsIntervalService;
    }

    @GetMapping("/intervals")
    public ProducerIntervalsResponse getIntervals() {
        return awardsIntervalService.calculateIntervals();
    }
}
