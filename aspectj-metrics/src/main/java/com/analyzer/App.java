package com.analyzer;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.List;

import com.opencsv.CSVWriter;

public class App  {
    private static final File INPUT_REPOS = new File("src/main/resources/input_repos.txt");
    private static final File TMP_REPO = new File("src/main/tmp_repo");
    private static final File STATS_CSV = new File("src/main/resources/stats.csv");
    private static final String[] HEADER = {"Name", "URL", "Total LOC", "Aspect LOC", "Aspects", "Abstract Aspects",
                                            "Extending Aspects", "Advice", "Before", "Around", "After", "Pointcuts",
                                            "Abstract Pointcut", "ITDs", "Field ITD", "Method ITD", "Declare ITD",
                                            "Declare Precedence", "Wildcards", "Aspect References", "Successful Java Parsing",
                                            "Successful AJ parsing", "Failed Java Parsing", "Failed AJ Parsing",
                                            "LOC Failed AJ Parsing", "Failed Repo Download"};

    public static void main(String[] args) throws IOException {
        if(Constants.TEST){
            File f = new File("src/main/resources");
            File[] projects = f.listFiles();
            for(File proj : projects){
                ProjectAnalyzer pa = new ProjectAnalyzer();
                pa.analyze(proj);
                long[] metrics = pa.getMetrics();
                printMetrics(proj.getName(), metrics);
            }
        } else {
            String inputReposRaw = Files.readString(Path.of(INPUT_REPOS.getAbsolutePath()));
            List<String> inputRepos = inputReposRaw.lines().toList();

            for(String repo : inputRepos){
                if(!TMP_REPO.mkdir()){
                    System.err.println("Could not create temporary directory");
                    return;
                }

                if(!downloadRepo(repo)){                    
                    // Save failed download in CSV
                    long[] metrics = new long[Constants.NR_METRICS];
                    metrics[Constants.NR_FAILED_DOWNLOAD_IDX]++;
                    exportStats(INPUT_REPOS, repo, metrics);

                    // Clean the part that was successfully downloaded
                    clean();
                    
                    // Status
                    LocalTime time = LocalTime.now();
                    System.out.println("Failed download of " + repo + " at: " + time);
                } else {
                    // Analyze project
                    ProjectAnalyzer pa = new ProjectAnalyzer();
                    pa.analyze(TMP_REPO);
                    long[] metrics = pa.getMetrics();

                    // Export stats
                    exportStats(STATS_CSV, repo, metrics);

                    // Clean up afterwards
                    clean();

                    // Status
                    LocalTime time = LocalTime.now();
                    System.out.println("Done with " + repo + " at: " + time);
                }
            }
        }
    }

    // This function downloads the give repository and puts it in tmp_repo.
    // This location is then returned
    public static boolean downloadRepo(String repo){
        try{
            ProcessBuilder pb = new ProcessBuilder("git", "clone", "--depth", "1", "https://github.com/" + repo + ".git", TMP_REPO.toString());
            Process proc = pb.start();
            int exitCode = proc.waitFor();
            return exitCode == 0;
        } catch (Exception e) {
            System.err.println(e.getStackTrace());
            return false;
        }
    }

    // This function exports the found stats
    public static boolean exportStats(File csvFile, String repo, long[] metrics){
        try {
            FileWriter fw = new FileWriter(csvFile, true);
            CSVWriter writer = new CSVWriter(fw);
            if(!csvFile.exists())
                csvFile.createNewFile();

            if(csvFile.length() == 0)
                writer.writeNext(HEADER, false);
            
            // Writing data
            String[] data = new String[Constants.NR_METRICS + 2];
            data[0] = repo;
            data[1] = "https://github.com/" + repo + ".git";
            for(int i = 2; i < Constants.NR_METRICS + 2; i++)
                data[i] = Long.toString(metrics[i - 2]);
            writer.writeNext(data, false);

            writer.close();
            return true;
        } catch (Exception e) {
            System.err.println("A problem occurred while exporting the stats of: " + repo);
            System.err.println(e);
            return false;
        }
    }

