package ru.nazarov;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class StatisticDto {

    private int countInt;
    private List<Long> listInt;
    private int countFloat;
    private List<Double> listFloat;
    private int countString;
    private List<String> listString;
}
