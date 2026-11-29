package com.example;

public aspect SampleAspect {
    declare precedence : SampleAspect, *;
    declare warning : execution(* com.example..*.*(..)) : "Wildcard test";

    pointcut allServiceMethods() : execution(* com.example.service+.*(..));
    pointcut warning1() : execution(int com.example..*.*(..));
    pointcut warning2() : execution(* com.example.*.*(..));
    pointcut warning3() : execution(* com.example..service.*(..));
    pointcut warning4() : execution(* com.example..*.run(..));
    pointcut warning5() : execution(* com.example..*.*(int));

    after(): call(Custom+ com.example.*.*(..)) && within(App.*) {
        System.out.println("Testing wildcards in anonymous pointcut");
    }
}
//Total LOC                : 14
//AspectJ LOC              : 14
//Nr of Aspects            : 1
//Nr of Abstract Aspects   : 0
//Nr of Extending Aspects  : 0
//Nr of Advice             : 1
//Nr of Before Advice      : 0
//Nr of Around Advice      : 0
//Nr of After Advice       : 1
//Nr of Pointcuts          : 7
//Nr of Abstract Pointcuts : 0
//Nr of ITDs               : 2
//Nr of Field ITDs         : 0
//Nr of Method ITDs        : 0
//Nr of Declare ITDs       : 2
//Nr of Precedence ITDs    : 1
//Nr of Wildcards          : 29
//Nr of Aspect References  : 0