package com.analyzer;

import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.comments.Comment;
import com.github.javaparser.printer.lexicalpreservation.LexicalPreservingPrinter;

public class JavaFileCleaner {  
    // This function removes comments and empty lines from .java files  
    public static String cleanJavaFile(String source){
        ParserConfiguration configuration = new ParserConfiguration();
        JavaParser parser = new JavaParser(configuration);
        CompilationUnit cu;
        try {
            cu = parser.parse(source).getResult().get();
        } catch (NoSuchElementException e) {
            System.err.println("Something went wrong parsing a Java file");
            return null;
        }

        // Makes sure original identation and spacing is preserved
        LexicalPreservingPrinter.setup(cu);

        // Remove comments
        for (Comment comment : cu.getAllContainedComments()) {
            comment.remove();
        }
        try {
            cu.getComment().get().remove();
        } catch (NoSuchElementException e) {}

        // Turn it back to original spacing
        String noCommentSource = LexicalPreservingPrinter.print(cu);

        String cleanedSource = noCommentSource.lines()
                                              .filter(line -> !line.isBlank())
                                              .collect(Collectors.joining("\n"));

        return cleanedSource;
    }
}
