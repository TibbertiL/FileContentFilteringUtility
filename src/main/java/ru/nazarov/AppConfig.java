package ru.nazarov;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class AppConfig {

    private Boolean shortStat;
    private Boolean fullStat;
    private Boolean addToExistFile;
    private String path;
    private String prefix;
    private List<String> files;
}