    // This function is used to clean up the temporary directory
    public static void clean() {
        try{
            ProcessBuilder pb = new ProcessBuilder("rm", "-r", TMP_REPO.getPath());
            Process proc = pb.start();
            int exitCode = proc.waitFor();
            if(exitCode != 0){
                System.err.println("A problem occured while cleaning up the temporary directory");
            }
        } catch (Exception e) {
            System.err.println("A problem occured while cleaning up the temporary directory");
        }
    }

    // This function prints the metrics stord in the given array
    public static void printMetrics(String projName, long[] metrics) {
        System.out.println("Metrics of " + projName + ":");
        System.out.println("\t\tTotal LOC                : " + metrics[Constants.TOTAL_LOC_IDX]);
        System.out.println("\t\tAspectJ LOC              : " + metrics[Constants.ASPECT_LOC_IDX]);
        System.out.println("\t\tNr of Aspects            : " + metrics[Constants.NR_ASPECTS_IDX]);
        System.out.println("\t\tNr of Abstract Aspects   : " + metrics[Constants.NR_ABSTRACT_ASPECTS_IDX]);
        System.out.println("\t\tNr of Extending Aspects  : " + metrics[Constants.NR_EXTENDING_ASPECTS_IDX]);
        System.out.println("\t\tNr of Advice             : " + metrics[Constants.NR_ADVICE_IDX]);
        System.out.println("\t\tNr of Before Advice      : " + metrics[Constants.NR_BEFORE_IDX]);
        System.out.println("\t\tNr of Around Advice      : " + metrics[Constants.NR_AROUND_IDX]);
        System.out.println("\t\tNr of After Advice       : " + metrics[Constants.NR_AFTER_IDX]);
        System.out.println("\t\tNr of Pointcuts          : " + metrics[Constants.NR_POINTCUT_IDX]);
        System.out.println("\t\tNr of Abstract Pointcuts : " + metrics[Constants.NR_ABSTRACT_POINTCUT_IDX]);
        System.out.println("\t\tNr of ITDs               : " + metrics[Constants.NR_ITDS_IDX]);
        System.out.println("\t\tNr of Field ITDs         : " + metrics[Constants.NR_ITD_FIELD_IDX]);
        System.out.println("\t\tNr of Method ITDs        : " + metrics[Constants.NR_ITD_METHOD_IDX]);
        System.out.println("\t\tNr of Declare ITDs       : " + metrics[Constants.NR_ITD_DECLARE_IDX]);
        System.out.println("\t\tNr of Precedence ITDs    : " + metrics[Constants.NR_ITD_PRECEDENCE_IDX]);
        System.out.println("\t\tNr of Wildcards          : " + metrics[Constants.NR_WILDCARD_IDX]);
        System.out.println("\t\tNr of Aspect References  : " + metrics[Constants.NR_ASPECT_REFERENCES_IDX]);
        System.out.println("\t\tNr of Java Parses (Succ) : " + metrics[Constants.NR_SUCC_JAVA_IDX]);
        System.out.println("\t\tNr of Aj Parses (Succ)   : " + metrics[Constants.NR_SUCC_AJ_IDX]);
        System.out.println("\t\tNr of Java Parses (Fail) : " + metrics[Constants.NR_FAILED_JAVA_IDX]);
        System.out.println("\t\tNr of AJ Parses (Fail)   : " + metrics[Constants.NR_FAILED_AJ_IDX]);
        System.out.println("\t\tNr of AJ LOC (Fail)      : " + metrics[Constants.NR_FAILED_AJ_LINES_IDX]);
        System.out.println("\t\tNr of Downloads (Fail)   : " + metrics[Constants.NR_FAILED_DOWNLOAD_IDX]);
    }
}
