package com.analyzer;

import java.io.*;

public class App 
{
    public static void main(String[] args) {
        File f = new File("src/main/resources");
        File[] projects = f.listFiles();
        for(File proj : projects){
            ProjectAnalyzer pa = new ProjectAnalyzer();
            pa.analyze(proj);
            long[] metrics = pa.getMetrics();
            printMetrics(proj.getName(), metrics);
        }
    }

    // This function prints the metrics stord in the given array
    public static void printMetrics(String projName, long[] metrics) {
        System.out.println("Metrics of " + projName + ":");
        System.out.println("\t\tTotal LOC             : " + metrics[Constants.TOTAL_LOC_IDX]);
        System.out.println("\t\tAspectJ LOC           : " + metrics[Constants.ASPECT_LOC_IDX]);
        System.out.println("\t\tNr of Aspects         : " + metrics[Constants.NR_ASPECTS_IDX]);
        System.out.println("\t\tNr of Advice          : " + (metrics[Constants.NR_BEFORE_IDX] + 
			                                                 metrics[Constants.NR_AROUND_IDX] +
													         metrics[Constants.NR_AFTER_IDX]));
        System.out.println("\t\tNr of Before Advice   : " + metrics[Constants.NR_BEFORE_IDX]);
        System.out.println("\t\tNr of Around Advice   : " + metrics[Constants.NR_AROUND_IDX]);
        System.out.println("\t\tNr of After Advice    : " + metrics[Constants.NR_AFTER_IDX]);
        System.out.println("\t\tNr of Pointcuts       : " + metrics[Constants.NR_POINTCUT_IDX]);
        System.out.println("\t\tNr of ITDs            : " + (metrics[Constants.NR_ITD_FIELD_IDX] +
													         metrics[Constants.NR_ITD_METHOD_IDX] +
													         metrics[Constants.NR_ITD_DECLARE_IDX]));
        System.out.println("\t\tNr of Field ITDs      : " + metrics[Constants.NR_ITD_FIELD_IDX]);
        System.out.println("\t\tNr of Method ITDs     : " + metrics[Constants.NR_ITD_METHOD_IDX]);
        System.out.println("\t\tNr of Declare ITDs    : " + metrics[Constants.NR_ITD_DECLARE_IDX]);
        System.out.println("\t\tNr of Precedence ITDs : " + metrics[Constants.NR_ITD_PRECEDENCE_IDX]);
    }
}
