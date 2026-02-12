package ru.nazarov;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.DoubleSummaryStatistics;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.LongSummaryStatistics;

public class Main {
    private static final String INTEGER_FILE = "int.txt";
    private static final String FLOAT_FILE = "float.txt";
    private static final String STRING_FILE = "string.txt";

    public static void main(String[] args) {
        AppConfig appConfig = createConfig(args);
        if (appConfig.getFiles().isEmpty()) {
            System.err.println("Ошибка: не указаны входные файлы");
            return;
        }

        StringBuilder intBuilder = new StringBuilder();
        StringBuilder floatBuilder = new StringBuilder();
        StringBuilder stringBuilder = new StringBuilder();

        StatisticDto statisticDto = new StatisticDto();
        int countInt = 0;
        List<Long> listInt = new ArrayList<>();
        int countFloat = 0;
        List<Double> listFloat = new ArrayList<>();
        int countString = 0;
        List<String> listString = new ArrayList<>();

        for (String file : appConfig.getFiles()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(new File(file).getAbsolutePath()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) continue;
                    LineType type = getLineType(line);
                    switch (type) {
                        case INTEGER -> {
                            intBuilder.append(line).append("\n");
                            countInt++;
                            listInt.add(Long.parseLong(line));
                        }
                        case FLOAT -> {
                            floatBuilder.append(line).append("\n");
                            countFloat++;
                            listFloat.add(Double.parseDouble(line));
                        }
                        case STRING -> {
                            stringBuilder.append(line).append("\n");
                            countString++;
                            listString.add(line);
                        }
                    }
                }
            } catch (FileNotFoundException e) {
                System.err.println("Ошибка: файл не найден - " + e.getMessage());
            } catch (IOException e) {
                System.err.println("Ошибка ввода/вывода: " + e.getMessage());
            }
        }

        statisticDto.setCountInt(countInt);
        statisticDto.setListInt(listInt);
        statisticDto.setCountFloat(countFloat);
        statisticDto.setListFloat(listFloat);
        statisticDto.setCountString(countString);
        statisticDto.setListString(listString);

        String basePath = normalizedPath(appConfig.getPath());
        boolean addToExistFile = appConfig.getAddToExistFile() == null ? false : true;
        try {
            createFolderIfNotExists(basePath, addToExistFile);
        } catch (IOException e) {
            System.err.println("Ошибка при создании/удалении директории - " + e.getMessage());
        }
        try {
            if (!intBuilder.isEmpty()) {
                writeToFile(LineType.INTEGER, intBuilder.toString(), basePath, appConfig, addToExistFile);
            }
            if (!floatBuilder.isEmpty()) {
                writeToFile(LineType.FLOAT, floatBuilder.toString(), basePath, appConfig, addToExistFile);
            }
            if (!stringBuilder.isEmpty()) {
                writeToFile(LineType.STRING, stringBuilder.toString(), basePath, appConfig, addToExistFile);
            }
        } catch (IOException e) {
            System.err.println("Ошибка ввода/вывода: " + e.getMessage());
        }
        getFileStatistic(appConfig, statisticDto);
    }

    private static void getFileStatistic(AppConfig appConfig, StatisticDto statistic) {
        if (appConfig.getShortStat() != null || appConfig.getFullStat() != null) {
            System.out.println("Статистика:");
            System.out.println("Целые числа: " + statistic.getCountInt());
            if (appConfig.getFullStat() != null && !statistic.getListInt().isEmpty()) {
                LongSummaryStatistics stats = statistic.getListInt().stream()
                        .mapToLong(Long::longValue)
                        .summaryStatistics();

                System.out.println("Минимальное: " + stats.getMin());
                System.out.println("Максимальное: " + stats.getMax());
                System.out.println("Сумма: " + stats.getSum());
                System.out.println("Среднее: " + stats.getAverage());
            }
            System.out.println("Вещественные числа: " + statistic.getCountFloat());
            if (appConfig.getFullStat() != null && !statistic.getListFloat().isEmpty()) {
                DoubleSummaryStatistics stats = statistic.getListFloat().stream()
                        .mapToDouble(Double::doubleValue)
                        .summaryStatistics();

                System.out.println("Минимальное: " + stats.getMin());
                System.out.println("Максимальное: " + stats.getMax());
                System.out.println("Сумма: " + stats.getSum());
                System.out.println("Среднее: " + stats.getAverage());
            }
            System.out.println("Строки: " + statistic.getCountString());
            if (appConfig.getFullStat() != null && !statistic.getListString().isEmpty()) {
                IntSummaryStatistics stringStats = statistic.getListString().stream()
                        .mapToInt(String::length)
                        .summaryStatistics();
                System.out.println("Самая короткая: " + stringStats.getMin());
                System.out.println("Самая длинная: " + stringStats.getMax());
            }
        }
    }

    private static String normalizedPath(String path) {
        String currentDir;
        if (path == null || path.startsWith(".")) {
            currentDir = new File(".").getAbsolutePath().substring(0, new File(".").getAbsolutePath().length() - 1);
            if (path != null) {
                path = path.substring(2);
            }
        } else {
            currentDir = null;
        }
        if (currentDir != null && path == null) {
            path = currentDir;
        } else if (currentDir != null && path != null) {
            path = currentDir + path;
        }
        if (!path.endsWith("\\")) {
            return path + "\\";
        } else {
            return path;
        }
    }

    private static void writeToFile(LineType type, String line, String path, AppConfig appConfig, boolean addToExistFile) throws IOException {
        path = appConfig.getPrefix() == null ? path : path + appConfig.getPrefix();
        switch (type) {
            case INTEGER -> path += INTEGER_FILE;
            case FLOAT -> path += FLOAT_FILE;
            case STRING -> path += STRING_FILE;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path, addToExistFile))) {
            if (addToExistFile && new File(path).length() > 0) {
                writer.newLine();
            }
            writer.write(line);
            if (!line.endsWith("\n")) {
                writer.newLine();
            }
        }
    }

    private static LineType getLineType(String line) {
        try {
            Long.parseLong(line);
            return LineType.INTEGER;
        } catch (NumberFormatException e) {
            try {
                Double.parseDouble(line);
                return LineType.FLOAT;
            } catch (NumberFormatException ex) {
                return LineType.STRING;
            }
        }
    }

    private static void createFolderIfNotExists(String basePath, boolean addToExistFile) throws IOException {
        File dir = new File(basePath);
        Path dirPath = Paths.get(basePath);
        Path currentDirPath = Paths.get(System.getProperty("user.dir"));

        if (!dir.exists()) {
            Files.createDirectories(dirPath);
        } else if (!addToExistFile && !dirPath.equals(currentDirPath)) {
            Files.deleteIfExists(dirPath);
            Files.createDirectories(dirPath);
        }
    }

    private static AppConfig createConfig(String[] args) {
        AppConfig config = new AppConfig();
        List<String> files = new ArrayList<>();
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "-f":
                    config.setFullStat(true);
                    break;
                case "-s":
                    config.setShortStat(true);
                    break;
                case "-a":
                    config.setAddToExistFile(true);
                    break;
                case "-o":
                    config.setPath(args[i + 1]);
                    i++;
                    break;
                case "-p":
                    config.setPrefix(args[i + 1]);
                    i++;
                    break;
                default:
                    if (args[i].startsWith("-")) {
                        System.err.println("Предупреждение: неизвестная опция " + args[i]);
                    } else {
                        files.add(args[i]);
                    }
            }
        }
        config.setFiles(files);
        return config;
    }
}