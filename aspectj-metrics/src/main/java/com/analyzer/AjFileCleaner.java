package com.analyzer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import org.aspectj.org.eclipse.jdt.core.dom.Comment;
import org.aspectj.org.eclipse.jdt.core.dom.CompilationUnit;

public class AjFileCleaner {
    // This function removes comments and newlines from .aj files
    public static String cleanAjFile(String source, CompilationUnit cu){
        StringBuilder sb = new StringBuilder(source);
        List<Comment> comments = castList(Comment.class, cu.getCommentList());

        // Remove comments
        for(int i = comments.size() - 1; i >= 0; i--){
            Comment comment = comments.get(i);
            int start = comment.getStartPosition();
            int end = start + comment.getLength();
            sb.delete(start, end);
        }

        // Remove empty lines
        String filteredSource = sb.toString()
                                  .lines()
                                  .filter(line -> !line.isBlank())
                                  .collect(Collectors.joining("\n"));

        return filteredSource;
    }

    // This function lifts a warning about uncheck conversion
    private static <T> List<T> castList(Class<? extends T> clazz, Collection<?> c) {
        List<T> r = new ArrayList<T>(c.size());
        for(Object o: c)
        r.add(clazz.cast(o));
        return r;
    }
}
