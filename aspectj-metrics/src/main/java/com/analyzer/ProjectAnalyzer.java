package com.analyzer;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Map;
import java.util.stream.Collectors;

import org.aspectj.org.eclipse.jdt.core.JavaCore;
import org.aspectj.org.eclipse.jdt.core.dom.AST;
import org.aspectj.org.eclipse.jdt.core.dom.ASTParser;
import org.aspectj.org.eclipse.jdt.core.dom.CompilationUnit;

import com.github.javaparser.ParseResult;

public class ProjectAnalyzer {
    private long[] metrics = new long[Constants.NR_METRICS];

    // This function determines the stats of the given project (either a folder or file)
    public void analyze(File f) {
        if(f.isDirectory()){
            File[] files = f.listFiles();
            if(files == null){
                System.err.println("Some error occurred when analyzing directory: " + f.getName());
                System.err.println("Skipping: " + f.getName());
                return;
            }
            
            for(File file : files)
                analyze(file);
        } 
        else if(f.getName().endsWith(".java")){
            try {
                processJavaFile(f);
            } catch (Exception e) {
                System.err.println("A problem occurred when analyzing the .java file: " + f.getName());
                e.printStackTrace(System.out);
            }
        }
        else if(f.getName().endsWith(".aj")){
            try {
                processAjFile(f);
            } catch(Exception e) {
                System.err.println("A problem occurred when analyzing the .aj file: " + f.getName());
                e.printStackTrace(System.out);
            }
        }
    }

    // This function processes the stats of the given .java file
    // PRECONDITION: f points to a .java file
    public void processJavaFile(File f) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(f), "utf-8"));
        String source = reader.lines().collect(Collectors.joining("\n"));
        reader.close();
        ParseResult<com.github.javaparser.ast.CompilationUnit> result;
        try {
            result = JavaFileCleaner.parseJavaSource(source);
        } catch (StackOverflowError e) {
            result = new ParseResult<>(null, new ArrayList<>(), null);
        }

        String cleanedSource;
        // Regex as fallback option when the parser fails
        if (!result.isSuccessful() || result.getResult().isEmpty()) {
            metrics[Constants.NR_FAILED_JAVA_IDX]++;
            System.err.println("Failed to parse: " + f.getName());
            cleanedSource = source.replaceAll("(?s)/\\*.*?\\*/|(?-s)//.*", "");
        } else {
            metrics[Constants.NR_SUCC_JAVA_IDX]++;
            cleanedSource = JavaFileCleaner.cleanParsedJavaFile(result);
        }

        long loc = cleanedSource.toString().lines()
                                           .filter(line -> !line.isBlank())
                                           .count();
        metrics[Constants.TOTAL_LOC_IDX] += loc;
    }

    // This function processes the stats of the given .aj file
    // PRECONDITION: f points to a .aj file
    public void processAjFile(File f) throws IOException {
        // Set up the parser
        String source = Files.readString(Path.of(f.getAbsolutePath()));
        ASTParser parser = ASTParser.newParser(AST.JLS3);
        parser.setSource(source.toCharArray());
        parser.setKind(ASTParser.K_COMPILATION_UNIT);

        Map<String, String> options = JavaCore.getOptions();
        JavaCore.setComplianceOptions(JavaCore.VERSION_22, options);
        parser.setCompilerOptions(options);
        CompilationUnit cu;
        try {
            cu = (CompilationUnit) parser.createAST(null);
        } catch (Exception e) {
            System.err.println("Failed to parse: " + f.getName());
            e.printStackTrace();
            metrics[Constants.NR_FAILED_AJ_IDX]++;

            // Count missed lines using regex as fallback
            String cleanedSource = source.replaceAll("(?s)/\\*.*?\\*/|(?-s)//.*", "");
            long loc = cleanedSource.toString().lines()
                                               .filter(line -> !line.isBlank())
                                               .count();
            metrics[Constants.NR_FAILED_AJ_LINES_IDX] += loc;
            return;
        }
        metrics[Constants.NR_SUCC_AJ_IDX]++;

        // First round: Gather names of the aspects
        MetricsVisitor visitor = new MetricsVisitor(source);
        cu.accept(visitor);
        ArrayList<String> apsectNames = visitor.getAspectNames();

        // Get the metrics
        visitor = new MetricsVisitor(source, apsectNames);
        cu.accept(visitor);
        long[] visitorMetrics = visitor.getMetrics();
        for(int i = 0; i < Constants.NR_METRICS; i++)
            metrics[i] += visitorMetrics[i];

        // Determine the LOC
        String filteredSource = AjFileCleaner.cleanAjFile(source, cu);
        long locSource = filteredSource.lines().count();
        metrics[Constants.TOTAL_LOC_IDX] += locSource;
        metrics[Constants.ASPECT_LOC_IDX] += locSource;
    }

    // Getter for the metrics
    public long[] getMetrics(){
        return metrics;
    }
}
